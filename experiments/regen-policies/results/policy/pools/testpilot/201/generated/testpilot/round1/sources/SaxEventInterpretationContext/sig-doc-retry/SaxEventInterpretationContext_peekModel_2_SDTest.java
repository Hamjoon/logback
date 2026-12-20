package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_SDTest {

    @Test
    public void testPeekModel() {
        // -----------------------------------------------------------------
        // 1. Create a fresh interpretation context with a simple ContextBase.
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new ContextBase(), interpreter);

        // -----------------------------------------------------------------
        // 2. When the model stack is empty, peekModel() must return null.
        // -----------------------------------------------------------------
        assertNull("peekModel() should return null on an empty stack", ctx.peekModel());

        // -----------------------------------------------------------------
        // 3. Push a first mock Model and verify that peekModel() returns it.
        // -----------------------------------------------------------------
        Model firstModel = Mockito.mock(Model.class);
        ctx.pushModel(firstModel);
        assertSame("peekModel() should return the model that was just pushed",
                firstModel, ctx.peekModel());

        // -----------------------------------------------------------------
        // 4. Push a second mock Model; peekModel() must now return the new top.
        // -----------------------------------------------------------------
        Model secondModel = Mockito.mock(Model.class);
        ctx.pushModel(secondModel);
        assertSame("peekModel() should return the most‑recently pushed model",
                secondModel, ctx.peekModel());

        // -----------------------------------------------------------------
        // 5. Pop the top model and ensure peekModel() falls back to the previous one.
        // -----------------------------------------------------------------
        ctx.popModel(); // removes secondModel
        assertSame("After popping, peekModel() should return the previous model",
                firstModel, ctx.peekModel());

        // -----------------------------------------------------------------
        // 6. Pop the last model; the stack becomes empty again, so peekModel() is null.
        // -----------------------------------------------------------------
        ctx.popModel(); // removes firstModel
        assertNull("peekModel() should be null after all models have been popped",
                ctx.peekModel());
    }
}
