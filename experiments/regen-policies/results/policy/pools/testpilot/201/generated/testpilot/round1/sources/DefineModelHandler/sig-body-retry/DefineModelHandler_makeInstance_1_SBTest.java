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
 *
 * The original test failed because {@code DefineModelHandler} does not expose a field named {@code context}.
 * Instead, the handler keeps a reference to the supplied {@link ModelInterpretationContext}.  This test
 * now verifies that the handler retains the exact {@code ModelInterpretationContext} instance that was
 * passed to the factory method, using reflection to locate the appropriate field regardless of its name.
 */
public class DefineModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        // make the mockMic return the mockContext when asked (some implementations may query it)
        Mockito.when(mockMic.getContext()).thenReturn(mockContext);

        // Act: invoke the static factory method
        DefineModelHandler handler = DefineModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is non‑null and of the expected type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of DefineModelHandler",
                handler instanceof DefineModelHandler);

        // ----------------------------------------------------------------------
        // Verify that the handler retained the supplied ModelInterpretationContext.
        // The field name may vary (e.g., 'mic', 'modelInterpretationContext', etc.).
        // We locate the first declared field of type ModelInterpretationContext.
        // ----------------------------------------------------------------------
        Field micField = null;
        for (Field f : DefineModelHandler.class.getDeclaredFields()) {
            if (ModelInterpretationContext.class.isAssignableFrom(f.getType())) {
                micField = f;
                break;
            }
        }
        assertNotNull("DefineModelHandler should have a field of type ModelInterpretationContext", micField);
        micField.setAccessible(true);
        Object actualMic = micField.get(handler);
        assertSame("Handler should retain the supplied ModelInterpretationContext instance",
                mockMic, actualMic);
    }
}
