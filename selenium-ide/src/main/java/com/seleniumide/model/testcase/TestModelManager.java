package com.seleniumide.model.testcase;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import java.io.File;
import java.io.StringReader;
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

    public static TestCase loadFromXmlString(String xml) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(TestCase.class);
        StringReader reader = new StringReader(xml);
        return (TestCase) context.createUnmarshaller().unmarshal(reader);
    }

    public static void saveToFile(TestCase testCase, File file) throws JAXBException {
        org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(TestModelManager.class);
        logger.info("7b. Writing TestCase to file in TestModelManager: {}", file.getName());
        JAXBContext context = JAXBContext.newInstance(TestCase.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        marshaller.marshal(testCase, file);
    }

    public static void addStepToTestCase(File testCaseFile, TestStep newStep) throws JAXBException {
        TestCase testCase;
        if (testCaseFile.exists() && testCaseFile.length() > 0) {
            testCase = loadFromFile(testCaseFile);
        } else {
            testCase = new TestCase(); // Create a new one if it doesn't exist or is empty
            testCase.setTitle(testCaseFile.getName().replace(".utstest", ""));
        }
        testCase.getSteps().add(newStep);
        saveToFile(testCase, testCaseFile);
    }
}