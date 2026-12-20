package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests for {@link ModelInterpretationContext#setTopModel(Model)}.
 */
public class ModelInterpretationContext_setTopModel_4_STest {

    @Test
    public void testSetTopModel() {
        // Arrange: create a mock Context and a ModelInterpretationContext instance.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create a mock Model to be set as the top model.
        Model mockModel = Mockito.mock(Model.class);

        // Act: set the top model.
        mic.setTopModel(mockModel);

        // Assert: the top model stored inside the context is exactly the one we set.
        assertThat(mic.getTopModel(), sameInstance(mockModel));
    }
}
