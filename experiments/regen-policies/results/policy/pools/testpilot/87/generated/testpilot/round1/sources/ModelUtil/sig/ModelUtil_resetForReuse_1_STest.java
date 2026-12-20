package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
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
        model.setObject(new Object());

        // mark the model as being in error and give it a non‑zero error count
        model.setInError(true);
        model.setInErrorCount(7);

        // give it a parent
        Model parent = new Model();
        model.setParent(parent);

        // add a child
        Model child = new Model();
        model.addChild(child);

        // attach a (mocked) interpretation context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        model.setInterpretationContext(mic);

        // -------------------------------------------------
        // Act – reset the model for reuse
        // -------------------------------------------------
        ModelUtil.resetForReuse(model);

        // -------------------------------------------------
        // Assert – all mutable state must be cleared
        // -------------------------------------------------
        assertNull("object must be cleared", getField(model, "object"));
        assertFalse("inError flag must be cleared", (Boolean) getField(model, "inError"));
        assertEquals("inErrorCount must be reset to 0", 0, ((Integer) getField(model, "inErrorCount")).intValue());
        assertNull("parent must be cleared", getField(model, "parent"));

        @SuppressWarnings("unchecked")
        List<Model> children = (List<Model>) getField(model, "children");
        assertTrue("children list must be empty", children.isEmpty());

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
}
