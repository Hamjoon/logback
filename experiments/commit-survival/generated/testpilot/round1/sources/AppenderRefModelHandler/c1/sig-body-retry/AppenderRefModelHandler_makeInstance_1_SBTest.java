package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the static factory method {@code AppenderRefModelHandler.makeInstance}.
 */
public class AppenderRefModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = AppenderRefModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and is an AppenderRefModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Returned handler should be an AppenderRefModelHandler",
                handler, instanceOf(AppenderRefModelHandler.class));

        // Verify that the handler stores the supplied Context.
        // The 'context' field is declared in the superclass ModelHandlerBase,
        // so we need to obtain it from there.
        try {
            Class<?> superClass = AppenderRefModelHandler.class.getSuperclass(); // ModelHandlerBase
            Field ctxField = superClass.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("Handler should store the supplied Context", mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist or is inaccessible, fail the test – this indicates a
            // change in the implementation that the test was not designed for.
            fail("Unable to verify stored Context via reflection: " + e);
        }
    }
}
