package com.apitestingide;

import com.apitestingide.model.ApiRequest;
import com.apitestingide.model.Collection;
import com.apitestingide.runners.TestScriptRunner;
import com.apitestingide.services.DatabaseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.fxmisc.richtext.CodeArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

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

    private TreeItem<Object> rootNode;
    private DatabaseService databaseService;
    private TestScriptRunner testScriptRunner;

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

        // Authorization
        authTypeComboBox.getItems().addAll("No Auth", "Basic Auth", "Bearer Token");
        authTypeComboBox.setValue("No Auth");
        basicAuthGrid.setVisible(false);
        bearerTokenGrid.setVisible(false);

        authTypeComboBox.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            basicAuthGrid.setVisible("Basic Auth".equals(newValue));
            bearerTokenGrid.setVisible("Bearer Token".equals(newValue));
        });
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

        String authType = request.getAuthType() != null ? request.getAuthType() : "No Auth";
        authTypeComboBox.setValue(authType);
        basicAuthUsernameField.setText(request.getBasicAuthUsername());
        basicAuthPasswordField.setText(request.getBasicAuthPassword());
        bearerTokenField.setText(request.getBearerToken());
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