package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#popModel()}.
 */
public class SaxEventInterpretationContext_popModel_5_STest {

    @Test
    public void testPopModel() {
        // Arrange: create mocks for Context and SaxEventInterpreter, then the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act & Assert: popping from an empty stack should return null
        assertNull("popModel() should return null when the model stack is empty", ic.popModel());

        // Arrange: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Act: pop the model
        Model poppedModel = ic.popModel();

        // Assert: the popped model is the same instance that was pushed
        assertSame("popModel() should return the model that was most recently pushed", mockModel, poppedModel);

        // Act & Assert: after popping, the stack is empty again, so popModel returns null
        assertNull("popModel() should return null after the last model has been popped", ic.popModel());
    }
}
