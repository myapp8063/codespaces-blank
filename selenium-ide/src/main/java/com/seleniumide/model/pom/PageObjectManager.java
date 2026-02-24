package com.seleniumide.model.pom;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import java.io.File;

public class PageObjectManager {

    public static PageObject loadFromFile(File file) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(PageObject.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        return (PageObject) unmarshaller.unmarshal(file);
    }

    public static void saveToFile(PageObject pageObject, File file) throws JAXBException {
        JAXBContext context = JAXBContext.newInstance(PageObject.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        marshaller.marshal(pageObject, file);
    }
}