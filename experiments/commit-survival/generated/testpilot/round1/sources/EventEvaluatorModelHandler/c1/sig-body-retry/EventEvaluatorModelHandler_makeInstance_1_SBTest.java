package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the static {@code makeInstance} factory method of {@link EventEvaluatorModelHandler}.
 */
public class EventEvaluatorModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a mock for the required Context argument
        Context mockContext = Mockito.mock(Context.class);

        // Dynamically load the ModelInterpretationContext class (it may be absent at compile time)
        Class<?> micClass;
        try {
            micClass = Class.forName("ch.qos.logback.core.joran.spi.ModelInterpretationContext");
        } catch (ClassNotFoundException e) {
            fail("Required class ch.qos.logback.core.joran.spi.ModelInterpretationContext not found: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // Create a mock instance of the dynamically loaded class
        Object mockMic = Mockito.mock(micClass);

        // Act: invoke the factory method via reflection to avoid compile‑time dependency on the class
        Method makeInstanceMethod = EventEvaluatorModelHandler.class.getMethod("makeInstance", Context.class, micClass);
        Object handlerObj = makeInstanceMethod.invoke(null, mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handlerObj);
        assertThat("Handler should be an instance of EventEvaluatorModelHandler",
                handlerObj, instanceOf(EventEvaluatorModelHandler.class));

        // Optional sanity check: the handler should retain the supplied context.
        // Since EventEvaluatorModelHandler does not expose a public getter for the context,
        // we verify via reflection.
        try {
            Field ctxField = EventEvaluatorModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handlerObj);
            assertSame("The stored context should be the one supplied to makeInstance",
                    mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the implementation changes and the field is not present, fail the test.
            fail("Unable to verify stored context via reflection: " + e);
        }
    }
}
