package com.softmotion.xml.utils;

import com.softmotion.domain.entities.Currency;
import com.softmotion.domain.entities.Offer;
import groovy.xml.slurpersupport.GPathResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ValueExtractor {

    /*
     * =========================
     * OFFER
     * =========================
     */
    public static List<Map<String, Object>> getAllOfferValues(GPathResult offer) {

        GPathResult offersParent = offer.parent();
        List<Map<String, Object>> allOffersData = new ArrayList<>();

        for (Object o : offersParent.children()) {

            GPathResult offerNode = (GPathResult) o;
            Offer offerEntity = new Offer();

            Map<String, Object> offerValues = new LinkedHashMap<>();

            offerValues.put("id", ((GPathResult) offerNode.getProperty("@id")).text());
            String availableStr = ((GPathResult) offerNode.getProperty("@available")).text();
            offerValues.put("available", Boolean.parseBoolean(availableStr));

            for (String fieldName : offerEntity) {

                if (fieldName.equals("id") || fieldName.equals("available"))
                    continue;

                GPathResult fieldNode = (GPathResult) offerNode.getProperty(fieldName);

                if (fieldName.equals("param")) {

                    List<Map<String, Object>> paramList = new ArrayList<>();

                    if (fieldNode != null) {
                        for (Object pObj : fieldNode) {

                            GPathResult paramNode = (GPathResult) pObj;

                            Map<String, Object> paramMap = new LinkedHashMap<>();

                            String name = ((GPathResult) paramNode.getProperty("@name")).text();
                            String value = paramNode.text();

                            paramMap.put(name, value);
                            paramList.add(paramMap);
                        }
                    }

                    offerValues.put("param", paramList);

                } else {

                    List<Object> values = new ArrayList<>();

                    if (fieldNode != null) {
                        for (Object valObj : fieldNode) {
                            GPathResult valNode = (GPathResult) valObj;
                            values.add(valNode.text());
                        }
                    }

                    if (values.size() == 1)
                        offerValues.put(fieldName, values.get(0));
                    else
                        offerValues.put(fieldName, values);
                }
            }

            allOffersData.add(offerValues);
        }

        return allOffersData;
    }


    /*
     * =========================
     * CATEGORY
     * =========================
     */
    public static List<Map<String, Object>> getAllCategoryValues(GPathResult category) {

        List<Map<String, Object>> result = new ArrayList<>();
        GPathResult categories = category.parent();

        for (Object o : categories.children()) {

            GPathResult child = (GPathResult) o;

            Map<String, Object> values = new LinkedHashMap<>();

            values.put("id", ((GPathResult) child.getProperty("@id")).text());

            GPathResult parentAttr = (GPathResult) child.getProperty("@parentId");
            String parentText = parentAttr.text();

            if (parentText != null && !parentText.isBlank()) {
                values.put("parentId", Long.parseLong(parentText));
            }


            values.put("name", child.text());

            result.add(values);
        }

        return result;
    }


    /*
     * =========================
     * CURRENCY
     * =========================
     */
    public static List<Map<String, Object>> getAllCurrencyValues(GPathResult currency) {

        List<Map<String, Object>> entityFields = new ArrayList<>();
        GPathResult currencies = currency.parent();

        Currency currencyEntity = new Currency();

        for (Object o : currencies.children()) {

            Map<String, Object> values = new LinkedHashMap<>();
            GPathResult child = (GPathResult) o;

            for (String fieldName : currencyEntity) {

                GPathResult field = (GPathResult) child.getProperty(fieldName);

                if (field != null) {
                    for (Object obj : field) {
                        GPathResult node = (GPathResult) obj;
                        values.put(node.name(), node.text());
                    }
                }
            }

            entityFields.add(values);
        }

        return entityFields;
    }
}
