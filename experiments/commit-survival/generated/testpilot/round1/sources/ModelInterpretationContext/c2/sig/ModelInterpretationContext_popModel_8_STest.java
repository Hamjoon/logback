package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_popModel_8_STest {

    @Test
    public void testPopModel() {
        // Arrange: create a mock Context and the ModelInterpretationContext under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create two distinct mock Model instances
        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);

        // Act: push the models onto the internal stack
        mic.pushModel(model1);
        mic.pushModel(model2);

        // Assert: the first pop returns the last pushed model (LIFO order)
        Model poppedFirst = mic.popModel();
        assertSame("popModel should return the most recently pushed model", model2, poppedFirst);

        // Assert: the second pop returns the remaining model
        Model poppedSecond = mic.popModel();
        assertSame("popModel should return the next model in stack", model1, poppedSecond);

        // Assert: popping from an empty stack yields null (no exception)
        Model poppedThird = mic.popModel();
        assertNull("popModel should return null when the stack is empty", poppedThird);
    }
}
