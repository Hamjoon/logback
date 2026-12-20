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

    @Test
    public void testPeekModel() {
        // Arrange: create a real Context and the interpretation context under test
        Context context = new ContextBase();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context);

        // Create a mock Model and push it onto the internal object stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushObject(mockModel);

        // Act & Assert: peekModel should return the same Model instance
        Model peeked = ic.peekModel();
        assertSame("peekModel should return the Model that was pushed", mockModel, peeked);

        // Clean up the stack: remove the Model
        ic.popObject();

        // When the stack is empty, peekModel must return null
        assertNull("peekModel should return null when the stack is empty", ic.peekModel());

        // Push a non‑Model object and verify that peekModel still returns null
        ic.pushObject("not a model");
        assertNull("peekModel should return null when the top object is not a Model", ic.peekModel());
    }
}
