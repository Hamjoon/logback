package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.EmptyStackException;

/**
 * Tests for {@link ModelInterpretationContext#popModel()}.
 */
public class ModelInterpretationContext_popModel_8_SBTest {

    @Test
    public void testPopModel() {
        // Arrange: create a fresh context and two mock models
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());
        Model model1 = Mockito.mock(Model.class);
        Model model2 = Mockito.mock(Model.class);

        // Act: push the models onto the context stack
        mic.pushModel(model1);
        mic.pushModel(model2);

        // Assert: the first pop returns the last model pushed (LIFO)
        Model poppedFirst = mic.popModel();
        assertThat(poppedFirst, Matchers.sameInstance(model2));

        // Assert: the second pop returns the remaining model
        Model poppedSecond = mic.popModel();
        assertThat(poppedSecond, Matchers.sameInstance(model1));

        // Assert: popping from an empty stack throws EmptyStackException
        try {
            mic.popModel();
            fail("Expected EmptyStackException when popping from an empty model stack");
        } catch (EmptyStackException e) {
            // expected – test passes
        }
    }
}
