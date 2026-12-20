package ch.qos.logback.core.model.processor;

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
        // Arrange: create a fresh context and a mock model
        ModelInterpretationContext mic = new ModelInterpretationContext();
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
