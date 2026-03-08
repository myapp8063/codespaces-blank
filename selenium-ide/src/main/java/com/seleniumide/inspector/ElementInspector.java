package com.seleniumide.inspector;

import com.seleniumide.model.pom.ElementLocator;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * ElementInspector manages both traditional single-capture and persistent HUD-based element inspection.
 * Traditional mode: Browser closes after first element capture.
 * Persistent mode: Browser stays open; elements are captured via right-click listeners.
 */
public class ElementInspector {

    private static final Logger logger = LoggerFactory.getLogger(ElementInspector.class);

    private WebDriver driver;
    private UUID driverId;
    private final AtomicBoolean isPolling = new AtomicBoolean(false);
    private Consumer<ElementLocator> elementCapturedCallback;

    /**
     * Traditional single-capture mode
     */
    @SuppressWarnings("unchecked")
    public void start(String url, ElementSelectedCallback callback) {
        new Thread(() -> {
            try {
                logger.info("Starting element inspector for URL: {}", url);
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver();
                this.driverId = UUID.randomUUID();
                logger.info("WebDriver instance created with ID: {}", this.driverId);
                driver.get(url);

                Object result = injectAndCaptureElementScript();

                if (result instanceof Map) {
                    Map<String, Object> elementData = (Map<String, Object>) result;
                    Map<String, String> locators = (Map<String, String>) elementData.get("locators");
                    ElementLocator locator = new ElementLocator(
                            String.valueOf(elementData.get("name")),
                            locators
                    );
                    if (callback != null) {
                        callback.onElementSelected(locator);
                    }
                }
            } catch (WebDriverException e) {
                logger.warn("WebDriver session ended, possibly by the user closing the browser.");
            } catch (Exception e) {
                logger.error("Failed during element inspection", e);
            } finally {
                stop();
            }
        }).start();
    }

    /**
     * Persistent HUD mode - browser stays open and elements are captured via right-click
     */
    public void startPersistent(String url, Consumer<ElementLocator> callback, Object hudStageContext) {
        this.elementCapturedCallback = callback;
        if (driver != null) {
            logger.warn("Inspector is already running. Stop the current session before starting a new one.");
            return;
        }

        new Thread(() -> {
            try {
                logger.info("Starting persistent element inspector for URL: {}", url);
                WebDriverManager.chromedriver().setup();
                
                var options = new org.openqa.selenium.chrome.ChromeOptions();
                options.addArguments("--disable-blink-features=AutomationControlled");
                driver = new ChromeDriver(options);
                this.driverId = UUID.randomUUID();
                logger.info("WebDriver instance created with ID: {}", this.driverId);
                
                String browserWindowX = System.getProperty("browser.window.x");
                String browserWindowY = System.getProperty("browser.window.y");
                String browserWindowWidth = System.getProperty("browser.window.width");
                String browserWindowHeight = System.getProperty("browser.window.height");
                
                if (browserWindowWidth != null && browserWindowHeight != null) {
                    try {
                        int x = (int) Double.parseDouble(browserWindowX);
                        int y = (int) Double.parseDouble(browserWindowY);
                        int width = (int) Double.parseDouble(browserWindowWidth);
                        int height = (int) Double.parseDouble(browserWindowHeight);
                        driver.manage().window().setSize(new org.openqa.selenium.Dimension(width, height));
                        driver.manage().window().setPosition(new org.openqa.selenium.Point(x, y));
                        logger.info("Browser window positioned at: x={}, y={}, width={}, height={}", x, y, width, height);
                    } catch (Exception e) {
                        logger.warn("Failed to apply browser window positioning", e);
                    }
                }
                
                driver.get(url);
                reinitializeInspector();
                logger.info("Persistent inspector ready. Right-click elements to capture.");

            } catch (Exception e) {
                logger.error("Failed to start persistent inspector", e);
            }
        }).start();
    }

