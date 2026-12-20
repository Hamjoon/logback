package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderRefModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the appender that should be attached
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);

        // Mock the Context to return the appender when queried by name
        Context mockContext = mock(Context.class);
        when(mockContext.getObject("myAppender")).thenReturn(mockAppender);

        // Mock the InterpretationContext to return the mocked Context
        InterpretationContext mockInterp = mock(InterpretationContext.class);
        when(mockInterp.getContext()).thenReturn(mockContext);

        // Mock the ModelInterpretationContext to expose the InterpretationContext
        // and to provide the parent object (which must implement AppenderAttachable)
        ModelInterpretationContext mockModelInterp = mock(ModelInterpretationContext.class);
        when(mockModelInterp.getInterpretationContext()).thenReturn(mockInterp);

        // Parent object that will receive the appender
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockParent = mock(AppenderAttachable.class);
        when(mockModelInterp.peekObject()).thenReturn(mockParent);

        // Build the model representing <appender-ref ref="myAppender"/>
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");   // the name used to look up the appender

        // The handler under test
        AppenderRefModelHandler handler = new AppenderRefModelHandler();

        // ----- Act -----------------------------------------------------------
        handler.handle(mockModelInterp, model);

        // ----- Assert --------------------------------------------------------
        // Verify that the parent had addAppender called with the correct appender
        InOrder inOrder = inOrder(mockParent, mockContext);
        inOrder.verify(mockParent).addAppender(mockAppender);
        // Ensure no unexpected interactions
        verifyNoMoreInteractions(mockParent, mockContext, mockInterp, mockModelInterp);
    }
}
