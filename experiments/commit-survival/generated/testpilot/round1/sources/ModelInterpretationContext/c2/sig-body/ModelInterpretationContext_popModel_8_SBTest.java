package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#popModel()}.
 */
public class ModelInterpretationContext_popModel_8_SBTest {

    @Test
    public void testPopModel() {
        // Arrange: create a context and the interpretation context under test
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Create two distinct mock Model instances
        Model firstModel = Mockito.mock(Model.class);
        Model secondModel = Mockito.mock(Model.class);

        // Push them onto the internal model stack (LIFO order)
        mic.pushModel(firstModel);
        mic.pushModel(secondModel);

        // Act: pop the top model
        Model poppedFirst = mic.popModel();

        // Assert: the first pop returns the most‑recently‑pushed model (secondModel)
        assertSame("popModel should return the last model pushed", secondModel, poppedFirst);

        // Act: pop the remaining model
        Model poppedSecond = mic.popModel();

        // Assert: the second pop returns the earlier model (firstModel)
        assertSame("popModel should return the next model after the first pop", firstModel, poppedSecond);
    }
}
