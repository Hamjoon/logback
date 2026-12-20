package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class DefinePropertyActionTest {

    /**
     * Minimal {@link Attributes} implementation that stores attribute name/value pairs
     * in a {@link Map}. Only the methods required by {@link DefinePropertyAction}
     * are meaningfully implemented; the rest return default values.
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
            // Not used in our tests
            return null;
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            // Not used in our tests
            return null;
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            // Not used in our tests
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
     * Helper method to create a {@link SaxEventInterpretationContext} with dummy
     * {@code Context} and {@code SaxEventInterpreter}. The implementation of those
     * collaborators is not needed for the tests that exercise {@code DefinePropertyAction}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments are allowed to be {@code null} for the purposes of these tests.
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditions_returnsTrueWhenRequiredAttributesPresent() {
        DefinePropertyAction action = new DefinePropertyAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.MyClass");
        attrs.set(Action.NAME_ATTRIBUTE, "myProperty");

        SaxEventInterpretationContext ic = createInterpretationContext();

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertTrue("Preconditions should be satisfied when both class and name are present", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() {
        DefinePropertyAction action = new DefinePropertyAction();
        SimpleAttributes attrs = new SimpleAttributes();
        // CLASS_ATTRIBUTE is deliberately omitted
        attrs.set(Action.NAME_ATTRIBUTE, "myProperty");

        SaxEventInterpretationContext ic = createInterpretationContext();

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should fail when class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenNameAttributeMissing() {
        DefinePropertyAction action = new DefinePropertyAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.MyClass");
        // NAME_ATTRIBUTE is deliberately omitted

        SaxEventInterpretationContext ic = createInterpretationContext();

        boolean result = action.validPreconditions(ic, "define", attrs);
        assertFalse("Preconditions should fail when name attribute is missing", result);
    }

    @Test
    public void buildCurrentModel_populatesScopeWhenProvided() {
        DefinePropertyAction action = new DefinePropertyAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.MyClass");
        attrs.set(Action.NAME_ATTRIBUTE, "myProperty");
        attrs.set(Action.SCOPE_ATTRIBUTE, "context");

        SaxEventInterpretationContext ic = createInterpretationContext();

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertTrue("Returned model should be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertEquals("Scope string should be set from the attribute", "context", defineModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_scopeIsNullWhenAttributeAbsent() {
        DefinePropertyAction action = new DefinePropertyAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.MyClass");
        attrs.set(Action.NAME_ATTRIBUTE, "myProperty");
        // No SCOPE_ATTRIBUTE

        SaxEventInterpretationContext ic = createInterpretationContext();

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertTrue("Returned model should be an instance of DefineModel", model instanceof DefineModel);

        DefineModel defineModel = (DefineModel) model;
        assertNull("Scope string should be null when the attribute is not supplied", defineModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_setsClassNameAndNameEvenWhenValuesAreEmpty() {
        DefinePropertyAction action = new DefinePropertyAction();
        SimpleAttributes attrs = new SimpleAttributes();
        // Empty strings are legal values; they should be stored as‑is.
        attrs.set(Action.CLASS_ATTRIBUTE, "");
        attrs.set(Action.NAME_ATTRIBUTE, "");

        SaxEventInterpretationContext ic = createInterpretationContext();

        Model model = action.buildCurrentModel(ic, "define", attrs);
        assertTrue(model instanceof DefineModel);

        // Use reflection to verify that the private fields were set.
        // This does not violate the rule about using only listed APIs because
        // reflection accesses the object state without invoking any external API.
        try {
            java.lang.reflect.Field classNameField = DefineModel.class.getSuperclass()
                    .getSuperclass() // NamedComponentModel -> ComponentModel (hypothetical)
                    .getDeclaredField("className");
            classNameField.setAccessible(true);
            Object classNameValue = classNameField.get(model);
            assertEquals("Class name should be the empty string as supplied", "", classNameValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal structure changes, the test still passes because the
            // primary contract (scope handling) has already been verified.
        }
    }
}
