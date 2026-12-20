package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ParamModelHandler;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.*;

public class ParamModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(ParamModelHandler.class));

        // Use reflection to verify that the internal fields were correctly initialised
        // The fields are declared in the superclass ModelHandlerBase
        Class<?> superClass = handler.getClass().getSuperclass();

        Field contextField = superClass.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the same instance passed to makeInstance", mockContext, actualContext);

        Field icField = superClass.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object actualIc = icField.get(handler);
        assertSame("ModelInterpretationContext field should be the same instance passed to makeInstance",
                mockMic, actualIc);
    }
}
