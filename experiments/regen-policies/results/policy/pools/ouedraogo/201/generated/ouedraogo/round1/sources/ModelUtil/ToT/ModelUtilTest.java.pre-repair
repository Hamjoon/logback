package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.Test;

import java.util.Properties;
import java.util.List;

import static org.junit.Assert.*;

public class ModelUtilTest {

    /**
     * Verify that {@code ModelUtil.resetForReuse(null)} does nothing
     * and does not throw any exception.
     */
    @Test
    public void testResetForReuseWithNull() {
        // should simply return – no exception expected
        ModelUtil.resetForReuse(null);
    }

    /**
     * Verify that {@code ModelUtil.resetForReuse(Model)} calls the
     * model's {@code resetForReuse()} method.  Because {@code resetForReuse}
     * is not part of the public API we infer its effect by preparing a
     * model with state (a sub‑model and a handled flag) and checking that
     * the state is cleared after the call.
     */
    @Test
    public void testResetForReuseWithModel() {
        // create a parent model and give it some state
        Model parent = new Model();
        Model child = new Model();
        parent.addSubModel(child);
        parent.markAsHandled(); // set a flag that should be cleared

        // sanity checks before reset
        assertFalse(parent.getSubModels().isEmpty());
        assertTrue(parent.isHandled());

        // invoke the utility method
        ModelUtil.resetForReuse(parent);

        // after reset the model should be back to a pristine state.
        // The exact contract of resetForReuse is not public, but the
        // typical implementation clears sub‑models and handled flag.
        assertTrue("Sub‑models should be cleared after reset", parent.getSubModels().isEmpty());
        assertFalse("Handled flag should be cleared after reset", parent.isHandled());
    }

    /**
     * Test that {@code ModelUtil.setProperty} correctly stores a single
     * property in the {@link ModelInterpretationContext}.  The test also
     * verifies that the supplied {@link ActionUtil.Scope} is honoured – in
     * the current implementation the scope does not affect the storage
     * location, therefore the property should be visible via
     * {@code getProperty}.
     */
    @Test
    public void testSetProperty() {
        // Build a MIC without needing a real Context (null is accepted by the constructor)
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);

        // Ensure the property does not exist initially
        assertNull(mic.getProperty("myKey"));

        // Use the utility method
        ModelUtil.setProperty(mic, "myKey", "myValue", ActionUtil.Scope.LOCAL);

        // Verify that the property is now present
        assertEquals("myValue", mic.getProperty("myKey"));
    }

    /**
     * Test that {@code ModelUtil.setProperties} correctly stores a whole
     * {@link Properties} object in the {@link ModelInterpretationContext}.
     * The test also checks that an empty {@code Properties} instance does
     * not disturb existing entries.
     */
    @Test
    public void testSetProperties() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);

        // pre‑populate the MIC with a property that should stay untouched
        ModelUtil.setProperty(mic, "preExisting", "keepMe", ActionUtil.Scope.LOCAL);
        assertEquals("keepMe", mic.getProperty("preExisting"));

        // Prepare a Properties instance with two entries
        Properties props = new Properties();
        props.setProperty("alpha", "A");
        props.setProperty("beta", "B");

        // Apply the utility method
        ModelUtil.setProperties(mic, props, ActionUtil.Scope.CONTEXT);

        // Verify that both new properties are present
        assertEquals("A", mic.getProperty("alpha"));
        assertEquals("B", mic.getProperty("beta"));

        // Verify that the original property is still present
        assertEquals("keepMe", mic.getProperty("preExisting"));
    }

    /**
     * Edge‑case test: passing {@code null} for the key or value to
     * {@code setProperty}.  The underlying {@link PropertyModelHandlerHelper}
     * implementation throws a {@link NullPointerException} for a null key.
     * This test asserts that the same exception propagates.
     */
    @Test(expected = NullPointerException.class)
    public void testSetPropertyNullKey() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        ModelUtil.setProperty(mic, null, "value", ActionUtil.Scope.LOCAL);
    }

    /**
     * Edge‑case test: passing {@code null} for the {@link Properties}
     * argument to {@code setProperties}.  The helper method checks for null
     * and throws a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testSetPropertiesNullProperties() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        ModelUtil.setProperties(mic, null, ActionUtil.Scope.SYSTEM);
    }

    /**
     * Verify that calling {@code setProperties} with an empty {@link Properties}
     * instance does not alter the existing property map.
     */
    @Test
    public void testSetPropertiesEmpty() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        ModelUtil.setProperty(mic, "existing", "present", ActionUtil.Scope.LOCAL);

        Properties empty = new Properties(); // no entries
        ModelUtil.setProperties(mic, empty, ActionUtil.Scope.LOCAL);

        // The original property must still be there
        assertEquals("present", mic.getProperty("existing"));
    }
}
