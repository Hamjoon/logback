package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the static factory method {@code DefineModelHandler.makeInstance(Context, ModelInterpretationContext)}.
 */
public class DefineModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is non‑null and of the expected type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of DefineModelHandler",
                handler instanceof DefineModelHandler);

        // Assert: the internal Context field of the handler is the same instance we passed in.
        // The field is private, so we use reflection to read it.
        Field contextField = DefineModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler should retain the supplied Context instance", mockContext, actualContext);
    }
}
