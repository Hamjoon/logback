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
        // Arrange: create mocks for the required constructor arguments
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty before any push", ic.isModelStackEmpty());

        // Act: push a dummy Model onto the stack
        Model dummyModel = new Model() {
            // No additional behaviour needed for this test
        };
        ic.pushModel(dummyModel);

        // Assert: after pushing, the stack must not be empty
        assertFalse("Model stack should not be empty after a push", ic.isModelStackEmpty());

        // Act: pop the model back off the stack
        ic.popModel();

        // Assert: the stack should be empty again
        assertTrue("Model stack should be empty after popping the only element", ic.isModelStackEmpty());
    }
}
