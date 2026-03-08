package com.unifiedteststudio.etltestingide.models;

public class CsvConnectionDetails extends ConnectionDetails {

    private String filePath;

    public CsvConnectionDetails(String name, String filePath) {
        super(name);
        this.filePath = filePath;
    }

    @Override
    public String getConnectionType() {
        return "CSV File";
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
