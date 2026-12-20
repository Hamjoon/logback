package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_makeInstance_2_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler must not be null
        assertNotNull("Handler should not be null", handler);

        // Assert: the handler must expose the same Context via the ContextAware contract
        assertTrue("Handler should implement ContextAware", handler instanceof ContextAware);
        ContextAware ca = (ContextAware) handler;
        assertSame("Context should be the one supplied to makeInstance", mockContext, ca.getContext());

        // Assert: the internal ModelInterpretationContext reference must be the one supplied.
        // The field name is not part of the public API, so we use reflection.
        Field micField;
        try {
            micField = ImplicitModelHandler.class.getDeclaredField("mic");
        } catch (NoSuchFieldException e) {
            // Some Logback versions name the field differently; try the alternative name.
            micField = ImplicitModelHandler.class.getDeclaredField("modelInterpretationContext");
        }
        micField.setAccessible(true);
        Object actualMic = micField.get(handler);
        assertSame("ModelInterpretationContext should be the one supplied to makeInstance", mockMic, actualMic);
    }
}
