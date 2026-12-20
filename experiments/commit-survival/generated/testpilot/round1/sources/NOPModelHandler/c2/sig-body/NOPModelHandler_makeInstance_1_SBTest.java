package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NOPModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class NOPModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, mockIC);

        // Assert: the returned handler is non‑null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, Matchers.instanceOf(NOPModelHandler.class));

        // Additionally verify that the handler holds the supplied Context.
        // NOPModelHandler inherits a getContext() method from its superclass.
        try {
            java.lang.reflect.Method getContextMethod = handler.getClass().getMethod("getContext");
            Object actualContext = getContextMethod.invoke(handler);
            assertSame("Handler should retain the supplied Context", mockContext, actualContext);
        } catch (NoSuchMethodException e) {
            fail("NOPModelHandler does not expose a getContext() method");
        } catch (Exception e) {
            fail("Unexpected exception while accessing getContext(): " + e);
        }
    }
}
