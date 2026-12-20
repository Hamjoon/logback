package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_popModel_5_STest {

    /**
     * Utility method that uses reflection to obtain the internal {@code modelStack}
     * from a {@link SaxEventInterpretationContext} instance. The field is package‑private
     * in the original Logback source, so we need reflection to access it in the test.
     */
    @SuppressWarnings("unchecked")
    private static List<Model> getModelStack(SaxEventInterpretationContext ctx) {
        try {
            Field f = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            return (List<Model>) f.get(ctx);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access modelStack field", e);
        }
    }

    @Test
    public void testPopModel() {
        // SaxEventInterpretationContext requires both a Context and a SaxEventInterpreter.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new ContextBase(), interpreter);

        // Prepare two mock Model objects.
        Model firstModel = Mockito.mock(Model.class);
        Model secondModel = Mockito.mock(Model.class);

        // Push the models onto the internal stack.
        ctx.pushModel(firstModel);
        ctx.pushModel(secondModel);

        // Pop the top model – should be the second one we pushed.
        Model poppedFirst = ctx.popModel();
        assertSame("popModel should return the most recently pushed model", secondModel, poppedFirst);

        // Verify the stack size decreased to 1.
        List<Model> stackAfterFirstPop = getModelStack(ctx);
        assertEquals("Stack size should be 1 after one pop", 1, stackAfterFirstPop.size());

        // Pop again – should return the first model.
        Model poppedSecond = ctx.popModel();
        assertSame("popModel should now return the remaining model", firstModel, poppedSecond);

        // Stack should now be empty.
        List<Model> stackAfterSecondPop = getModelStack(ctx);
        assertTrue("Stack should be empty after popping all models", stackAfterSecondPop.isEmpty());

        // Popping from an empty stack should return null.
        Model poppedThird = ctx.popModel();
        assertNull("popModel on an empty stack should return null", poppedThird);
    }
}
