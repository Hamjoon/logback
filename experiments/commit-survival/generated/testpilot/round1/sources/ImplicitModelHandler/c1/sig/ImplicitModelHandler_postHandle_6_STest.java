package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests for {@link ImplicitModelHandler#postHandle(ModelInterpretationContext, Model)}.
 *
 * The contract of {@code postHandle} is that it only acts on {@link ImplicitModel}
 * instances.  When a generic {@link Model} (i.e. not an {@code ImplicitModel}) is
 * supplied, the method must not interact with the {@link ModelInterpretationContext}
 * at all.  This test verifies that behaviour.
 */
public class ImplicitModelHandler_postHandle_6_STest {

    @Test
    public void testPostHandle() {
        // Arrange: a mock interpretation context and a generic (non‑implicit) model
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model genericModel = Mockito.mock(Model.class); // not an ImplicitModel

        ImplicitModelHandler handler = new ImplicitModelHandler();

        // Act: invoke the method under test
        handler.postHandle(mic, genericModel);

        // Assert: the handler must not have called any method on the context
        verifyNoInteractions(mic);
    }
}
