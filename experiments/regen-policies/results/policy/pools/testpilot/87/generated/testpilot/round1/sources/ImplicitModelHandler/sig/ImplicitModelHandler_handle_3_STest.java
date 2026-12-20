package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests for {@link ImplicitModelHandler#handle(ModelInterpretationContext, Model)}.
 *
 * The test verifies that when the supplied {@link Model} is **not** an {@link ImplicitModel},
 * the handler returns immediately and does not interact with the {@link ModelInterpretationContext}.
 */
public class ImplicitModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: a mock ModelInterpretationContext and a Model that is NOT an ImplicitModel
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model nonImplicitModel = Mockito.mock(Model.class); // plain Model, not an ImplicitModel

        // Act: invoke the handler
        ImplicitModelHandler handler = new ImplicitModelHandler();
        handler.handle(mic, nonImplicitModel);

        // Assert: the handler must not have called any method on the context
        verifyNoInteractions(mic);
    }
}
