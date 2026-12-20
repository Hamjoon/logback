package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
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
 * Tests for {@link DefineModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class DefineModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be a DefineModelHandler",
                handler instanceof DefineModelHandler);

        // Assert: the handler implements LifeCycle (as per the contract of most handlers)
        assertTrue("DefineModelHandler should implement LifeCycle",
                handler instanceof LifeCycle);

        // Use reflection to verify that the internal Context field was set correctly.
        // The field name in DefineModelHandler is assumed to be 'context' (as used in the source comment).
        Field contextField = DefineModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The context stored in the handler should be the one supplied to makeInstance",
                mockContext, actualContext);
    }
}
