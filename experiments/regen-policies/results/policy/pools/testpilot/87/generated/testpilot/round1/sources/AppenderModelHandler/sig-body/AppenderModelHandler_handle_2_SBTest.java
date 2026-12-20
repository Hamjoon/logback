package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_handle_2_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Real context used by the handler
        Context context = new ch.qos.logback.core.ContextBase();

        // Handler under test
        AppenderModelHandler handler = new AppenderModelHandler();

        // The handler inherits a protected 'context' field from its superclass.
        // Inject our test context via reflection.
        Field ctxField = handler.getClass().getSuperclass().getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, context);

        // Mocked ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // Mocked AppenderModel (the Model passed to the handler)
        AppenderModel appenderModel = mock(AppenderModel.class);
        Model model = appenderModel; // the handler expects a Model, we give the mock

        // Test data
        String appenderName = "myAppender";
        String className = ConsoleAppender.class.getName(); // a real Appender implementation

        // Stub the mic and model behaviour
        when(appenderModel.getName()).thenReturn(appenderName);
        when(appenderModel.getClassName()).thenReturn(className);
        when(mic.subst(appenderName)).thenReturn(appenderName);
        when(mic.hasDependers(appenderName)).thenReturn(true);
        when(mic.getImport(className)).thenReturn(className);
        // pushObject just records the call – we will capture the argument later
        doNothing().when(mic).pushObject(any());

        // ----- Act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- Assert ---------------------------------------------------------
        // Capture the object that was pushed onto the mic stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mic, times(1)).pushObject(captor.capture());
        Object pushed = captor.getValue();

        // It must be an Appender and specifically a ConsoleAppender
        assertThat(pushed, instanceOf(Appender.class));
        assertThat(pushed, instanceOf(ConsoleAppender.class));

        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) pushed;

        // The appender must have the context we injected
        assertSame(context, appender.getContext());

        // The appender name must be the substituted name
        assertEquals(appenderName, appender.getName());

        // The model should NOT have been marked as skipped
        verify(appenderModel, never()).markAsSkipped();
    }
}
