package ch.qos.logback.core.model;

// ch.qos.logback.core.model.ModelUtil
// static public void resetForReuse(Model model)
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * This test verifies that {@link ModelUtil#resetForReuse(Model)} clears all mutable
 * state of a {@link Model}. The original test used non‑existent setters/getters.
 * The {@code Model} class only exposes its fields directly, so we use reflection
 * to manipulate and inspect them.
 */
public class ModelUtil_resetForReuse_1_STest {

    @Test
    public void testResetForReuse() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a model and populate it with non‑null state
        // ------------------------------------------------------------
        Model model = new Model();
        Model parent = new Model();

        // use reflection to set the private fields
        setField(model, "name", "testModel");
        setField(parent, "name", "parentModel");
        setField(model, "parent", parent);

        ContextBase context = new ContextBase();
        setField(model, "context", context);

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        setField(model, "interpretationContext", mic);

        Object payload = new Object();
        setField(model, "object", payload);

        // sanity checks – ensure the model really holds the values we set
        assertEquals("testModel", getField(model, "name"));
        assertSame(parent, getField(model, "parent"));
        assertSame(context, getField(model, "context"));
        assertSame(mic, getField(model, "interpretationContext"));
        assertSame(payload, getField(model, "object"));

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        ModelUtil.resetForReuse(model);

        // ------------------------------------------------------------
        // Assert – all mutable state should have been cleared
        // ------------------------------------------------------------
        assertNull("Name should be cleared", getField(model, "name"));
        assertNull("Parent should be cleared", getField(model, "parent"));
        assertNull("Context should be cleared", getField(model, "context"));
        assertNull("InterpretationContext should be cleared", getField(model, "interpretationContext"));
        assertNull("Object payload should be cleared", getField(model, "object"));
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to get a private field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }
}
