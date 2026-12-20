package ch.qos.logback.core.model;

// ch.qos.logback.core.model.ModelUtil
// static public void resetForReuse(Model model)
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelUtil_resetForReuse_1_STest {

    @Test
    public void testResetForReuse() {
        // ------------------------------------------------------------
        // Arrange – create a model and populate it with non‑null state
        // ------------------------------------------------------------
        Model model = new Model();
        model.setName("testModel");

        Model parent = new Model();
        parent.setName("parentModel");
        model.setParent(parent);

        ContextBase context = new ContextBase();
        model.setContext(context);

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        model.setInterpretationContext(mic);

        Object payload = new Object();
        model.setObject(payload);

        // sanity checks – ensure the model really holds the values we set
        assertEquals("testModel", model.getName());
        assertSame(parent, model.getParent());
        assertSame(context, model.getContext());
        assertSame(mic, model.getInterpretationContext());
        assertSame(payload, model.getObject());

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        ModelUtil.resetForReuse(model);

        // ------------------------------------------------------------
        // Assert – all mutable state should have been cleared
        // ------------------------------------------------------------
        assertNull("Name should be cleared", model.getName());
        assertNull("Parent should be cleared", model.getParent());
        assertNull("Context should be cleared", model.getContext());
        assertNull("InterpretationContext should be cleared", model.getInterpretationContext());
        assertNull("Object payload should be cleared", model.getObject());
    }
}
