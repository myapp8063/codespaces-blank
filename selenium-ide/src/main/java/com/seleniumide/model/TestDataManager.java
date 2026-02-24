package com.seleniumide.model;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import java.io.File;

public class TestDataManager {

    public static TestData loadFromFile(File file) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(TestData.class);
        return (TestData) context.createUnmarshaller().unmarshal(file);
    }

    public static void saveToFile(TestData testData, File file) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(TestData.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        marshaller.marshal(testData, file);
    }
}