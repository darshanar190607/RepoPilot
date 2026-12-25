package com.repomind.backend.scanner;

import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Extracts Maven dependencies from {@code pom.xml} with XXE protections enabled
 * and basic {@code ${property}} placeholder resolution.
 */
@Component
public class MavenScanner {

    private static final String ECOSYSTEM = "Maven";

    public List<ParsedDependency> parsePomXml(String filePath, String content) {
        List<ParsedDependency> deps = new ArrayList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setExpandEntityReferences(false);

            Document doc = factory.newDocumentBuilder().parse(
                    new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))
            );

            Map<String, String> properties = extractProperties(doc);
            NodeList depNodes = doc.getElementsByTagName("dependency");
            for (int i = 0; i < depNodes.getLength(); i++) {
                if (!(depNodes.item(i) instanceof Element depElem)) {
                    continue;
                }
                String groupId = textOf(depElem, "groupId");
                String artifactId = textOf(depElem, "artifactId");
                String version = resolveProperty(textOf(depElem, "version"), properties);
                if (!groupId.isBlank() && !artifactId.isBlank() && !version.isBlank() && !version.contains("${")) {
                    deps.add(new ParsedDependency(groupId + ":" + artifactId, version, ECOSYSTEM, filePath));
                }
            }
        } catch (Exception ignored) {
            // Malformed pom.xml should not abort the scan
        }
        return deps;
    }

    private Map<String, String> extractProperties(Document doc) {
        Map<String, String> props = new HashMap<>();
        NodeList propsNodes = doc.getElementsByTagName("properties");
        if (propsNodes.getLength() > 0 && propsNodes.item(0) instanceof Element propsElem) {
            NodeList children = propsElem.getChildNodes();
            for (int i = 0; i < children.getLength(); i++) {
                if (children.item(i) instanceof Element child) {
                    props.put(child.getTagName(), child.getTextContent().trim());
                }
            }
        }
        return props;
    }

    private String textOf(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) {
            return "";
        }
        return nodes.item(0).getTextContent().trim();
    }

    private String resolveProperty(String value, Map<String, String> properties) {
        if (value == null || !value.startsWith("${") || !value.endsWith("}")) {
            return value == null ? "" : value;
        }
        String key = value.substring(2, value.length() - 1);
        return properties.getOrDefault(key, value);
    }
}
