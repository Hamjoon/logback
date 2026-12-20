package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ModelHandlerException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class AppenderModelHandler_postHandle_3_STest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the InterpretationContext (used by the handler)
        InterpretationContext mic = mock(InterpretationContext.class);
        Context context = mock(Context.class);
        when(mic.getContext()).thenReturn(context);

        // Mock a parent that implements AppenderAttachable
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> parent = mock(AppenderAttachable.class);
        when(mic.peekObject()).thenReturn(parent);

        // Mock an Appender that also implements LifeCycle
        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) mock(Appender.class,
                withSettings().extraInterfaces(LifeCycle.class));
        LifeCycle lifeCycle = (LifeCycle) appender; // cast to the extra interface

        // Mock the AppenderModel (the Model argument)
        AppenderModel appenderModel = mock(AppenderModel.class);
        when(appenderModel.getName()).thenReturn("myAppender");

        // Create the handler under test – it requires a Context in its constructor
        AppenderModelHandler handler = new AppenderModelHandler(context);

        // Use reflection to inject the mocked appender and appenderModel into the handler
        Field appenderField = AppenderModelHandler.class.getDeclaredField("appender");
        appenderField.setAccessible(true);
        appenderField.set(handler, appender);

        Field modelField = AppenderModelHandler.class.getDeclaredField("appenderModel");
        modelField.setAccessible(true);
        modelField.set(handler, appenderModel);

        // ----- Act -----------------------------------------------------------
        handler.postHandle(mic, appenderModel);

        // ----- Assert --------------------------------------------------------
        // The appender should have received the context
        verify(appender, times(1)).setContext(context);

        // Because the appender implements LifeCycle, start() must be invoked
        verify(lifeCycle, times(1)).start();

        // The parent (AppenderAttachable) must have the appender added
        verify(parent, times(1)).addAppender(appender);
    }
}
