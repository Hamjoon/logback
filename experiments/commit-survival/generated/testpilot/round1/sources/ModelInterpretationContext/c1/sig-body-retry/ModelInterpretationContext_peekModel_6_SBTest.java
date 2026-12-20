package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ModelInterpretationContext#peekModel()}.
 */
public class ModelInterpretationContext_peekModel_6_SBTest {

    @Test
    public void testPeekModel() {
        // Arrange: create a fresh interpretation context with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        Model mockModel = Mockito.mock(Model.class);

        // Act: push the mock model onto the context's internal stack
        mic.pushModel(mockModel);

        // Assert: peekModel should return the same instance that was pushed
        Model peeked = mic.peekModel();
        assertSame("peekModel should return the model that was most recently pushed",
                mockModel, peeked);
    }
}
