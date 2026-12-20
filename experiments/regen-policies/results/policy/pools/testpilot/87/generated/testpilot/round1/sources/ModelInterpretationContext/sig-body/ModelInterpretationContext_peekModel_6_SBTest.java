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
public class ModelInterpretationContext_peekModel_6_SBTest {

    @Test
    public void testPeekModel() {
        // Arrange: create a context and the interpretation context under test
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Create a mock Model and push it onto the internal stack
        Model pushedModel = Mockito.mock(Model.class);
        mic.pushModel(pushedModel);

        // Act: retrieve the model using peekModel()
        Model peekedModel = mic.peekModel();

        // Assert: the returned model should be the same instance that was pushed
        assertSame("peekModel should return the model that was most recently pushed", 
                   pushedModel, peekedModel);
    }
}
