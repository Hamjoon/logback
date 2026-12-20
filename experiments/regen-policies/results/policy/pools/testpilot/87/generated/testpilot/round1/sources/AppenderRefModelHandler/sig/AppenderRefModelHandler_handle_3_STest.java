package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderRefModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context that holds the named appender
        Context mockContext = mock(Context.class);
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) mock(Appender.class);
        when(mockContext.getObject("MY_APPENDER")).thenReturn(mockAppender);

        // Mock a parent object that implements AppenderAttachable
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockParent = (AppenderAttachable<Object>) mock(AppenderAttachable.class);

        // Prepare the object stack that the ModelInterpretationContext will expose
        Stack<Object> objectStack = new Stack<>();
        objectStack.push(mockParent);

        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getObjectStack()).thenReturn(objectStack);
        when(mic.getContext()).thenReturn(mockContext);

        // Build a real AppenderRefModel with the reference name we expect
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("MY_APPENDER");

        // ----- Act -----------------------------------------------------------
        new AppenderRefModelHandler().handle(mic, model);

        // ----- Assert ---------------------------------------------------------
        // Verify that the parent received the appender via addAppender(...)
        verify(mockParent, times(1)).addAppender(mockAppender);
        // Ensure the stack content has not been altered by the handler
        assertEquals(1, objectStack.size());
        assertSame(mockParent, objectStack.peek());
    }
}
