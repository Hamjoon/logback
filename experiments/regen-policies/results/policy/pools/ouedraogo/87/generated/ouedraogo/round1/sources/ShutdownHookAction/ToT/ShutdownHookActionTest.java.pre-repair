package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ShutdownHookAction}.
 *
 * The tests focus on the two methods that {@code ShutdownHookAction} overrides:
 *
 * <ul>
 *   <li>{@link #validPreconditions(SaxEventInterpretationContext, String, Attributes)}</li>
 *   <li>{@link #buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}</li>
 * </ul>
 *
 * No external mocking frameworks are used; a tiny {@link SimpleAttributes}
 * implementation supplies the required {@link Attributes} contract.
 */
public class ShutdownHookActionTest {

    /**
     * Minimal {@link Attributes} implementation that stores a single
     * (qName, value) pair.  All other methods return default values because
     * {@code ShutdownHookAction} only calls {@code getValue(String)}.
     */
    private static class SimpleAttributes implements Attributes {

        private final String qName;
        private final String value;

        SimpleAttributes(String qName, String value) {
            this.qName = qName;
            this.value = value;
        }

        @Override
        public int getLength() {
            return qName == null ? 0 : 1;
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
            return qName;
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return value;
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            return (qName != null && qName.equals(this.qName)) ? 0 : -1;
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
            return value;
        }

        @Override
        public String getValue(String qName) {
            return (qName != null && qName.equals(this.qName)) ? value : null;
        }
    }

    /**
     * The {@code validPreconditions} implementation in {@code ShutdownHookAction}
     * unconditionally returns {@code true}.  This test verifies that behaviour
     * for a variety of (including {@code null}) inputs.
     */
    @Test
    public void testValidPreconditionsAlwaysTrue() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Normal (non‑null) parameters
        Attributes attrs = new SimpleAttributes(Action.CLASS_ATTRIBUTE, "my.Class");
        assertTrue("validPreconditions should return true for normal arguments",
                action.validPreconditions(null, "shutdownHook", attrs));

        // Null context
        assertTrue("validPreconditions should ignore a null context",
                action.validPreconditions(null, "shutdownHook", attrs));

        // Null name
        assertTrue("validPreconditions should ignore a null element name",
                action.validPreconditions(null, null, attrs));

        // Null attributes
        assertTrue("validPreconditions should ignore null attributes",
                action.validPreconditions(null, "shutdownHook", null));

        // All nulls
        assertTrue("validPreconditions should return true even when everything is null",
                action.validPreconditions(null, null, null));
    }

    /**
     * Verifies that {@code buildCurrentModel} creates a fresh {@link ShutdownHookModel}
     * and correctly stores the {@code class} attribute value.
     *
     * Two scenarios are covered:
     * <ul>
     *   <li>the attribute is present – the model should hold the supplied value</li>
     *   <li>the attribute is absent – the model's class name should be {@code null}</li>
     * </ul>
     */
    @Test
    public void testBuildCurrentModelSetsClassName() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // ---------- Scenario 1: attribute present ----------
        String expectedClassName = "com.example.MyShutdownHook";
        Attributes presentAttrs = new SimpleAttributes(Action.CLASS_ATTRIBUTE, expectedClassName);

        Model model1 = action.buildCurrentModel(null, "shutdownHook", presentAttrs);
        assertNotNull("Model should not be null", model1);
        assertTrue("Model should be an instance of ShutdownHookModel", model1 instanceof ShutdownHookModel);
        // The class name is stored inside ComponentModel (super‑class of ShutdownHookModel).
        // Access it via reflection to keep the test independent from the library's getters.
        Field classNameField = model1.getClass().getSuperclass().getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualClassName = classNameField.get(model1);
        assertEquals("Class name should be set from the attribute", expectedClassName, actualClassName);

        // ---------- Scenario 2: attribute missing ----------
        Attributes missingAttrs = new SimpleAttributes("someOtherAttribute", "value");
        Model model2 = action.buildCurrentModel(null, "shutdownHook", missingAttrs);
        assertNotNull("Model should not be null even when class attribute is missing", model2);
        assertTrue("Model should be an instance of ShutdownHookModel", model2 instanceof ShutdownHookModel);
        Field classNameField2 = model2.getClass().getSuperclass().getDeclaredField("className");
        classNameField2.setAccessible(true);
        Object actualClassName2 = classNameField2.get(model2);
        assertNull("Class name should be null when attribute is absent", actualClassName2);

        // Verify that each call returns a distinct model instance
        assertNotSame("Each invocation must create a new model instance", model1, model2);
    }
}
