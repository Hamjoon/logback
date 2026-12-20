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
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = ParamModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned object is non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be a ParamModelHandler",
                handler instanceof ParamModelHandler);

        // Verify that the internal fields were correctly initialised.
        // ModelHandlerBase stores the Context and ModelInterpretationContext in private fields.
        // Use reflection to read them (the class does not expose public getters).
        Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object actualContext = ctxField.get(handler);
        assertSame("Context field should be the mock passed to makeInstance", mockContext, actualContext);

        Field icField = ModelHandlerBase.class.getDeclaredField("interpretationContext");
        icField.setAccessible(true);
        Object actualIc = icField.get(handler);
        assertSame("ModelInterpretationContext field should be the mock passed to makeInstance",
                mockIc, actualIc);
    }
}
