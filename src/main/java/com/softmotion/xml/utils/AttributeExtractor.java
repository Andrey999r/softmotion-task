package com.softmotion.xml.utils;

import groovy.xml.slurpersupport.GPathResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AttributeExtractor {
    private static List<String> getCurrencyAttributes(GPathResult currencyTable) {
        GPathResult attributeName = null;
        List<String> attributes = new ArrayList<>();
        attributeName = (GPathResult) currencyTable.getProperty("@id");
        attributes.add(attributeName.name());
        attributeName = (GPathResult) currencyTable.getProperty("@rate");
        attributes.add(attributeName.name());
        return attributes;
    }

    private static List<String> getOfferAttributes(GPathResult offerTable) {
        List<String> attributes = new ArrayList<>();

        GPathResult attributeName = null;
        attributeName = (GPathResult) offerTable.getProperty("@id");
        attributes.add(attributeName.name());
        attributeName = (GPathResult) offerTable.getProperty("@available");
        attributes.add(attributeName.name());

        return attributes;
    }

    private static List<String> getCategoryAttributes(GPathResult categoryTable) {
        List<String> attributes = new ArrayList<>();
        GPathResult attributeName = null;
        attributeName = (GPathResult) categoryTable.getProperty("@id");
        attributes.add(attributeName.name());
        attributeName = (GPathResult) categoryTable.getProperty("@parentId");
        attributes.add(attributeName.name());
        attributes.add("name");
        return attributes;
    }

    public static List<String> getAttributes(GPathResult table) {
        return switch (table.name()) {
            case "currency" -> getCurrencyAttributes(table);
            case "offer" -> getOfferAttributes(table);
            case "category" -> getCategoryAttributes(table);
            default -> Collections.emptyList();
        };
    }
}
