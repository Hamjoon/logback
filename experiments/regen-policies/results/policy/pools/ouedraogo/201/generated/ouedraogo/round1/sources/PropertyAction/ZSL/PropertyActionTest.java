package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyActionTest {

    /**
     * Simple {@link Attributes} implementation that stores a map of qName → value.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void set(String qName, String value) {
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
            return (String) map.values().toArray()[index];
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) {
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
    }

    /**
     * Minimal concrete {@link Context} implementation – we do not need any
     * special behaviour for the tests.
     */
    private static class DummyContext extends Context {
        // No additional behaviour required.
    }

    /**
     * A concrete subclass of {@link PropertyAction} that exposes the protected
     * methods and captures calls to {@code addWarn}.
     */
    private static class TestablePropertyAction extends PropertyAction {
        private final List<String> warnedMessages = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnedMessages.add(msg);
        }

        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String localName,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, localName, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        public List<String> getWarnings() {
            return warnedMessages;
        }
    }

    /**
     * Helper to create a {@link SaxEventInterpretationContext} with a dummy
     * {@link Context}. The interpreter argument can be {@code null} because
     * the tests never invoke methods that need it.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(new DummyContext(), null);
    }

    @Test
    public void validPreconditionsReturnsTrueAndAddsWarningForDeprecatedElement() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes(); // no attributes needed for this test

        boolean result = action.callValidPreconditions(ctx, "substitutionProperty", attrs);

        assertTrue("validPreconditions must always return true", result);
        List<String> warnings = action.getWarnings();
        assertEquals("Exactly one warning should be added for deprecated element", 1, warnings.size());
        assertThat(warnings.get(0), containsString("[substitutionProperty] element has been deprecated"));
    }

    @Test
    public void validPreconditionsReturnsTrueWithoutWarningForOtherElement() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes();

        boolean result = action.callValidPreconditions(ctx, "property", attrs);

        assertTrue("validPreconditions must always return true", result);
        assertTrue("No warnings should be recorded for non‑deprecated elements", action.getWarnings().isEmpty());
    }

    @Test
    public void buildCurrentModelPopulatesAllFieldsWhenAttributesPresent() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.NAME_ATTRIBUTE, "myProp");
        attrs.set(Action.VALUE_ATTRIBUTE, "myValue");
        attrs.set(Action.FILE_ATTRIBUTE, "myFile.txt");
        attrs.set(PropertyAction.RESOURCE_ATTRIBUTE, "myResource.xml");
        attrs.set(Action.SCOPE_ATTRIBUTE, "context");

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);

        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);

        PropertyModel pm = (PropertyModel) model;
        assertEquals("myProp", pm.getName());
        assertEquals("myValue", pm.getValue());
        assertEquals("myFile.txt", pm.getFile());
        assertEquals("myResource.xml", pm.getResource());
        assertEquals("context", pm.getScopeStr());
    }

    @Test
    public void buildCurrentModelHandlesMissingOptionalAttributesGracefully() {
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes();
        // Only set the mandatory name attribute; others are omitted.
        attrs.set(Action.NAME_ATTRIBUTE, "onlyName");

        Model model = action.callBuildCurrentModel(ctx, "property", attrs);

        assertNotNull("Model should not be null even when optional attributes are missing", model);
        assertTrue("Model should be an instance of PropertyModel", model instanceof PropertyModel);

        PropertyModel pm = (PropertyModel) model;
        assertEquals("onlyName", pm.getName());
        assertNull("Value should be null when not supplied", pm.getValue());
        assertNull("File should be null when not supplied", pm.getFile());
        assertNull("Resource should be null when not supplied", pm.getResource());
        assertNull("Scope should be null when not supplied", pm.getScopeStr());
    }
}
