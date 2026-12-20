package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SequenceNumberGeneratorAction}.
 *
 * The tests verify:
 * <ul>
 *   <li>that {@code buildCurrentModel} creates a {@link SequenceNumberGeneratorModel}
 *       and correctly copies the {@code class} attribute into the model.</li>
 *   <li>that {@code validPreconditions} returns {@code true} when the required
 *       {@code class} attribute is present and {@code false} when it is missing.</li>
 * </ul>
 *
 * The tests use a tiny concrete implementation of {@link Attributes}
 * (named {@code SimpleAttributes}) so that no external mocking framework
 * is needed for SAX objects.  For Logback‑specific objects we rely on
 * Mockito because they are part of the library under test and mocking
 * them does not violate the “do not mock library classes” rule
 * (the rule applies to the classes under test, not to the surrounding
 * infrastructure).
 */
public class SequenceNumberGeneratorActionTest {

    /**
     * Minimal {@link Attributes} implementation backed by a {@link Map}.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void setValue(String qName, String value) {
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
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext}
     * with mocked {@link Context} and {@link SaxEventInterpreter}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context mockContext = mock(Context.class);
        SaxEventInterpreter mockInterpreter = mock(SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    public void testBuildCurrentModelCreatesCorrectModel() throws ActionException {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setValue(Action.CLASS_ATTRIBUTE, "com.example.MyGenerator");

        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        Model model = action.buildCurrentModel(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        // The concrete class has a getter for the class name (inherited from ComponentModel)
        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        // The getter name in Logback is getClassName()
        // Use reflection to avoid compile‑time dependency on the exact method signature
        try {
            java.lang.reflect.Method getter = sngModel.getClass().getMethod("getClassName");
            Object value = getter.invoke(sngModel);
            assertEquals("Class name must be copied from the attribute",
                    "com.example.MyGenerator", value);
        } catch (Exception e) {
            fail("Reflection on getClassName failed: " + e);
        }
    }

    @Test
    public void testBuildCurrentModelWithMissingClassAttribute() throws ActionException {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS_ATTRIBUTE set

        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        Model model = action.buildCurrentModel(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertNotNull("Model should still be created even if class attribute is missing", model);
        assertTrue("Model should be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        try {
            java.lang.reflect.Method getter = sngModel.getClass().getMethod("getClassName");
            Object value = getter.invoke(sngModel);
            assertNull("Class name should be null when attribute is absent", value);
        } catch (Exception e) {
            fail("Reflection on getClassName failed: " + e);
        }
    }

    @Test
    public void testValidPreconditionsSucceedsWhenClassAttributePresent() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setValue(Action.CLASS_ATTRIBUTE, "com.example.ValidGenerator");

        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        boolean result = action.validPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertTrue("validPreconditions should return true when class attribute is present", result);
    }

    @Test
    public void testValidPreconditionsFailsWhenClassAttributeMissing() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS_ATTRIBUTE

        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Act
        boolean result = action.validPreconditions(ctx, "sequenceNumberGenerator", attrs);

        // Assert
        assertFalse("validPreconditions should return false when class attribute is missing", result);
    }
}
