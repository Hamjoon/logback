package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ModelInterpretationContext#peekModel()}.
 *
 * The test pushes a mock {@link Model} onto the {@link ModelInterpretationContext}'s
 * internal stack, peeks at the top element and verifies that the same instance is
 * returned without removing it from the stack.
 */
public class ModelInterpretationContext_peekModel_6_SBTest {

    @Test
    public void testPeekModel() {
        // Arrange: create a suitable Context and the interpretation context,
        // then create a mock Model.
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        Model mockModel = Mockito.mock(Model.class);

        // Act: push the mock onto the stack and peek.
        mic.pushModel(mockModel);
        Model peekedModel = mic.peekModel();

        // Assert: the peeked model is the same instance that was pushed.
        assertSame(
                "peekModel should return the model that was most recently pushed",
                mockModel,
                peekedModel
        );

        // Additional sanity check: the model is still on the stack (pop should return it).
        Model poppedModel = mic.popModel();
        assertSame(
                "popModel after peekModel should still return the same model",
                mockModel,
                poppedModel
        );
    }
}
