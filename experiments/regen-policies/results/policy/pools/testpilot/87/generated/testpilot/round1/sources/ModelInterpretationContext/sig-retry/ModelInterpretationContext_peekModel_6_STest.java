package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#peekModel()}.
 */
public class ModelInterpretationContext_peekModel_6_STest {

    @Test
    public void testPeekModel() {
        // Create a minimal Context required by ModelInterpretationContext.
        Context context = new ContextBase();

        // Create a fresh interpretation context using the required constructor.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // When the stack is empty, peekModel should return null.
        assertNull("peekModel() should return null on an empty stack", mic.peekModel());

        // Push a mock Model onto the context.
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);

        // peekModel should now return the same instance that was pushed.
        Model peeked = mic.peekModel();
        assertSame("peekModel() should return the model that is on top of the stack", mockModel, peeked);

        // The stack must remain unchanged after peeking; popModel should return the same instance.
        Model popped = mic.popModel();
        assertSame("popModel() should return the same model that was peeked", mockModel, popped);

        // After popping, the stack is empty again, so peekModel should return null.
        assertNull("peekModel() should return null after the model has been popped", mic.peekModel());
    }
}
