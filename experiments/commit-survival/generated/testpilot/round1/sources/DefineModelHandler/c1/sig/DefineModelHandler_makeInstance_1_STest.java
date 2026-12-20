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
 * Unit test for {@link DefineModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that the static factory method returns a non‑null instance of
 * {@code DefineModelHandler} and that the internal {@code context} and {@code ic}
 * fields are correctly initialised with the arguments supplied to the method.
 *
 * The test uses reflection to access the private fields because they are not
 * exposed through the public API.
 */
public class DefineModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockIc);

        // Assert: the returned object must be non‑null and of the correct type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object must be an instance of DefineModelHandler",
                handler instanceof DefineModelHandler);

        // Use reflection to verify that the private fields were set correctly
        // 1. Verify the 'context' field
        Field contextField = DefineModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object contextValue = contextField.get(handler);
        assertSame("The context field should contain the Context passed to makeInstance",
                mockContext, contextValue);

        // 2. Verify the 'ic' (ModelInterpretationContext) field
        Field icField = DefineModelHandler.class.getDeclaredField("ic");
        icField.setAccessible(true);
        Object icValue = icField.get(handler);
        assertSame("The ic field should contain the ModelInterpretationContext passed to makeInstance",
                mockIc, icValue);
    }
}
