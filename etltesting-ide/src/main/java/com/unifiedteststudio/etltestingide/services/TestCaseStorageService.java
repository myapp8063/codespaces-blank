package com.unifiedteststudio.etltestingide.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.unifiedteststudio.etltestingide.models.TestCase;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TestCaseStorageService {

    private static final String STORAGE_FILE = "etl_testcases.json";
    private final ObjectMapper objectMapper;

    public TestCaseStorageService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void saveTestCases(List<TestCase> testCases) throws IOException {
        objectMapper.writeValue(new File(STORAGE_FILE), testCases);
    }

    public List<TestCase> loadTestCases() throws IOException {
        File file = new File(STORAGE_FILE);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        return objectMapper.readValue(file, new TypeReference<List<TestCase>>() {});
    }
}
