package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertyActionTest {

    /**
     * Minimal {@link Attributes} implementation sufficient for the tests.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void add(String qName, String value) {
            map.put(qName, value);
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            return (String) map.keySet().toArray()[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return map.get(getQName(index));
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String name : map.keySet()) {
                if (name.equals(qName)) {
                    return i;
                }
                i++;
            }
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getURI(int index) {
            return "";
        }
    }

    @Test
    public void testValidPreconditionsAlwaysReturnsTrue() {
        PropertyAction action = new PropertyAction();

        // deprecated element – should still return true
        boolean resultDeprecated = action.validPreconditions(null, "substitutionProperty", new SimpleAttributes());
        assertTrue("validPreconditions must return true for deprecated element", resultDeprecated);

        // normal element – also true
        boolean resultNormal = action.validPreconditions(null, "property", new SimpleAttributes());
        assertTrue("validPreconditions must return true for normal element", resultNormal);
    }

    @Test
    public void testBuildCurrentModelPopulatesAllAttributes() {
        // Prepare attributes with every supported key
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(Action.NAME_ATTRIBUTE, "myName");
        attrs.add(Action.VALUE_ATTRIBUTE, "myValue");
        attrs.add(Action.FILE_ATTRIBUTE, "myFile");
        attrs.add(PropertyAction.RESOURCE_ATTRIBUTE, "myResource");
        attrs.add(Action.SCOPE_ATTRIBUTE, "myScope");

        PropertyAction action = new PropertyAction();

        Model model = action.buildCurrentModel(null, "property", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;

        assertEquals("myName", propModel.getName());
        assertEquals("myValue", propModel.getValue());
        assertEquals("myFile", propModel.getFile());
        assertEquals("myResource", propModel.getResource());
        assertEquals("myScope", propModel.getScopeStr());
    }

    @Test
    public void testBuildCurrentModelHandlesMissingOptionalAttributes() {
        // Only the mandatory 'name' attribute is supplied; everything else is omitted
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(Action.NAME_ATTRIBUTE, "onlyName");

        PropertyAction action = new PropertyAction();

        Model model = action.buildCurrentModel(null, "property", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;

        assertEquals("onlyName", propModel.getName());
        assertNull("Value should be null when not supplied", propModel.getValue());
        assertNull("File should be null when not supplied", propModel.getFile());
        assertNull("Resource should be null when not supplied", propModel.getResource());
        assertNull("Scope should be null when not supplied", propModel.getScopeStr());
    }

    @Test
    public void testBuildCurrentModelWithEmptyStrings() {
        // Attributes contain empty strings – they should be stored as empty strings, not converted to null
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(Action.NAME_ATTRIBUTE, "");
        attrs.add(Action.VALUE_ATTRIBUTE, "");
        attrs.add(Action.FILE_ATTRIBUTE, "");
        attrs.add(PropertyAction.RESOURCE_ATTRIBUTE, "");
        attrs.add(Action.SCOPE_ATTRIBUTE, "");

        PropertyAction action = new PropertyAction();

        Model model = action.buildCurrentModel(null, "property", attrs);
        assertNotNull("Model must not be null", model);
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) model;

        assertEquals("", propModel.getName());
        assertEquals("", propModel.getValue());
        assertEquals("", propModel.getFile());
        assertEquals("", propModel.getResource());
        assertEquals("", propModel.getScopeStr());
    }
}
