package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_peekModel_2_SDTest {

    @Test
    public void testPeekModel() {
        // Arrange – create a context with mocked Logback Context and a mocked SaxEventInterpreter
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // 1. When the model stack is empty, peekModel() must return null
        assertNull("peekModel() should return null on an empty stack", ic.peekModel());

        // 2. Push a model and verify that peekModel() returns it
        Model firstModel = Mockito.mock(Model.class);
        ic.pushModel(firstModel);
        assertSame("peekModel() should return the model that was just pushed",
                firstModel, ic.peekModel());

        // 3. Push a second model and verify that peekModel() now returns the new top
        Model secondModel = Mockito.mock(Model.class);
        ic.pushModel(secondModel);
        assertSame("peekModel() should return the most recently pushed model",
                secondModel, ic.peekModel());

        // 4. Pop the top model and ensure peekModel() falls back to the previous one
        ic.popModel();
        assertSame("After popping, peekModel() should return the previous model",
                firstModel, ic.peekModel());

        // 5. Pop the last model and verify that the stack is empty again
        ic.popModel();
        assertNull("After popping all models, peekModel() should return null again",
                ic.peekModel());
    }
}
