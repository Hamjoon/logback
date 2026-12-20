package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_peekModel_2_SDTest {

    @Test
    public void testPeekModel() {
        // Arrange: create a mock Context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext);

        // Act & Assert: when the model stack is empty, peekModel() must return null
        assertNull("peekModel should return null when the model stack is empty", ic.peekModel());

        // Push the first model and verify that peekModel returns it
        Model firstModel = new Model();
        ic.pushModel(firstModel);
        assertSame("peekModel should return the model that was just pushed", firstModel, ic.peekModel());

        // Push a second model and verify that peekModel now returns the new top of the stack
        Model secondModel = new Model();
        ic.pushModel(secondModel);
        assertSame("peekModel should return the most recently pushed model", secondModel, ic.peekModel());

        // Pop the top model (if the API provides popModel) and verify that peekModel returns the previous one.
        // The popModel method exists in the real Logback class; if it is not public, this line can be omitted.
        ic.popModel();
        assertSame("After popping, peekModel should return the previous model", firstModel, ic.peekModel());
    }
}
