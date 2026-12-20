package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.InOrder;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_postHandle_3_STest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Logback Context that will be supplied to the MIC
        Context mockContext = mock(Context.class);

        // create a real ModelInterpretationContext (the class under test expects a real instance)
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // mock an Appender that will be on the top of the MIC stack
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) mock(Appender.class);
        // make the appender look like it has no name yet (so the handler will set it)
        when(mockAppender.getName()).thenReturn(null);

        // mock a parent that implements AppenderAttachable (the element that contains the appender)
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockParent = (AppenderAttachable<Object>) mock(AppenderAttachable.class);

        // push the parent first, then the appender – the stack top is the appender
        mic.pushObject(mockParent);
        mic.pushObject(mockAppender);

        // create a simple AppenderModel with a name that the handler should apply
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setName("myTestAppender");

        // the handler under test
        AppenderModelHandler handler = new AppenderModelHandler();

        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, (Model) appenderModel);

        // ----- assert --------------------------------------------------------
        // verify that the handler set the appender's name (because it was empty)
        verify(mockAppender).setName("myTestAppender");

        // verify that the appender received the context from the MIC
        verify(mockAppender).setContext(mockContext);

        // verify that the appender was started
        verify(mockAppender).start();

        // verify that the parent (which is AppenderAttachable) received the appender
        verify(mockParent).addAppender(mockAppender);

        // verify ordering: name set -> context set -> start -> addAppender
        InOrder inOrder = inOrder(mockAppender, mockParent);
        inOrder.verify(mockAppender).setName("myTestAppender");
        inOrder.verify(mockAppender).setContext(mockContext);
        inOrder.verify(mockAppender).start();
        inOrder.verify(mockParent).addAppender(mockAppender);
    }
}
