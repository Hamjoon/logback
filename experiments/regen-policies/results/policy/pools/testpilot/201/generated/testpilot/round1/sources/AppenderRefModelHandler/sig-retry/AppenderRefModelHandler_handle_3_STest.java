package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderRefModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Mocks
        InterpretationContext interpContext = Mockito.mock(InterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> parent = Mockito.mock(AppenderAttachable.class);
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) Mockito.mock(Appender.class);

        // Stubbing
        Mockito.when(interpContext.getContext()).thenReturn(context);
        Mockito.when(interpContext.peekObject()).thenReturn(parent);
        Mockito.when(appenderRefModel.getRef()).thenReturn("myAppender");
        Mockito.when(context.getObject("myAppender")).thenReturn(appender);

        // Handler under test – the constructor requires a Context instance
        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Execute
        handler.handle(interpContext, (Model) appenderRefModel);

        // Verify that the appender was attached to the parent
        Mockito.verify(parent, Mockito.times(1)).addAppender(appender);
    }
}
