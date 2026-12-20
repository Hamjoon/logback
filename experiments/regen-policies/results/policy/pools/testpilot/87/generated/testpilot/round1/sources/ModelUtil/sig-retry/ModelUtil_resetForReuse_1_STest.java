package ch.qos.logback.core.model;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ModelUtil_resetForReuse_1_STest {

    @Test
    public void testResetForReuse() throws Exception {
        // -------------------------------------------------
        // Arrange – create a populated Model instance
        // -------------------------------------------------
        Model model = new Model();

        // set a non‑null object
        setField(model, "object", new Object());

        // mark the model as being in error and give it a non‑zero error count
        setField(model, "inError", true);
        setField(model, "inErrorCount", 7);

        // give it a parent
        Model parent = new Model();
        setField(model, "parent", parent);

        // add a child
        Model child = new Model();
        @SuppressWarnings("unchecked")
        List<Model> children = (List<Model>) getField(model, "children");
        if (children == null) {
            children = new ArrayList<>();
            setField(model, "children", children);
        }
        children.add(child);

        // attach a (mocked) interpretation context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        setField(model, "interpretationContext", mic);

        // -------------------------------------------------
        // Act – reset the model for reuse
        // -------------------------------------------------
        ModelUtil.resetForReuse(model);

        // -------------------------------------------------
        // Assert – all mutable state must be cleared
        // -------------------------------------------------
        assertNull("object must be cleared", getField(model, "object"));
        assertFalse("inError flag must be cleared", (Boolean) getField(model, "inError"));
        assertEquals("inErrorCount must be reset to 0", 0,
                ((Integer) getField(model, "inErrorCount")).intValue());
        assertNull("parent must be cleared", getField(model, "parent"));

        @SuppressWarnings("unchecked")
        List<Model> clearedChildren = (List<Model>) getField(model, "children");
        assertTrue("children list must be empty", clearedChildren.isEmpty());

        assertNull("interpretationContext must be cleared", getField(model, "interpretationContext"));
    }

    /**
     * Helper that uses reflection to read a (possibly private) field.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Helper that uses reflection to write a (possibly private) field.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
