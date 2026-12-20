package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_STest {

    /**
     * A thin wrapper that makes the protected stack‑manipulation methods of
     * {@link SaxEventInterpretationContext} visible for the test.
     */
    private static final class TestableSaxEventInterpretationContext extends SaxEventInterpretationContext {
        TestableSaxEventInterpretationContext(Context context, SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }

        /** expose the protected {@code pushObject} method */
        void push(Object o) {
            super.pushObject(o);
        }

        /** expose the protected {@code popObject} method */
        Object pop() {
            return super.popObject();
        }
    }

    @Test
    public void testPeekModel() {
        // Arrange: create a real Context and a mock interpreter required by the ctor
        Context context = new ContextBase();
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        TestableSaxEventInterpretationContext ic =
                new TestableSaxEventInterpretationContext(context, mockInterpreter);

        // Create a mock Model and push it onto the internal object stack
        Model mockModel = Mockito.mock(Model.class);
        ic.push(mockModel);

        // Act & Assert: peekModel should return the same Model instance
        Model peeked = ic.peekModel();
        assertSame("peekModel should return the Model that was pushed", mockModel, peeked);

        // Clean up the stack: remove the Model
        ic.pop();

        // When the stack is empty, peekModel must return null
        assertNull("peekModel should return null when the stack is empty", ic.peekModel());

        // Push a non‑Model object and verify that peekModel still returns null
        ic.push("not a model");
        assertNull("peekModel should return null when the top object is not a Model", ic.peekModel());
    }
}
