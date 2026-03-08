package com.yourcompany.etlide.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.etlide.model.mapping.TableMappingModel;

import java.io.File;

public class MappingStore {

    private static final String FILE = "column-mapping.json";

    public static void saveMapping(TableMappingModel model) {
        try {
            new ObjectMapper().writerWithDefaultPrettyPrinter()
                    .writeValue(new File(FILE), model);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static TableMappingModel loadMapping() {
        try {
            return new ObjectMapper().readValue(new File(FILE), TableMappingModel.class);
        } catch (Exception e) {
            return null;
        }
    }
}