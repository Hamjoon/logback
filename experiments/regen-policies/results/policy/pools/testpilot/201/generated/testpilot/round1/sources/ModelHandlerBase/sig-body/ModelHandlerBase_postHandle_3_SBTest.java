package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link ModelHandlerBase#postHandle(ModelInterpretationContext, Model)}.
 * The base implementation is a no‑op, so the test verifies that invoking it does not
 * throw an exception and does not interact with the supplied {@link ModelInterpretationContext}
 * or {@link Model} instances.
 */
public class ModelHandlerBase_postHandle_3_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: create a real (but abstract) ModelHandlerBase mock that calls real methods
        ModelHandlerBase handler = Mockito.mock(ModelHandlerBase.class, Mockito.CALLS_REAL_METHODS);

        // Mock the collaborators required by postHandle
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // Act: invoke the method under test
        handler.postHandle(mic, model);

        // Assert: no exception was thrown and there were no interactions with the mocks
        Mockito.verifyZeroInteractions(mic, model);
    }
}
