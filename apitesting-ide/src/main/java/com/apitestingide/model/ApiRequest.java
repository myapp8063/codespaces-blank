package com.apitestingide.model;

import java.util.List;

public class ApiRequest {
    private String name;
    private String method;
    private String url;
    private String body;
    private String testScript;
    private int id;
    private String authType;
    private String basicAuthUsername;
    private String basicAuthPassword;
    private String bearerToken;
    private List<HeaderParameter> headers;
    private String testCaseScript;

    public ApiRequest(String name, String method, String url, String body) {
        this.name = name;
        this.method = method;
        this.url = url;
        this.body = body;
    }

    public List<HeaderParameter> getHeaders() {
        return headers;
    }

    public void setHeaders(List<HeaderParameter> headers) {
        this.headers = headers;
    }

    public String getTestCaseScript() {
        return testCaseScript;
    }

    public void setTestCaseScript(String testCaseScript) {
        this.testCaseScript = testCaseScript;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getTestScript() {
        return testScript;
    }

    public void setTestScript(String testScript) {
        this.testScript = testScript;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAuthType() {
        return authType;
    }

    public void setAuthType(String authType) {
        this.authType = authType;
    }

    public String getBasicAuthUsername() {
        return basicAuthUsername;
    }

    public void setBasicAuthUsername(String basicAuthUsername) {
        this.basicAuthUsername = basicAuthUsername;
    }

    public String getBasicAuthPassword() {
        return basicAuthPassword;
    }

    public void setBasicAuthPassword(String basicAuthPassword) {
        this.basicAuthPassword = basicAuthPassword;
    }

    public String getBearerToken() {
        return bearerToken;
    }

    public void setBearerToken(String bearerToken) {
        this.bearerToken = bearerToken;
    }

    @Override
    public String toString() {
        return name;
    }
}