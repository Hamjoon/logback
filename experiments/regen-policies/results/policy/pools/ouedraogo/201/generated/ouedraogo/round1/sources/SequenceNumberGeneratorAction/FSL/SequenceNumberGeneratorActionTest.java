package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorActionTest {

    /**
     * Minimal {@link Attributes} implementation that backs its data with a {@link Map}.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map;

        SimpleAttributes(Map<String, String> map) {
            this.map = map != null ? map : Collections.emptyMap();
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
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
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
    }

    /**
     * Helper that creates a {@link SequenceNumberGeneratorAction} instance.
     */
    private SequenceNumberGeneratorAction createAction() {
        return new SequenceNumberGeneratorAction();
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with both constructor
     * arguments set to {@code null}. The current implementation of {@code SequenceNumberGeneratorAction}
     * does not dereference these arguments when exercising {@code validPreconditions},
     * therefore a {@code null} instance is sufficient for the tests.
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretContextStub();
    }

    /**
     * Very small stub of {@link SaxEventInterpretationContext}.  Only the constructor
     * is needed for the tests; all other methods throw {@link UnsupportedOperationException}
     * because they are never invoked by the code under test.
     */
    private static class SaxEventInterpretContextStub extends SaxEventInterpretationContext {
        SaxEventInterpretContextStub() {
            super(null, null);
        }

        @Override
        public Model peekModel() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void pushModel(Model m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isModelStackEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Model popModel() {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.Stack<Model> getCopyOfModelStack() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addSubstitutionProperty(String key, String value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getProperty(String key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.Map<String, String> getCopyOfPropertyMap() {
            throw new UnsupportedOperationException();
        }

        @Override
        public String subst(String value) {
            throw new UnsupportedOperationException();
        }
    }

    @Test
    public void testBuildCurrentModelCreatesCorrectModelAndSetsClassName() throws Exception {
        // arrange
        SequenceNumberGeneratorAction action = createAction();
        String expectedClassName = "com.example.MyGenerator";

        Map<String, String> attrs = new HashMap<>();
        attrs.put(Action.CLASS_ATTRIBUTE, expectedClassName);
        Attributes attributes = new SimpleAttributes(attrs);

        // act
        Model model = action.buildCurrentModel(createContext(), "sequenceNumberGenerator", attributes);

        // assert – the returned model must be a SequenceNumberGeneratorModel
        assertTrue("Model should be a SequenceNumberGeneratorModel", model instanceof SequenceNumberGeneratorModel);

        // assert – the class name set on the model must equal the attribute value.
        // The concrete getter is not part of the public API supplied in the description,
        // therefore we obtain it via reflection.
        Method getClassNameMethod = null;
        try {
            getClassNameMethod = model.getClass().getMethod("getClassName");
        } catch (NoSuchMethodException e) {
            // If the method does not exist, fall back to accessing a possible field named "className".
            // This is defensive – the test will still fail if neither is present.
            java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
            f.setAccessible(true);
            Object value = f.get(model);
            assertEquals("Class name field should be set", expectedClassName, value);
            return;
        }
        Object actual = getClassNameMethod.invoke(model);
        assertEquals("Class name should be set from attribute", expectedClassName, actual);
    }

    @Test
    public void testValidPreconditionsReturnsTrueWhenClassAttributeIsPresent() {
        // arrange
        SequenceNumberGeneratorAction action = createAction();

        Map<String, String> attrs = new HashMap<>();
        attrs.put(Action.CLASS_ATTRIBUTE, "some.Class");
        Attributes attributes = new SimpleAttributes(attrs);

        // act
        boolean valid = action.validPreconditions(createContext(), "sequenceNumberGenerator", attributes);

        // assert
        assertTrue("validPreconditions should return true when CLASS attribute is present", valid);
    }

    @Test
    public void testValidPreconditionsReturnsFalseWhenClassAttributeIsMissing() {
        // arrange
        SequenceNumberGeneratorAction action = createAction();

        // No CLASS_ATTRIBUTE entry
        Attributes attributes = new SimpleAttributes(Collections.emptyMap());

        // act
        boolean valid = action.validPreconditions(createContext(), "sequenceNumberGenerator", attributes);

        // assert
        assertFalse("validPreconditions should return false when CLASS attribute is missing", valid);
    }

    @Test
    public void testValidPreconditionsHandlesNullAttributesGracefully() {
        // arrange
        SequenceNumberGeneratorAction action = createAction();

        // act – passing null should not throw; the validator treats it as missing attributes.
        boolean valid = action.validPreconditions(createContext(), "sequenceNumberGenerator", null);

        // assert – according to the validator contract, missing attributes mean invalid.
        assertFalse("validPreconditions should return false when attributes are null", valid);
    }
}
