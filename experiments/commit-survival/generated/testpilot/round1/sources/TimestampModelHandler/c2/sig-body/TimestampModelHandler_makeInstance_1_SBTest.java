package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the static factory method {@code TimestampModelHandler.makeInstance}.
 */
public class TimestampModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase result = TimestampModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the result must be a non‑null TimestampModelHandler
        assertNotNull("Factory method returned null", result);
        assertThat("Returned object is not a TimestampModelHandler",
                result, instanceOf(TimestampModelHandler.class));

        // Additionally verify that the internal Context field was set correctly.
        // TimestampModelHandler stores the Context in a private field named "context".
        Field contextField = TimestampModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(result);
        assertSame("The handler's context field does not reference the supplied Context",
                mockContext, actualContext);
    }
}
