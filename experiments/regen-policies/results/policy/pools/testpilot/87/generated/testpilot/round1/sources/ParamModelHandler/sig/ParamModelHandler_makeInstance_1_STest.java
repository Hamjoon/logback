package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link ParamModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class ParamModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockIC);

        // Assert: a non‑null handler of the correct concrete type is returned
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ParamModelHandler",
                handler instanceof ParamModelHandler);

        // Use reflection to verify that the internal fields have been set correctly.
        // The fields are declared in the superclass ModelHandlerBase.
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should contain the supplied mock", mockContext, actualContext);

        Field icField = ModelHandlerBase.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object actualIC = icField.get(handler);
        assertSame("InterpretationContext field should contain the supplied mock",
                mockIC, actualIC);
    }
}
