package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_SBDTest {

    @Test
    public void testPeekModel() {
        // Arrange: create a minimal Context and the interpretation context under test
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, interpreter);

        // Initially the model stack is empty, so peekModel should return null
        assertNull("peekModel should return null when the stack is empty", ic.peekModel());

        // Create a mock Model and push it onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Now peekModel should return the same instance that was pushed
        Model peeked = ic.peekModel();
        assertNotNull("peekModel should not return null after a model is pushed", peeked);
        assertSame("peekModel should return the model that is on top of the stack", mockModel, peeked);

        // Clean up: pop the model and verify the stack is empty again
        ic.popModel();
        assertNull("peekModel should return null after the model is popped", ic.peekModel());
    }
}
