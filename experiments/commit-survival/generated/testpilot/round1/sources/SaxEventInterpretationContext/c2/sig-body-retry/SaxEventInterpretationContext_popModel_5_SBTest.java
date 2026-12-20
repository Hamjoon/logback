package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_popModel_5_SBTest {

    @Test
    public void testPopModel() {
        // Arrange: create a fresh interpretation context with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);

        // Act: push the models onto the context's internal stack
        ctx.pushModel(model1);
        ctx.pushModel(model2);

        // Assert: pop should return the models in LIFO order
        Model poppedSecond = ctx.popModel();
        assertSame("The most recently pushed model should be popped first", model2, poppedSecond);

        Model poppedFirst = ctx.popModel();
        assertSame("The first pushed model should be popped second", model1, poppedFirst);

        // Assert: popping from an empty stack should throw EmptyStackException
        try {
            ctx.popModel();
            fail("Expected java.util.EmptyStackException when popping from an empty model stack");
        } catch (java.util.EmptyStackException expected) {
            // Expected exception – test passes
        }
    }
}
