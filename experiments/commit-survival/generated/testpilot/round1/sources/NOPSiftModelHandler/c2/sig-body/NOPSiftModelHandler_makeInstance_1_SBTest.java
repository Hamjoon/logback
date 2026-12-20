package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link NOPSiftModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class NOPSiftModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned object is non‑null, of the correct type and holds the supplied context
        assertNotNull("Handler should not be null", handler);
        assertThat("Handler should be an instance of NOPSiftModelHandler",
                handler, Matchers.instanceOf(NOPSiftModelHandler.class));
        // ModelHandlerBase (the superclass) exposes getContext()
        assertSame("Handler should retain the supplied Context",
                mockContext, handler.getContext());
    }
}
