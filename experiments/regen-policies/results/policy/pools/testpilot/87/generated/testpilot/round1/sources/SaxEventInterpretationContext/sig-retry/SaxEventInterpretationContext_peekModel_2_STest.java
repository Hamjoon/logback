package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_peekModel_2_STest {

    @Test
    public void testPeekModel() {
        // create mocks required by the constructor
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // instantiate the interpretation context with the mocked dependencies
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // initially the model stack is empty, peekModel should return null
        assertNull("peekModel() should return null when the stack is empty", ic.peekModel());

        // push a mock Model onto the stack and verify peekModel returns it
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);
        assertSame("peekModel() should return the model that was pushed", mockModel, ic.peekModel());

        // pop the model and verify the stack is empty again
        ic.popModel();
        assertNull("peekModel() should return null after the model is popped", ic.peekModel());
    }
}
