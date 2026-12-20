package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#isModelStackEmpty()}.
 */
public class SaxEventInterpretationContext_isModelStackEmpty_4_STest {

    @Test
    public void testIsModelStackEmpty() {
        // Arrange: create mocks required by the constructor
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty initially", ic.isModelStackEmpty());

        // Act: push a dummy Model onto the stack
        Model dummyModel = Mockito.mock(Model.class);
        ic.pushModel(dummyModel);

        // The stack should now report non‑empty
        assertFalse("Model stack should not be empty after push", ic.isModelStackEmpty());

        // Act: pop the model back off
        Model popped = ic.popModel();
        assertSame("Popped model should be the same instance that was pushed", dummyModel, popped);

        // After popping, the stack must be empty again
        assertTrue("Model stack should be empty after pop", ic.isModelStackEmpty());
    }
}
