package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_popModel_5_STest {

    @Test
    public void testPopModel() {
        // Create a context – SaxEventInterpretationContext needs a Context instance.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new ContextBase());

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
        List<Model> stackAfterFirstPop = ctx.getModelStack();
        assertEquals("Stack size should be 1 after one pop", 1, stackAfterFirstPop.size());

        // Pop again – should return the first model.
        Model poppedSecond = ctx.popModel();
        assertSame("popModel should now return the remaining model", firstModel, poppedSecond);

        // Stack should now be empty.
        List<Model> stackAfterSecondPop = ctx.getModelStack();
        assertTrue("Stack should be empty after popping all models", stackAfterSecondPop.isEmpty());

        // Popping from an empty stack should return null.
        Model poppedThird = ctx.popModel();
        assertNull("popModel on an empty stack should return null", poppedThird);
    }
}
