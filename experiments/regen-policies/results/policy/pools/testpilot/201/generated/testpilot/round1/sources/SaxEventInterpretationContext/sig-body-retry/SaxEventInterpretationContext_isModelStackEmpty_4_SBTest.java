package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#isModelStackEmpty()}.
 *
 * <p>This test provides a minimal stub for {@code JoranInterpreter} because the
 * version of Logback used in the execution environment does not contain that
 * class. The stub is package‑private and only exists to satisfy the compiler;
 * it does not affect the behaviour of {@link SaxEventInterpretationContext}
 * because the interpreter is never used by the methods under test.</p>
 */
public class SaxEventInterpretationContext_isModelStackEmpty_4_SBTest {

    /**
     * Minimal stub for the missing {@code JoranInterpreter} class.
     * It deliberately contains no behaviour – the test only needs an
     * instance to satisfy the constructor of {@link SaxEventInterpretationContext}.
     */
    static class JoranInterpreter {
        // no‑op stub
    }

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
