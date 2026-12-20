package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#isModelStackEmpty()}.
 */
public class SaxEventInterpretationContext_isModelStackEmpty_4_SBTest {

    @Test
    public void testIsModelStackEmpty() {
        // Arrange: create a mock Context and a mock SaxEventInterpreter (required by the constructor)
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty right after construction", ic.isModelStackEmpty());

        // Act: push a model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Assert: after pushing, the stack is no longer empty
        assertFalse("Model stack should not be empty after a push", ic.isModelStackEmpty());

        // Act: pop the model back off
        ic.popModel();

        // Assert: the stack is empty again
        assertTrue("Model stack should be empty after popping the only element", ic.isModelStackEmpty());
    }
}
