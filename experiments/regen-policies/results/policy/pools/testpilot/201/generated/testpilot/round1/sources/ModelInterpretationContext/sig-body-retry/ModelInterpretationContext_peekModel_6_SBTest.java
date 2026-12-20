package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#peekModel()}.
 */
public class ModelInterpretationContext_peekModel_6_SBTest {

    @Test
    public void testPeekModel() {
        // Arrange: create a fresh context with a mocked Logback Context and a mock model
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        Model mockModel = Mockito.mock(Model.class);

        // Act: push the mock onto the stack and then peek
        mic.pushModel(mockModel);
        Model peekedModel = mic.peekModel();

        // Assert: the peeked model is the same instance that was pushed
        assertSame("peekModel should return the model that was most recently pushed",
                mockModel, peekedModel);

        // Additionally verify that the stack size has not changed (peek does not pop)
        Model poppedModel = mic.popModel();
        assertSame("popModel after peek should still return the same model",
                mockModel, poppedModel);
    }
}
