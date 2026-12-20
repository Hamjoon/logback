package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_SBTest {

    @Test
    public void testPeekModel() {
        // Arrange: create a context with mocked Core Context and mocked SaxEventInterpreter
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // 1. When the model stack is empty, peekModel should return null
        assertNull("peekModel should return null when the stack is empty", ic.peekModel());

        // 2. Push a first model and verify peekModel returns it
        Model firstModel = Mockito.mock(Model.class);
        ic.pushModel(firstModel);
        assertSame("peekModel should return the model that was just pushed",
                firstModel, ic.peekModel());

        // 3. Push a second model and verify peekModel now returns the new top
        Model secondModel = Mockito.mock(Model.class);
        ic.pushModel(secondModel);
        assertSame("peekModel should return the most recently pushed model",
                secondModel, ic.peekModel());

        // 4. Ensure the stack was not altered by peekModel (pop should return secondModel)
        Model popped = ic.popModel();
        assertSame("popModel should return the model that peekModel reported as top", secondModel, popped);
        // After popping the second, peekModel should now return the first
        assertSame("After popping, peekModel should return the previous model", firstModel, ic.peekModel());
    }
}
