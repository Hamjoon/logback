package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link AppenderRefModelHandler#handle(ModelInterpretationContext, Model)}.
 * The test verifies that when a valid appender name is supplied, the handler retrieves the
 * appender from the {@link Context} and adds it to the parent object that implements
 * {@link AppenderAttachable}.
 */
public class AppenderRefModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Name of the appender that the <appender-ref> element refers to
        final String appenderName = "myAppender";

        // Build the model that represents <appender-ref name="myAppender"/>
        AppenderRefModel model = new AppenderRefModel();
        // In Logback the attribute is called "ref"
        model.setRef(appenderName);

        // Mock the Context – it should return a mock Appender when asked for the name
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockContext.getObject(appenderName)).thenReturn(mockAppender);

        // Mock the parent object that is currently on the interpretation stack.
        // It must implement AppenderAttachable so that the handler can call addAppender().
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockParent = (AppenderAttachable<Object>) Mockito.mock(AppenderAttachable.class);

        // Mock the ModelInterpretationContext – it supplies the Context and the current stack object.
        ModelInterpretationContext mockInterpContext = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockInterpContext.getContext()).thenReturn(mockContext);
        Mockito.when(mockInterpContext.peekObject()).thenReturn(mockParent);

        // The handler under test – it requires a Context in its constructor
        AppenderRefModelHandler handler = new AppenderRefModelHandler(mockContext);

        // ----- Act -----------------------------------------------------------
        handler.handle(mockInterpContext, model);

        // ----- Assert --------------------------------------------------------
        // Verify that the parent received the appender via addAppender()
        Mockito.verify(mockParent).addAppender(mockAppender);
    }
}
