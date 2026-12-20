package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtilTest {

    /**
     * Helper subclass that records whether {@code resetForReuse()} has been invoked.
     */
    private static class TestModel extends Model {
        private boolean resetCalled = false;

        @Override
        public void resetForReuse() {
            resetCalled = true;
            // call super to keep any internal reset logic (if any)
            super.resetForReuse();
        }

        public boolean isResetCalled() {
            return resetCalled;
        }
    }

    @Test
    public void testResetForReuse_NullModelDoesNothing() {
        // Should not throw any exception
        ModelUtil.resetForReuse(null);
    }

    @Test
    public void testResetForReuse_DelegatesToModel() {
        TestModel model = new TestModel();
        assertFalse("reset should not have been called yet", model.isResetCalled());

        ModelUtil.resetForReuse(model);

        assertTrue("resetForReuse should have been delegated to the model", model.isResetCalled());
    }

    @Test
    public void testSetProperty_ValidArgumentsAddsProperty() {
        // Create a ModelInterpretationContext with a null Context (allowed for the purpose of this test)
        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        // Ensure the property does not exist initially
        assertNull("Property should not exist before setProperty", mic.getProperty("myKey"));

        // Use the deprecated helper
        ModelUtil.setProperty(mic, "myKey", "myValue", Scope.LOCAL);

        // Verify that the property is now available via the MIC
        assertEquals("Property value should be stored after setProperty",
                "myValue", mic.getProperty("myKey"));
    }

    @Test
    public void testSetProperty_NullMicThrowsNPE() {
        // The helper ultimately forwards to PropertyModelHandlerHelper.setProperty,
        // which expects a non‑null ContextAwarePropertyContainer.
        // Passing null should therefore result in a NullPointerException.
        try {
            ModelUtil.setProperty(null, "k", "v", Scope.LOCAL);
            fail("Expected NullPointerException when mic is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSetProperties_ValidArgumentsAddsAllProperties() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");

        // Verify map is empty before
        assertNull(mic.getProperty("p1"));
        assertNull(mic.getProperty("p2"));

        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        // After invocation both properties should be present
        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
    }

    @Test
    public void testSetProperties_NullPropertiesHandledGracefully() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        // Passing a null Properties reference should not cause the method to throw
        // (the underlying helper treats a null as an empty set of properties).
        ModelUtil.setProperties(mic, null, Scope.LOCAL);

        // No exception means the test passes – we also assert that the property map is still empty.
        assertTrue("Property map should be empty after passing null properties",
                mic.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testSetProperties_NullMicThrowsNPE() {
        Properties props = new Properties();
        props.setProperty("a", "b");
        try {
            ModelUtil.setProperties(null, props, Scope.LOCAL);
            fail("Expected NullPointerException when mic is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    @Test
    public void testSetProperty_WithDifferentScopes() {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        // LOCAL scope
        ModelUtil.setProperty(mic, "localKey", "localValue", Scope.LOCAL);
        assertEquals("localValue", mic.getProperty("localKey"));

        // CONTEXT scope – for the purpose of this test the behavior is the same
        ModelUtil.setProperty(mic, "contextKey", "contextValue", Scope.CONTEXT);
        assertEquals("contextValue", mic.getProperty("contextKey"));

        // SYSTEM scope – also should be stored
        ModelUtil.setProperty(mic, "systemKey", "systemValue", Scope.SYSTEM);
        assertEquals("systemValue", mic.getProperty("systemKey"));
    }
}
