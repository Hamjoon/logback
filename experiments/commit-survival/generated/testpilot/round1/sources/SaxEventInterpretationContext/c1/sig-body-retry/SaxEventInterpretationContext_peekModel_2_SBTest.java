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
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // 1. When the model stack is empty, peekModel() must return null
        assertNull("peekModel() should return null on an empty stack", ic.peekModel());

        // 2. Push a first model and verify that peekModel() returns it
        Model model1 = Mockito.mock(Model.class);
        ic.pushModel(model1);
        assertSame("peekModel() should return the only model on the stack", model1, ic.peekModel());

        // 3. Push a second model and verify that peekModel() returns the topmost one
        Model model2 = Mockito.mock(Model.class);
        ic.pushModel(model2);
        assertSame("peekModel() should return the most recently pushed model", model2, ic.peekModel());

        // 4. Pop the top model and verify that peekModel() now returns the previous one
        ic.popModel();
        assertSame("After popping, peekModel() should return the previous model", model1, ic.peekModel());

        // 5. Pop the last model and verify that the stack is empty again
        ic.popModel();
        assertNull("peekModel() should return null after all models are popped", ic.peekModel());
    }
}
