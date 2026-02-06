package com.softmotion.xml.config;

import com.softmotion.exceptions.ExceptionModel;
import groovy.xml.XmlSlurper;
import groovy.xml.slurpersupport.GPathResult;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.time.Instant;

public class XmlParserConfig {
    protected static final String urlOfFile = "https://expro.ru/bitrix/catalog_export/export_Sai.xml";
    private static final String rootNode = "shop";

    private static XmlSlurper getXmlSlurper() {
        XmlSlurper slurper = null;
        try {
            slurper = new XmlSlurper();
            slurper.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            slurper.setFeature("http://apache.org/xml/features/disallow-doctype-decl", false);

            slurper.setFeature("http://xml.org/sax/features/external-general-entities", false);
            slurper.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            slurper.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);

        } catch (ParserConfigurationException | SAXException e) {
            ExceptionModel message = ExceptionModel.builder()
                    .shortMessage("Ошибка в предоставлении объекта XmlSlurper")
                    .detailedMessage(e.getMessage())
                    .timeOfException(Instant.now())
                    .build();
            throw new RuntimeException(message.toString());
        }
        return slurper;
    }

    public static GPathResult getRoot() {
        GPathResult root;
        try {
            XmlSlurper slurper = getXmlSlurper();
            root = (GPathResult) slurper.parse(urlOfFile).getProperty(rootNode);
        } catch (IOException | SAXException e) {
            ExceptionModel message = ExceptionModel.builder()
                    .shortMessage("Ошибка в предоставлении объекта корня xml-файла")
                    .detailedMessage(e.getMessage())
                    .timeOfException(Instant.now())
                    .build();
            throw new RuntimeException(message.toString());
        }
        return root;
    }
}
