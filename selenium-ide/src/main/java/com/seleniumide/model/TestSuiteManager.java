package com.seleniumide.model;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import java.io.File;

public class TestSuiteManager {

    public static TestSuite loadFromFile(File file) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(TestSuite.class);
        return (TestSuite) context.createUnmarshaller().unmarshal(file);
    }

    public static void saveToFile(TestSuite testSuite, File file) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(TestSuite.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        marshaller.marshal(testSuite, file);
    }
}