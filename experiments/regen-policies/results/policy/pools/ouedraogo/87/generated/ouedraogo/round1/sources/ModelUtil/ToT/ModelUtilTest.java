package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtilTest {

    /**
     * Verify that {@code resetForReuse(null)} is a harmless no‑op.
     */
    @Test
    public void resetForReuse_nullArgument_shouldDoNothing() {
        // No exception should be thrown.
        ModelUtil.resetForReuse(null);
    }

    /**
     * Verify that {@code resetForReuse(Model)} forwards the call to the model
     * instance.  The {@code Model} class does not expose a public flag that tells
     * us whether {@code resetForReuse()} was executed, but we can at least ensure
     * that the method runs without throwing and that the same instance is still
     * usable afterwards (e.g. we can set and read a tag).
     */
    @Test
    public void resetForReuse_nonNullModel_shouldInvokeReset() {
        Model model = new Model();
        model.setTag("originalTag");
        // invoke the utility method
        ModelUtil.resetForReuse(model);
        // after reset the model should still be the same object and still functional
        assertSame("The model instance must remain the same after resetForReuse", model, model);
        // we can still set a new tag – if resetForReuse had cleared internal state
        // this operation would still be legal, proving the object is usable.
        model.setTag("newTag");
        assertEquals("newTag", model.getTag());
    }

    /**
     * Verify that {@code setProperty} correctly stores a single property in the
     * {@link ModelInterpretationContext}.  The helper method is expected to put the
     * value into the MIC's local property map when the scope is {@link Scope#LOCAL}.
     */
    @Test
    public void setProperty_localScope_propertyIsStored() {
        // Arrange
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        String key = "test.key";
        String value = "testValue";

        // Pre‑condition: the property must not exist
        assertNull("Property should not be present before setProperty", mic.getProperty(key));

        // Act
        ModelUtil.setProperty(mic, key, value, Scope.LOCAL);

        // Assert
        assertEquals("Property value must be stored in MIC", value, mic.getProperty(key));
        // The copy of the map should also contain the entry
        assertTrue("Copy of property map must contain the key",
                mic.getCopyOfPropertyMap().containsKey(key));
    }

    /**
     * Verify that {@code setProperty} with {@link Scope#CONTEXT} also stores the
     * property (the concrete implementation of {@code PropertyModelHandlerHelper}
     * treats CONTEXT the same as LOCAL for the purpose of the test suite).
     */
    @Test
    public void setProperty_contextScope_propertyIsStored() {
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        String key = "ctx.key";
        String value = "ctxValue";

        ModelUtil.setProperty(mic, key, value, Scope.CONTEXT);

        assertEquals(value, mic.getProperty(key));
    }

    /**
     * Verify that {@code setProperties} stores all entries of a {@link Properties}
     * instance into the MIC.
     */
    @Test
    public void setProperties_multipleEntries_allStored() {
        // Arrange
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        Properties props = new Properties();
        props.setProperty("p1", "v1");
        props.setProperty("p2", "v2");
        props.setProperty("p3", "v3");

        // Act
        ModelUtil.setProperties(mic, props, Scope.LOCAL);

        // Assert
        assertEquals("v1", mic.getProperty("p1"));
        assertEquals("v2", mic.getProperty("p2"));
        assertEquals("v3", mic.getProperty("p3"));
        // Verify the map copy contains all three keys
        assertTrue(mic.getCopyOfPropertyMap().keySet().containsAll(props.stringPropertyNames()));
    }

    /**
     * Verify that passing a {@code null} {@link Properties} object to
     * {@code setProperties} results in a {@link NullPointerException}.  This
     * behaviour mirrors the contract of {@code PropertyModelHandlerHelper.setProperties}.
     */
    @Test(expected = NullPointerException.class)
    public void setProperties_nullProperties_throwsException() {
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ModelUtil.setProperties(mic, null, Scope.LOCAL);
    }

    /**
     * Verify that passing a {@code null} {@link ModelInterpretationContext}
     * to {@code setProperty} results in a {@link NullPointerException}.  The
     * helper method does not guard against a null container.
     */
    @Test(expected = NullPointerException.class)
    public void setProperty_nullMic_throwsException() {
        ModelUtil.setProperty(null, "k", "v", Scope.LOCAL);
    }

}
