package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@link AppenderModelHandler#handle(ModelInterpretationContext, Model)} method.
 */
public class AppenderModelHandler_handle_2_SBTest {

    /**
     * Simple Appender implementation used for reflection‑based instantiation.
     */
    public static class TestAppender extends ch.qos.logback.core.AppenderBase<Object> {
        // No additional behaviour needed for the test.
    }

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // Mock the AppenderModel
        AppenderModel appenderModel = Mockito.mock(AppenderModel.class);
        // Mock the Context that will be injected into the Appender
        Context context = Mockito.mock(Context.class);

        // Define the name and class name used in the model
        final String appenderName = "myAppender";
        final String className = TestAppender.class.getName();

        // Stub the model behaviour
        Mockito.when(appenderModel.getName()).thenReturn(appenderName);
        Mockito.when(appenderModel.getClassName()).thenReturn(className);

        // Stub the mic behaviour
        Mockito.when(mic.subst(appenderName)).thenReturn(appenderName);
        Mockito.when(mic.hasDependers(appenderName)).thenReturn(true);
        Mockito.when(mic.getImport(className)).thenReturn(className);

        // Instantiate the handler and inject the mocked Context via reflection
        AppenderModelHandler handler = new AppenderModelHandler();
        java.lang.reflect.Field ctxField = AppenderModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, context);

        // ----- Act -----------------------------------------------------------
        handler.handle(mic, appenderModel);

        // ----- Assert --------------------------------------------------------
        // Capture the object that was pushed onto the interpretation context
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic, Mockito.times(1)).pushObject(captor.capture());

        Object pushed = captor.getValue();
        assertThat(pushed, instanceOf(TestAppender.class));

        TestAppender createdAppender = (TestAppender) pushed;
        // Verify that the appender received the correct name
        assertEquals(appenderName, createdAppender.getName());
        // Verify that the appender received the injected Context
        assertEquals(context, createdAppender.getContext());
    }
}