    public void stop() {
        logger.info("Stopping element inspector.");
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                logger.error("Error while closing WebDriver.", e);
            } finally {
                driver = null;
            }
        }
    }

    /**
     * Inject a persistent right-click listener that captures elements
     */
    private void injectPersistentRightClickListener() {
        String script = """
            if (window.__inspectorAttached) {
                console.log('Inspector already attached.');
                return;
            }
            window.__inspectorAttached = true;
            window.__capturedElement = null;

            function getLocators(element) {
                const locators = {};

                // ID
                if (element.id) {
                    locators['id'] = element.id;
                }

                // Name
                if (element.name) {
                    locators['name'] = element.name;
                }

                // More robust CSS selector
                let cssPath = (el) => {
                    if (!(el instanceof Element)) return;
                    let path = [];
                    while (el.nodeType === Node.ELEMENT_NODE) {
                        let selector = el.nodeName.toLowerCase();
                        if (el.id) {
                            selector += '#' + el.id;
                            path.unshift(selector);
                            break;
                        } else {
                            let sib = el, nth = 1;
                            while (sib = sib.previousElementSibling) {
                                if (sib.nodeName.toLowerCase() == selector) nth++;
                            }
                            if (nth != 1) selector += ":nth-of-type("+nth+")";
                        }
                        path.unshift(selector);
                        el = el.parentNode;
                    }
                    return path.join(" > ");
                }
                locators['css'] = cssPath(element);
                
                // More robust XPath
                let xpath = (el) => {
                    if (el.id !== '') return `//*[@id='${el.id}']`;
                    if (el === document.body) return el.tagName;

                    let ix = 0;
                    let siblings = el.parentNode.childNodes;
                    for (let i = 0; i < siblings.length; i++) {
                        let sibling = siblings[i];
                        if (sibling === el) return xpath(el.parentNode) + '/' + el.tagName + '[' + (ix + 1) + ']';
                        if (sibling.nodeType === 1 && sibling.tagName === el.tagName) ix++;
                    }
                };
                locators['xpath'] = xpath(element);

                // JavaScript path
                if (locators['css']) {
                    let escapedCss = locators['css'].replace(/'/g, "\\'");
                    locators['javascript'] = `return document.querySelector('${escapedCss}')`;
                }


                return locators;
            }

            const originalOutlines = new WeakMap();

            document.addEventListener('mouseover', function(e) {
                if (e.target && e.target.tagName && e.target.tagName !== 'HTML' && e.target.tagName !== 'BODY') {
                    originalOutlines.set(e.target, e.target.style.outline);
                    e.target.style.outline = '2px solid #FF0000';
                }
            }, true);

            document.addEventListener('mouseout', function(e) {
                if (e.target && e.target.tagName && originalOutlines.has(e.target)) {
                    e.target.style.outline = originalOutlines.get(e.target) || '';
                }
            }, true);

            document.addEventListener('contextmenu', function(e) {
                e.preventDefault();
                e.stopPropagation();
                const locators = getLocators(e.target);
                const elementName = e.target.id || e.target.name || e.target.tagName.toLowerCase();
                window.__capturedElement = {
                    name: elementName,
                    locators: locators
                };
                return false;
            }, true);
        """;
        try {
            ((JavascriptExecutor) driver).executeScript(script);
            logger.info("Injected persistent right-click listener.");
        } catch (Exception e) {
            logger.error("Error injecting persistent script", e);
        }
    }

    /**
     * Poll for captured elements and invoke callback
     */
    @SuppressWarnings("unchecked")
    private void startElementPolling() {
        if (!isPolling.compareAndSet(false, true)) {
            logger.info("Polling thread is already running.");
            return;
        }
        Thread pollingThread = new Thread(() -> {
            while (driver != null && !Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(200);
                    Object result = ((JavascriptExecutor) driver).executeScript(
                        "let captured = window.__capturedElement; window.__capturedElement = null; return captured;"
                    );

                    if (result instanceof Map) {
                        Map<String, Object> elementData = (Map<String, Object>) result;
                        Map<String, String> locators = (Map<String, String>) elementData.get("locators");
                        
                        ElementLocator locator = new ElementLocator(
                            String.valueOf(elementData.get("name")),
                            locators
                        );

                        if (elementCapturedCallback != null) {
                            elementCapturedCallback.accept(locator);
                        }
                    }
                } catch (WebDriverException e) {
                    logger.warn("WebDriver error during polling: {}. Stopping polling.", e.getMessage());
                    break;
                } catch (InterruptedException e) {
                    logger.info("Element polling thread interrupted.");
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            isPolling.set(false);
            logger.info("Element polling stopped.");
        });
        pollingThread.setDaemon(true);
        pollingThread.setName("ElementInspector-Polling");
        pollingThread.start();
    }

    /**
     * Traditional single-capture element script (hover + click interaction)
     */
    public void reinitializeInspector() {
        if (driver == null) {
            logger.warn("Cannot reinitialize inspector: WebDriver is not active.");
            return;
        }
        logger.info("Re-initializing inspector script...");
        injectPersistentRightClickListener();
        startElementPolling();
    }
    private Object injectAndCaptureElementScript() {
        String script = """
            const done = arguments[arguments.length - 1];

            function getLocators(element) {
                const locators = {};

                // ID
                if (element.id) {
                    locators['id'] = element.id;
                }

                // Name
                if (element.name) {
                    locators['name'] = element.name;
                }

                // More robust CSS selector
                let cssPath = (el) => {
                    if (!(el instanceof Element)) return;
                    let path = [];
                    while (el.nodeType === Node.ELEMENT_NODE) {
                        let selector = el.nodeName.toLowerCase();
                        if (el.id) {
                            selector += '#' + el.id;
                            path.unshift(selector);
                            break;
                        } else {
                            let sib = el, nth = 1;
                            while (sib = sib.previousElementSibling) {
                                if (sib.nodeName.toLowerCase() == selector) nth++;
                            }
                            if (nth != 1) selector += ":nth-of-type("+nth+")";
                        }
                        path.unshift(selector);
                        el = el.parentNode;
                    }
                    return path.join(" > ");
                }
                locators['css'] = cssPath(element);
                
                // More robust XPath
                let xpath = (el) => {
                    if (el.id !== '') return `//*[@id='${el.id}']`;
                    if (el === document.body) return el.tagName;

                    let ix = 0;
                    let siblings = el.parentNode.childNodes;
                    for (let i = 0; i < siblings.length; i++) {
                        let sibling = siblings[i];
                        if (sibling === el) return xpath(el.parentNode) + '/' + el.tagName + '[' + (ix + 1) + ']';
                        if (sibling.nodeType === 1 && sibling.tagName === el.tagName) ix++;
                    }
                };
                locators['xpath'] = xpath(element);

                // JavaScript path
                if (locators['css']) {
                    let escapedCss = locators['css'].replace(/'/g, "\\'");
                    locators['javascript'] = `return document.querySelector('${escapedCss}')`;
                }

                return locators;
            }
            
            const mouseoverListener = e => e.target.style.outline = '2px solid #f00';
            const mouseoutListener = e => e.target.style.outline = '';
            
            const clickListener = e => {
                e.preventDefault();
                e.stopPropagation();
                
                document.removeEventListener('mouseover', mouseoverListener);
                document.removeEventListener('mouseout', mouseoutListener);
                document.removeEventListener('click', clickListener, true);
                e.target.style.outline = '';

                const locators = getLocators(e.target);
                const elementName = e.target.id || e.target.name || 'newElement';
                
                done({ name: elementName, locators: locators });
            };

            document.addEventListener('mouseover', mouseoverListener);
            document.addEventListener('mouseout', mouseoutListener);
            document.addEventListener('click', clickListener, true);
            """;
        return ((JavascriptExecutor) driver).executeAsyncScript(script);
    }

    /**
     * Get the current WebDriver instance
     */
    public WebDriver getDriver() {
        return driver;
    }

    public UUID getDriverId() {
        return driverId;
    }

    public void highlightElement(ElementLocator locator) {
        if (driver == null || locator == null || locator.getType() == null || locator.getValue() == null) {
            logger.warn("Cannot highlight element: invalid locator provided.");
            return;
        }

        String script = """
            let findElement = (type, value) => {
                try {
                    switch (type.toLowerCase()) {
                        case "id":
                            return document.getElementById(value);
                        case "name":
                            return document.getElementsByName(value)[0];
                        case "css":
                            return document.querySelector(value);
                        case "xpath":
                            return document.evaluate(value, document, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue;
                        case "link":
                            return Array.from(document.links).find(link => link.textContent.trim() === value.trim());
                        case "javascript":
                            return (new Function(value))();
                        default:
                            console.warn("Unsupported locator type for highlighting: " + type);
                            return null;
                    }
                } catch (e) {
                    console.error("Error finding element with " + type + "=" + value, e);
                    return null;
                }
            };

            // Clear any previously highlighted element
            if (window.__highlightedElement && window.__highlightedElement.element) {
                try {
                    window.__highlightedElement.element.style.outline = window.__highlightedElement.originalOutline;
                } catch (e) { /* ignore stale element */ }
            }

            let elem = findElement(arguments[0], arguments[1]);

            if (elem) {
                window.__highlightedElement = {
                    element: elem,
                    originalOutline: elem.style.outline
                };
                elem.style.outline = '3px solid #FFD700'; // Gold
            } else {
                window.__highlightedElement = null;
                console.warn('Highlight failed: Element not found with ' + arguments[0] + ' = ' + arguments[1]);
            }
            """;

        try {
            ((JavascriptExecutor) driver).executeScript(script, locator.getType(), locator.getValue());
        } catch (Exception e) {
            logger.error("Error highlighting element with locator: {}={}", locator.getType(), locator.getValue(), e);
        }
    }

    public void clearHighlights() {
        if (driver == null) {
            logger.warn("Cannot clear highlights: driver is null.");
            return;
        }
        String script = """
            if (window.__highlightedElement && window.__highlightedElement.element) {
                try {
                    window.__highlightedElement.element.style.outline = window.__highlightedElement.originalOutline;
                } catch (e) {
                    // Element might be stale, ignore
                } finally {
                    window.__highlightedElement = null;
                }
            }
        """;
        try {
            ((JavascriptExecutor) driver).executeScript(script);
        } catch (Exception e) {
            logger.error("Error clearing highlights", e);
        }
    }
}