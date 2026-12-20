package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#peekModel()}.
 */
public class SaxEventInterpretationContext_peekModel_2_SBDTest {

    @Test
    public void testPeekModel() {
        // Arrange: create mocks for Context and SaxEventInterpreter, then the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act & Assert 1: when the model stack is empty, peekModel() should return null
        assertNull("peekModel() should return null when the stack is empty", ic.peekModel());

        // Arrange 2: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        ic.pushModel(mockModel);

        // Act & Assert 2: now peekModel() should return the model we just pushed
        Model peeked = ic.peekModel();
        assertNotNull("peekModel() should not return null after a model has been pushed", peeked);
        assertSame("peekModel() should return the model at the top of the stack", mockModel, peeked);
    }
}
