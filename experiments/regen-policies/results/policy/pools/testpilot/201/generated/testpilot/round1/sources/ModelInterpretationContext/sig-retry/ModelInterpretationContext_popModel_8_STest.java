package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.EmptyStackException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelInterpretationContext_popModel_8_STest {

    @Test
    public void testPopModel() {
        // Arrange: create a mock Context and the interpretation context under test
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Create two mock Model instances to push onto the stack
        Model firstModel = mock(Model.class);
        Model secondModel = mock(Model.class);

        // Act: push the models (LIFO order) and then pop them
        mic.pushModel(firstModel);
        mic.pushModel(secondModel);

        // The first pop should return the most‑recently‑pushed model (secondModel)
        Model poppedFirst = mic.popModel();
        assertSame("popModel should return the top model (secondModel)", secondModel, poppedFirst);

        // The second pop should return the earlier model (firstModel)
        Model poppedSecond = mic.popModel();
        assertSame("popModel should return the next model (firstModel)", firstModel, poppedSecond);

        // The stack is now empty; a further pop should throw EmptyStackException
        assertThrows("popModel on an empty stack should throw EmptyStackException",
                EmptyStackException.class,
                mic::popModel);
    }
}
