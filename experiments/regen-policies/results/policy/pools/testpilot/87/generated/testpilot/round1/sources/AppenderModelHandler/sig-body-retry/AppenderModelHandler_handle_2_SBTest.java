package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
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

        // Handler under test – the constructor now requires a Context
        AppenderModelHandler handler = new AppenderModelHandler(context);

        // The handler inherits a protected 'context' field from its superclass.
        // (We already passed the context via the constructor, but we keep the
        //  reflection step in case the implementation still relies on the field.)
        Field ctxField = handler.getClass().getSuperclass().getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, context);

        // Mocked InterpretationContext (the class used by the current Logback version)
        InterpretationContext ic = mock(InterpretationContext.class);

        // Mocked AppenderModel (the Model passed to the handler)
        AppenderModel appenderModel = mock(AppenderModel.class);
        Model model = appenderModel; // the handler expects a Model, we give the mock

        // Test data
        String appenderName = "myAppender";
        String className = ConsoleAppender.class.getName(); // a real Appender implementation

        // Stub the model behaviour
        when(appenderModel.getName()).thenReturn(appenderName);
        when(appenderModel.getClassName()).thenReturn(className);

        // Stub the InterpretationContext behaviour
        when(ic.subst(appenderName)).thenReturn(appenderName);
        when(ic.subst(className)).thenReturn(className);
        // No object with the same name exists yet – therefore the handler should NOT skip
        when(ic.getObject(appenderName)).thenReturn(null);
        // The import mechanism simply returns the class name we asked for
        when(ic.getImport(className)).thenReturn(className);
        // pushObject just records the call – we will capture the argument later
        doNothing().when(ic).pushObject(any());

        // ----- Act -----------------------------------------------------------
        handler.handle(ic, model);

        // ----- Assert ---------------------------------------------------------
        // Capture the object that was pushed onto the ic stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(ic, times(1)).pushObject(captor.capture());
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
