package com.apitestingide;

import com.apitestingide.model.ApiRequest;
import com.apitestingide.model.Collection;
import com.apitestingide.model.HeaderParameter;
import com.apitestingide.runners.TestScriptRunner;
import com.apitestingide.services.DatabaseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import com.apitestingide.util.InMemoryJavaCompiler;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.GridPane;
import org.fxmisc.richtext.CodeArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.TestListenerAdapter;
import org.testng.TestNG;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainViewController {

    private static final Logger logger = LoggerFactory.getLogger(MainViewController.class);

    @FXML
    private ComboBox<String> methodComboBox;

    @FXML
    private TextField urlTextField;

    @FXML
    private Button sendButton;

    @FXML
    private CodeArea requestBodyCodeArea;

    @FXML
    private CodeArea responseBodyCodeArea;

    @FXML
    private CodeArea testScriptCodeArea;

    @FXML
    private TreeView<Object> collectionsTreeView;

    @FXML
    private ComboBox<String> authTypeComboBox;

    @FXML
    private GridPane basicAuthGrid;

    @FXML
    private TextField basicAuthUsernameField;

    @FXML
    private PasswordField basicAuthPasswordField;

    @FXML
    private GridPane bearerTokenGrid;

    @FXML
    private TextField bearerTokenField;

    @FXML
    private CodeArea consoleArea;

    @FXML
    private CodeArea testCaseCodeArea;

    @FXML
    private TableView<HeaderParameter> headersTableView;

    @FXML
    private TableColumn<HeaderParameter, String> headerColumn;

    @FXML
    private TableColumn<HeaderParameter, String> valueColumn;

    @FXML
    private Button generateCodeButton;

    @FXML
    private Button runTestButton;

    private TreeItem<Object> rootNode;
    private DatabaseService databaseService;
    private TestScriptRunner testScriptRunner;
    private ObservableList<HeaderParameter> headerParameters = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        databaseService = new DatabaseService();
        testScriptRunner = new TestScriptRunner();

        methodComboBox.getItems().addAll("GET", "POST", "PUT", "DELETE");
        methodComboBox.setValue("GET");

        rootNode = new TreeItem<>("Collections");
        collectionsTreeView.setRoot(rootNode);
        collectionsTreeView.setShowRoot(false);

        loadCollectionsFromDb();

        collectionsTreeView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.getValue() instanceof ApiRequest) {
                loadRequest((ApiRequest) newValue.getValue());
            }
        });

        // Apply syntax highlighting
        responseBodyCodeArea.textProperty().addListener((obs, oldText, newText) -> {
            responseBodyCodeArea.setStyleSpans(0, com.apitestingide.util.JsonSyntaxHighlighter.computeHighlighting(newText));
        });

        requestBodyCodeArea.textProperty().addListener((obs, oldText, newText) -> {
            requestBodyCodeArea.setStyleSpans(0, com.apitestingide.util.JsonSyntaxHighlighter.computeHighlighting(newText));
        });

        com.apitestingide.util.JavaSyntaxHighlighter.applyHighlighting(testCaseCodeArea);

        // Authorization
        authTypeComboBox.getItems().addAll("No Auth", "Basic Auth", "Bearer Token");
        authTypeComboBox.setValue("No Auth");
        basicAuthGrid.setVisible(false);
        bearerTokenGrid.setVisible(false);

        authTypeComboBox.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            basicAuthGrid.setVisible("Basic Auth".equals(newValue));
            bearerTokenGrid.setVisible("Bearer Token".equals(newValue));
        });

        // Headers Table
        headersTableView.setItems(headerParameters);
        headerColumn.setCellValueFactory(cellData -> cellData.getValue().headerProperty());
        valueColumn.setCellValueFactory(cellData -> cellData.getValue().valueProperty());

        headersTableView.setEditable(true);
        headerColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        valueColumn.setCellFactory(TextFieldTableCell.forTableColumn());

        headerColumn.setOnEditCommit(event -> {
            HeaderParameter header = event.getRowValue();
            header.setHeader(event.getNewValue());
        });
        valueColumn.setOnEditCommit(event -> {
            HeaderParameter header = event.getRowValue();
            header.setValue(event.getNewValue());
        });
    }

    @FXML
    private void onAddHeaderClick() {
        headerParameters.add(new HeaderParameter("New-Header", "value"));
    }

    @FXML
    private void onRemoveHeaderClick() {
        headerParameters.remove(headersTableView.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void onGenerateCodeClick() {
        StringBuilder codeBuilder = new StringBuilder();
        codeBuilder.append("given()\n");

        String authType = authTypeComboBox.getValue();
        if ("Basic Auth".equals(authType)) {
            codeBuilder.append(String.format("        .auth().basic(\"%s\", \"%s\")\n", basicAuthUsernameField.getText(), basicAuthPasswordField.getText()));
        } else if ("Bearer Token".equals(authType)) {
            codeBuilder.append(String.format("        .auth().oauth2(\"%s\")\n", bearerTokenField.getText()));
        }

        for (HeaderParameter header : headerParameters) {
            if (header.getHeader() != null && !header.getHeader().isEmpty() &&
                header.getValue() != null && !header.getValue().isEmpty()) {
                codeBuilder.append(String.format("        .header(\"%s\", \"%s\")\n", header.getHeader(), header.getValue()));
            }
        }

        String requestBody = requestBodyCodeArea.getText();
        if (requestBody != null && !requestBody.trim().isEmpty()) {
            codeBuilder.append("        .contentType(\"application/json\")\n");
            codeBuilder.append("        .body(\"\"\"\n");
            codeBuilder.append(requestBody);
            codeBuilder.append("\n        \"\"\")\n");
        }

        codeBuilder.append(".when()\n");
        codeBuilder.append(String.format("        .%s(\"%s\")\n", methodComboBox.getValue().toLowerCase(), urlTextField.getText()));
        codeBuilder.append(".then()\n");
        codeBuilder.append("        // Add your assertions here\n");
        codeBuilder.append("        .statusCode(200);\n");

        testCaseCodeArea.insertText(testCaseCodeArea.getCaretPosition(), codeBuilder.toString());
    }

    @FXML
    private void onRunTestClick() {
        consoleArea.clear();
        String sourceCode = testCaseCodeArea.getText();

        new Thread(() -> {
            try {
                String fullClassName = extractClassName(sourceCode);
                if (fullClassName == null) {
                    Platform.runLater(() -> consoleArea.replaceText("Could not find class name in test code."));
                    return;
                }

                Platform.runLater(() -> consoleArea.replaceText("Compiling test code..."));
                Map<String, byte[]> compiledCode = InMemoryJavaCompiler.compile(fullClassName, sourceCode);

                Platform.runLater(() -> consoleArea.appendText("\nCompilation successful. Running tests..."));

                DynamicClassLoader classLoader = new DynamicClassLoader(compiledCode);
                Class<?> testClass = classLoader.loadClass(fullClassName);

                TestNG testng = new TestNG();
                testng.setTestClasses(new Class<?>[]{testClass});
                TestListenerAdapter tla = new TestListenerAdapter();
                testng.addListener(tla);

                testng.run();

                StringBuilder resultBuilder = new StringBuilder();
                resultBuilder.append("\n\n--- Test Results ---\n");
                resultBuilder.append("Passed: ").append(tla.getPassedTests().size()).append("\n");
                resultBuilder.append("Failed: ").append(tla.getFailedTests().size()).append("\n");
                resultBuilder.append("Skipped: ").append(tla.getSkippedTests().size()).append("\n");

                if (!tla.getFailedTests().isEmpty()) {
                    resultBuilder.append("\n--- Failures ---\n");
                    for (ITestResult result : tla.getFailedTests()) {
                        resultBuilder.append("Test: ").append(result.getName()).append("\n");
                        resultBuilder.append("Error: ").append(result.getThrowable().getMessage()).append("\n");
                        for (StackTraceElement ste : result.getThrowable().getStackTrace()) {
                            resultBuilder.append("  ").append(ste.toString()).append("\n");
                        }
                        resultBuilder.append("\n");
                    }
                }
                Platform.runLater(() -> consoleArea.appendText(resultBuilder.toString()));

            } catch (Exception e) {
                Platform.runLater(() -> consoleArea.appendText("\nAn error occurred during test execution:\n" + e.getMessage()));
            }
        }).start();
    }
    
    private String extractClassName(String sourceCode) {
        Pattern pattern = Pattern.compile("public class (\\w+)");
        Matcher matcher = pattern.matcher(sourceCode);
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        // Let's try to find package as well
        Pattern packagePattern = Pattern.compile("package ([\\w.]+);");
        Matcher packageMatcher = packagePattern.matcher(sourceCode);
        String packageName = "";
        if (packageMatcher.find()) {
            packageName = packageMatcher.group(1) + ".";
        }

        pattern = Pattern.compile("class (\\w+)");
        matcher = pattern.matcher(sourceCode);
        if (matcher.find()) {
            return packageName + matcher.group(1);
        }

        return null;
    }
    
    private void loadCollectionsFromDb() {
        List<Collection> collections = databaseService.loadCollections();
        for (Collection collection : collections) {
            TreeItem<Object> collectionNode = new TreeItem<>(collection);
            rootNode.getChildren().add(collectionNode);
            for (ApiRequest request : collection.getRequests()) {
                collectionNode.getChildren().add(new TreeItem<>(request));
            }
        }
    }

    @FXML
    private void onNewCollectionClick() {
        TextInputDialog dialog = new TextInputDialog("New Collection");
        dialog.setTitle("New Collection");
        dialog.setHeaderText("Create a new request collection");
        dialog.setContentText("Please enter the collection name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            Collection newCollection = new Collection(name);
            databaseService.saveCollection(newCollection);
            TreeItem<Object> collectionNode = new TreeItem<>(newCollection);
            rootNode.getChildren().add(collectionNode);
        });
    }

    @FXML
    private void onSaveRequestClick() {
        TreeItem<Object> selectedNode = collectionsTreeView.getSelectionModel().getSelectedItem();
        if (selectedNode == null || selectedNode.getValue() instanceof ApiRequest) {
            selectedNode = selectedNode != null ? selectedNode.getParent() : rootNode.getChildren().stream().findFirst().orElse(null);
        }

        if (selectedNode == null) {
            Platform.runLater(() -> responseBodyCodeArea.replaceText("Please select a collection to save the request to."));
            return;
        }

        if (!(selectedNode.getValue() instanceof Collection)) {
             Platform.runLater(() -> responseBodyCodeArea.replaceText("Please select a collection to save the request to."));
            return;
        }

        final TreeItem<Object> finalSelectedNode = selectedNode;
        Collection selectedCollection = (Collection) finalSelectedNode.getValue();

        TextInputDialog dialog = new TextInputDialog("New Request");
        dialog.setTitle("Save Request");
        dialog.setHeaderText("Save the current API request");
        dialog.setContentText("Please enter the request name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            ApiRequest newRequest = new ApiRequest(
                name,
                methodComboBox.getValue(),
                urlTextField.getText(),
                requestBodyCodeArea.getText()
            );
            newRequest.setTestScript(testScriptCodeArea.getText());
            newRequest.setAuthType(authTypeComboBox.getValue());
            newRequest.setBasicAuthUsername(basicAuthUsernameField.getText());
            newRequest.setBasicAuthPassword(basicAuthPasswordField.getText());
            newRequest.setBearerToken(bearerTokenField.getText());
            newRequest.setHeaders(new ArrayList<>(headerParameters));
            newRequest.setTestCaseScript(testCaseCodeArea.getText());

            selectedCollection.addRequest(newRequest);
            databaseService.saveApiRequest(newRequest, selectedCollection.getId());

            TreeItem<Object> requestNode = new TreeItem<>(newRequest);
            finalSelectedNode.getChildren().add(requestNode);
        });
    }

    private void loadRequest(ApiRequest request) {
        methodComboBox.setValue(request.getMethod());
        urlTextField.setText(request.getUrl());
        requestBodyCodeArea.replaceText(request.getBody() != null ? request.getBody() : "");
        testScriptCodeArea.replaceText(request.getTestScript() != null ? request.getTestScript() : "");
        
        if (request.getTestCaseScript() != null && !request.getTestCaseScript().isEmpty()) {
            testCaseCodeArea.replaceText(request.getTestCaseScript());
        } else {
            testCaseCodeArea.replaceText(getBoilerplateText());
        }

        headerParameters.clear();
        if (request.getHeaders() != null) {
            headerParameters.addAll(request.getHeaders());
        }

        String authType = request.getAuthType() != null ? request.getAuthType() : "No Auth";
        authTypeComboBox.setValue(authType);
        basicAuthUsernameField.setText(request.getBasicAuthUsername());
        basicAuthPasswordField.setText(request.getBasicAuthPassword());
        bearerTokenField.setText(request.getBearerToken());
    }

    @FXML
    private void onNewRequestClick() {
        collectionsTreeView.getSelectionModel().clearSelection();
        methodComboBox.setValue("GET");
        urlTextField.clear();
        requestBodyCodeArea.clear();
        testScriptCodeArea.clear();
        headerParameters.clear();
        authTypeComboBox.setValue("No Auth");
        basicAuthUsernameField.clear();
        basicAuthPasswordField.clear();
        bearerTokenField.clear();
        testCaseCodeArea.replaceText(getBoilerplateText());
        responseBodyCodeArea.clear();
        consoleArea.clear();
    }

    private String getBoilerplateText() {
        return "import org.testng.annotations.Test;\n" +
               "import static io.restassured.RestAssured.*;\n" +
               "import static org.hamcrest.Matchers.*;\n\n" +
               "public class NewApiTest {\n\n" +
               "    @Test\n" +
               "    public void test() {\n" +
               "        // <<-- Place your cursor here and click 'Generate Code'\n" +
               "    }\n" +
               "}\n";
    }

    @FXML
    private void onSendButtonClick() {
        String method = methodComboBox.getValue();
        String url = urlTextField.getText();
        String requestBody = requestBodyCodeArea.getText();
        String testScript = testScriptCodeArea.getText();

        if (method == null || url == null || url.trim().isEmpty()) {
            Platform.runLater(() -> responseBodyCodeArea.replaceText("Please select a method and enter a URL."));
            return;
        }

        logger.info("Sending {} request to {}", method, url);

        // Run network operations on a separate thread to avoid blocking the UI
        new Thread(() -> {
            try {
                RequestSpecification request = RestAssured.given();

                // Apply Authentication
                String authType = authTypeComboBox.getValue();
                if ("Basic Auth".equals(authType)) {
                    request.auth().basic(basicAuthUsernameField.getText(), basicAuthPasswordField.getText());
                } else if ("Bearer Token".equals(authType)) {
                    request.auth().oauth2(bearerTokenField.getText());
                }
                
                // Add Headers
                for (HeaderParameter header : headerParameters) {
                    if (header.getHeader() != null && !header.getHeader().isEmpty() &&
                        header.getValue() != null && !header.getValue().isEmpty()) {
                        request.header(header.getHeader(), header.getValue());
                    }
                }

                if (requestBody != null && !requestBody.trim().isEmpty()) {
                    request.body(requestBody);
                    request.contentType("application/json");
                }

                Response response = request.request(method, url);

                // Execute test script
                testScriptRunner.execute(testScript, response);

                String responseBody = response.getBody().asString();
                String contentType = response.getContentType();
                int statusCode = response.getStatusCode();

                logger.info("Response status code: {}", statusCode);
                logger.debug("Response body: {}", responseBody);

                if (contentType != null && contentType.contains("application/json") && !responseBody.isEmpty()) {
                    ObjectMapper objectMapper = new ObjectMapper();
                    objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
                    Object json = objectMapper.readValue(responseBody, Object.class);
                    String prettyJson = objectMapper.writeValueAsString(json);
                    Platform.runLater(() -> responseBodyCodeArea.replaceText(prettyJson));
                } else {
                    Platform.runLater(() -> responseBodyCodeArea.replaceText(responseBody));
                }

            } catch (Exception e) {
                logger.error("An error occurred while sending the request", e);
                Platform.runLater(() -> responseBodyCodeArea.replaceText("Error: " + e.getMessage()));
            }
        }).start();
    }
}
class DynamicClassLoader extends ClassLoader {
    private final Map<String, byte[]> classes;

    public DynamicClassLoader(Map<String, byte[]> classes) {
        this.classes = classes;
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        byte[] classBytes = classes.get(name);
        if (classBytes == null) {
            return super.findClass(name);
        }
        return defineClass(name, classBytes, 0, classBytes.length);
    }
}