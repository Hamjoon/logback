package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // <-- correct class in this Logback version
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_handle_2_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the InterpretationContext and its collaborators
        InterpretationContext mic = mock(InterpretationContext.class);
        Context context = mock(Context.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> parentAttachable = mock(AppenderAttachable.class);

        // Mock the AppenderModel (the Model passed to the handler)
        AppenderModel appenderModel = mock(AppenderModel.class);
        String className = "com.example.MyAppender";
        String appenderName = "TEST_APPENDER";

        when(appenderModel.getClassName()).thenReturn(className);
        when(appenderModel.getName()).thenReturn(appenderName);

        // Mock an Appender that also implements LifeCycle
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class,
                withSettings().extraInterfaces(LifeCycle.class));

        // Context should return the mocked appender when asked for the class name
        when(context.getObject(className)).thenReturn(appender);
        // Mic should return the mocked context and parent attachable
        when(mic.getContext()).thenReturn(context);
        // In the current Logback API the method is getParent()
        when(mic.getParent()).thenReturn(parentAttachable);

        // ----- Act -----------------------------------------------------------
        // The handler requires a Context in its constructor
        AppenderModelHandler<Object> handler = new AppenderModelHandler<>(context);
        handler.handle(mic, (Model) appenderModel);

        // ----- Assert --------------------------------------------------------
        // Verify that the appender's name was set correctly
        verify(appender).setName(appenderName);

        // Verify that the appender was stored in the context under its name
        verify(context).putObject(appenderName, appender);

        // Verify that the appender was added to the parent attachable (if any)
        verify(parentAttachable).addAppender(appender);

        // Verify that the appender's lifecycle was started
        LifeCycle lc = (LifeCycle) appender;
        verify(lc).start();

        // Ensure no unexpected interactions
        verifyNoMoreInteractions(appender, context, mic, parentAttachable, appenderModel);
    }
}
