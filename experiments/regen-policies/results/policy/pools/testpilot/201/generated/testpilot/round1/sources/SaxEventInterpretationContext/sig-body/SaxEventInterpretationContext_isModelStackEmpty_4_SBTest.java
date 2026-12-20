package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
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
        // Arrange: create a SaxEventInterpretationContext with mocked dependencies.
        Context mockContext = Mockito.mock(Context.class);
        JoranInterpreter mockInterpreter = Mockito.mock(JoranInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Initially the model stack must be empty.
        assertTrue("Model stack should be empty right after construction", ic.isModelStackEmpty());

        // Act: push a dummy model onto the stack.
        Model dummyModel = Mockito.mock(Model.class);
        ic.pushModel(dummyModel);

        // Assert: after pushing, the stack is no longer empty.
        assertFalse("Model stack should not be empty after a model is pushed", ic.isModelStackEmpty());

        // Clean‑up: pop the model and verify the stack becomes empty again.
        ic.popModel();
        assertTrue("Model stack should be empty after the model is popped", ic.isModelStackEmpty());
    }
}
