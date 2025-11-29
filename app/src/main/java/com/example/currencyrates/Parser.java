package com.example.currencyrates;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

public class Parser {

    public static List<CurrencyRate> parseCurrencyRates(String xmlData) throws Exception {
        List<CurrencyRate> result = new ArrayList<>();

        if (xmlData == null || xmlData.isEmpty()) {
            return result;
        }

        InputStream inputStream =
                new ByteArrayInputStream(xmlData.getBytes(StandardCharsets.UTF_8));

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(inputStream);
        document.getDocumentElement().normalize();

        NodeList itemNodes = document.getElementsByTagName("item");

        for (int i = 0; i < itemNodes.getLength(); i++) {
            Node node = itemNodes.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }

            Element itemElement = (Element) node;

            String code = getTagValue(itemElement, "targetCurrency");
            String name = getTagValue(itemElement, "targetName");
            String rateStr = getTagValue(itemElement, "exchangeRate");

            if (code == null || rateStr == null) {
                continue;
            }

            double rate;
            try {
                rate = Double.parseDouble(rateStr);
            } catch (NumberFormatException e) {
                continue;
            }

            if (name == null) {
                name = "";
            }

            result.add(new CurrencyRate(code, name, rate));
        }

        return result;
    }

    private static String getTagValue(Element parent, String tagName) {
        NodeList nodeList = parent.getElementsByTagName(tagName);
        if (nodeList == null || nodeList.getLength() == 0) {
            return null;
        }
        Node node = nodeList.item(0);
        if (node == null) {
            return null;
        }
        return node.getTextContent();
    }
}
