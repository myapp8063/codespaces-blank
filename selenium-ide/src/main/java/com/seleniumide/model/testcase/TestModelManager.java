package com.seleniumide.model.testcase;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import java.io.File;
import java.io.StringWriter;

public class TestModelManager {

    public static String getXml(TestCase testCase) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(TestCase.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

        StringWriter sw = new StringWriter();
        marshaller.marshal(testCase, sw);
        return sw.toString();
    }

    public static TestCase loadFromFile(File file) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(TestCase.class);
        return (TestCase) context.createUnmarshaller().unmarshal(file);
    }

    public static void saveToFile(TestCase testCase, File file) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(TestCase.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        marshaller.marshal(testCase, file);
    }
}