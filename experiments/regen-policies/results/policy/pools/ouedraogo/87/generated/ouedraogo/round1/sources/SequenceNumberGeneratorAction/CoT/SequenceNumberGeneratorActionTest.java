package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SequenceNumberGeneratorAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of the public (inherited) API – the two protected methods that are
 *       exercised via a concrete test subclass.</li>
 *   <li>Normal behaviour of {@code buildCurrentModel} – a {@link SequenceNumberGeneratorModel}
 *       is created and the {@code class} attribute is stored.</li>
 *   <li>Edge‑case handling when the {@code class} attribute is missing or empty.</li>
 *   <li>Behaviour of {@code validPreconditions} for both valid and invalid attribute
 *       configurations.</li>
 * </ul>
 *
 * No mocking frameworks are used; real objects from the public API are instantiated.
 * When a concrete implementation of an interface is required (e.g. {@link Attributes}),
 * a tiny test‑only implementation is provided.
 */
public class SequenceNumberGeneratorActionTest {

    /**
     * Simple {@link Attributes} implementation that stores a map of
     * qualified‑name → value.  Only the {@code getValue(String)} method is
     * required for the code under test; the remaining methods return
     * default values.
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
     * Concrete subclass that makes the protected methods of
     * {@link SequenceNumberGeneratorAction} public so that they can be
     * exercised directly from the test code.
     */
    private static class TestableAction extends SequenceNumberGeneratorAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                         String name,
                                         Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Helper to create a minimal {@link SaxEventInterpretationContext}.
     * The constructor requires a {@link Context} and a {@link SaxEventInterpreter};
     * for the purpose of these tests neither is consulted, therefore {@code null}
     * is acceptable.
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Uses reflection to read the private {@code className} field that
     * {@code SequenceNumberGeneratorModel} inherits from its superclass.
     */
    private String getClassNameViaReflection(SequenceNumberGeneratorModel model) throws Exception {
        // The field is declared in ComponentModel → ComponentModelBase → ModelBase …
        // We walk up the hierarchy until we find a field named "className".
        Class<?> clazz = model.getClass();
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField("className");
                f.setAccessible(true);
                Object value = f.get(model);
                return (String) value;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        fail("Unable to locate field 'className' via reflection");
        return null; // unreachable
    }

    /* -------------------------------------------------------------
     *  Tests for buildCurrentModel
     * ------------------------------------------------------------- */

    @Test
    public void buildCurrentModelCreatesCorrectModel() throws Exception {
        TestableAction action = new TestableAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.MyGenerator");

        Model model = action.exposeBuildCurrentModel(createContext(), "sequenceNumberGenerator", attrs);

        assertTrue("Model should be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        // Verify that the class name attribute was stored correctly
        String className = getClassNameViaReflection((SequenceNumberGeneratorModel) model);
        assertEquals("com.example.MyGenerator", className);
    }

    @Test
    public void buildCurrentModelHandlesMissingClassAttribute() throws Exception {
        TestableAction action = new TestableAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS_ATTRIBUTE set

        Model model = action.exposeBuildCurrentModel(createContext(), "sequenceNumberGenerator", attrs);

        assertTrue(model instanceof SequenceNumberGeneratorModel);
        String className = getClassNameViaReflection((SequenceNumberGeneratorModel) model);
        assertNull("Class name should be null when attribute is missing", className);
    }

    @Test
    public void buildCurrentModelHandlesEmptyClassAttribute() throws Exception {
        TestableAction action = new TestableAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, ""); // empty value

        Model model = action.exposeBuildCurrentModel(createContext(), "sequenceNumberGenerator", attrs);

        assertTrue(model instanceof SequenceNumberGeneratorModel);
        String className = getClassNameViaReflection((SequenceNumberGeneratorModel) model);
        assertEquals("Empty class attribute should be stored as empty string", "", className);
    }

    /* -------------------------------------------------------------
     *  Tests for validPreconditions
     * ------------------------------------------------------------- */

    @Test
    public void validPreconditionsReturnsTrueWhenClassAttributePresent() {
        TestableAction action = new TestableAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.ValidGenerator");

        boolean result = action.exposeValidPreconditions(createContext(),
                "sequenceNumberGenerator",
                attrs);

        assertTrue("Preconditions should be valid when class attribute is present", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenClassAttributeMissing() {
        TestableAction action = new TestableAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS_ATTRIBUTE

        boolean result = action.exposeValidPreconditions(createContext(),
                "sequenceNumberGenerator",
                attrs);

        assertFalse("Preconditions should be invalid when class attribute is missing", result);
    }

    @Test
    public void validPreconditionsReturnsFalseWhenClassAttributeEmpty() {
        TestableAction action = new TestableAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, ""); // empty string

        boolean result = action.exposeValidPreconditions(createContext(),
                "sequenceNumberGenerator",
                attrs);

        // The validator treats an empty value as invalid (same as missing)
        assertFalse("Preconditions should be invalid when class attribute is empty", result);
    }
}
