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

public class ElementInspector {

    private static final Logger logger = LoggerFactory.getLogger(ElementInspector.class);

    private WebDriver driver;

    public void start(String url, ElementSelectedCallback callback) {
        new Thread(() -> {
            try {
                logger.info("Starting element inspector for URL: {}", url);
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver();
                driver.get(url);

                Object result = injectAndCaptureElementScript();

                if (result instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, String> elementData = (Map<String, String>) result;
                    ElementLocator locator = new ElementLocator(
                            elementData.get("name"),
                            elementData.get("type"),
                            elementData.get("value")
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

    private Object injectAndCaptureElementScript() {
        String script = """
            const done = arguments[arguments.length - 1];

            function getLocator(element) {
                if (element.id) return { type: 'id', value: element.id };
                if (element.name) return { type: 'name', value: element.name };
                if (element.getAttribute('data-testid')) return { type: 'css', value: `[data-testid="${element.getAttribute('data-testid')}"]` };

                let path = '';
                let current = element;
                while (current.parentElement) {
                    let C = 0;
                    let E = current;
                    while (E.previousElementSibling) {
                        E = E.previousElementSibling;
                        C++;
                    }
                    path = `/${current.tagName}[${C+1}]` + path;
                    current = current.parentElement;
                }
                return { type: 'xpath', value: path };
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

                const locator = getLocator(e.target);
                const elementName = e.target.id || e.target.name || 'newElement';
                
                done({ name: elementName, type: locator.type, value: locator.value });
            };

            document.addEventListener('mouseover', mouseoverListener);
            document.addEventListener('mouseout', mouseoutListener);
            document.addEventListener('click', clickListener, true);
            """;
        return ((JavascriptExecutor) driver).executeAsyncScript(script);
    }
}