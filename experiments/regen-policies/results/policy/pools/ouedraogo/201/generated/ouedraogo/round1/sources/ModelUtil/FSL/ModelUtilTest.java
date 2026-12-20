package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtilTest {

    /**
     * Verify that {@code ModelUtil.resetForReuse(null)} does nothing
     * (i.e. does not throw an exception).
     */
    @Test
    public void testResetForReuseWithNull() {
        // should simply return without any NPE
        ModelUtil.resetForReuse(null);
    }

    /**
     * Verify that {@code ModelUtil.resetForReuse(Model)} actually resets the
     * mutable state of a {@link Model}. The test manipulates a model, calls the
     * method and then checks that the state has been cleared.
     */
    @Test
    public void testResetForReuseResetsState() {
        // create a fresh model instance
        Model model = new Model();

        // mutate the model
        model.setTag("myTag");
        model.setLineNumber(42);
        model.addText("some body text");

        Model sub = new Model();
        sub.setTag("subTag");
        model.addSubModel(sub);

        // mark the model as handled and skipped – these flags are part of the API
        model.markAsHandled();
        model.markAsSkipped();

        // sanity checks before reset
        assertEquals("myTag", model.getTag());
        assertEquals(42, model.getLineNumber());
        assertEquals("some body text", model.getBodyText());
        assertFalse(model.getSubModels().isEmpty());
        assertTrue(model.isHandled());
        assertTrue(model.isSkipped());

        // invoke the method under test
        ModelUtil.resetForReuse(model);

        // after reset the model should be back to its default state
        assertNull("Tag should be cleared after reset", model.getTag());
        assertEquals("Line number should be reset to 0", 0, model.getLineNumber());
        assertNull("Body text should be cleared after reset", model.getBodyText());
        assertTrue("Sub‑model list should be empty after reset", model.getSubModels().isEmpty());
        assertFalse("Handled flag should be cleared after reset", model.isHandled());
        assertFalse("Skipped flag should be cleared after reset", model.isSkipped());
    }

    /**
     * Verify that {@code ModelUtil.setProperty} correctly delegates to
     * {@link PropertyModelHandlerHelper#setProperty}. The test checks that the
     * property is stored in the {@link ModelInterpretationContext} when the
     * scope is {@link Scope#LOCAL}.
     */
    @Test
    public void testSetPropertyDelegatesCorrectly() {
        // A ModelInterpretationContext can be constructed with a null Context – the
        // property handling does not depend on the Context instance.
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);

        // ensure the property map is initially empty
        assertTrue(mic.getCopyOfPropertyMap().isEmpty());

        // set a property via the utility class
        ModelUtil.setProperty(mic, "myKey", "myValue", ActionUtil.Scope.LOCAL);

        // the property should now be present in the MIC
        assertEquals("myValue", mic.getProperty("myKey"));
        assertEquals("myValue", mic.getCopyOfPropertyMap().get("myKey"));
    }

    /**
     * Verify that {@code ModelUtil.setProperties} correctly delegates to
     * {@link PropertyModelHandlerHelper#setProperties}. All entries of the
     * supplied {@link Properties} object must appear in the MIC after the call.
     */
    @Test
    public void testSetPropertiesDelegatesCorrectly() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);

        Properties props = new Properties();
        props.setProperty("first", "1");
        props.setProperty("second", "2");
        props.setProperty("third", "3");

        // call the utility method
        ModelUtil.setProperties(mic, props, ActionUtil.Scope.LOCAL);

        // verify that each property is present
        assertEquals("1", mic.getProperty("first"));
        assertEquals("2", mic.getProperty("second"));
        assertEquals("3", mic.getProperty("third"));

        // also verify the underlying map contains the same entries
        assertEquals("1", mic.getCopyOfPropertyMap().get("first"));
        assertEquals("2", mic.getCopyOfPropertyMap().get("second"));
        assertEquals("3", mic.getCopyOfPropertyMap().get("third"));
    }

    /**
     * Edge‑case: calling {@code setProperty} with a {@code null} scope should
     * still store the property (the helper treats {@code null} as {@code LOCAL}).
     * This behaviour is defined by {@link PropertyModelHandlerHelper#setProperty},
     * but we assert it here to guarantee the delegation path works.
     */
    @Test
    public void testSetPropertyWithNullScope() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        ModelUtil.setProperty(mic, "nullScopeKey", "nullScopeValue", null);
        assertEquals("nullScopeValue", mic.getProperty("nullScopeKey"));
    }

    /**
     * Edge‑case: passing an empty {@link Properties} instance to
     * {@code setProperties} must not alter the MIC's property map.
     */
    @Test
    public void testSetPropertiesWithEmptyProperties() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        // pre‑populate the MIC with a known property
        ModelUtil.setProperty(mic, "existing", "yes", ActionUtil.Scope.LOCAL);
        assertEquals("yes", mic.getProperty("existing"));

        // now call setProperties with an empty Properties object
        Properties empty = new Properties();
        ModelUtil.setProperties(mic, empty, ActionUtil.Scope.LOCAL);

        // the original property must still be present and no new entries added
        assertEquals(1, mic.getCopyOfPropertyMap().size());
        assertEquals("yes", mic.getProperty("existing"));
    }
}
