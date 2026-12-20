package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_STest {

    @Test
    public void testPeekModel() {
        // Arrange: create a mock Context and a mock SaxEventInterpreter,
        // then create the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act & Assert: when no model has been pushed, peekModel should return null
        assertNull("peekModel() should return null on an empty stack", ic.peekModel());

        // Arrange: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Act & Assert: peekModel should now return the model that was just pushed
        assertSame("peekModel() should return the model that is on top of the stack",
                mockModel, ic.peekModel());

        // Verify that peek does not remove the model
        Model popped = ic.popModel();
        assertSame("popModel() should return the same model that was peeked", mockModel, popped);

        // After popping, the stack is empty again, so peekModel should be null
        assertNull("peekModel() should return null after the model has been popped", ic.peekModel());
    }
}
