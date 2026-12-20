package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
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
        // Arrange: create a minimal Logback context and a mock configurator
        Context context = new ContextBase();
        GenericXMLConfigurator configurator = Mockito.mock(GenericXMLConfigurator.class);
        // The configurator's setContext method is a void method; calling it on the mock is safe.
        configurator.setContext(context);

        // Create the ModelInterpretationContext under test
        ModelInterpretationContext mic = new ModelInterpretationContext(context, configurator);

        // Mock a Model instance and push it onto the context's internal stack
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);

        // Act: peek at the top model without removing it
        Model peekedModel = mic.peekModel();

        // Assert: the peeked model is the same instance that was pushed
        assertSame("peekModel should return the model that was most recently pushed",
                mockModel, peekedModel);

        // Verify that the stack was not altered by peekModel
        Model poppedModel = mic.popModel();
        assertSame("popModel should still return the same model after a peek",
                mockModel, poppedModel);

        // After popping, the stack should be empty; peekModel should now return null
        assertNull("peekModel should return null when the model stack is empty",
                mic.peekModel());
    }
}
