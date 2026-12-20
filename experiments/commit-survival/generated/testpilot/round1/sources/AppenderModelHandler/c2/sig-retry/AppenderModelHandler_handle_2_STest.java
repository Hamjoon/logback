package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // <-- corrected import
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderModelHandler_handle_2_STest {

    /**
     * A minimal concrete appender used only for reflection‑based instantiation.
     */
    public static class DummyAppender<E> extends ch.qos.logback.core.AppenderBase<E> {
        @Override
        protected void append(E eventObject) {
            // no‑op
        }
    }

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Build a model that points to the dummy appender class.
        AppenderModel model = new AppenderModel();
        model.setClassName(DummyAppender.class.getName());
        model.setName("myAppender");

        // Mock the Logback context.
        Context context = Mockito.mock(Context.class);

        // Mock the InterpretationContext (mic) used by the handler.
        InterpretationContext mic = Mockito.mock(InterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // The object currently on the mic stack implements AppenderAttachable.
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> parent = Mockito.mock(AppenderAttachable.class);
        Mockito.when(mic.peekObject()).thenReturn(parent);

        // The handler under test – it requires a Context in its constructor.
        AppenderModelHandler<?> handler = new AppenderModelHandler<>(context);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert --------------------------------------------------------
        // Capture the appender that the handler created and passed to the parent.
        ArgumentCaptor<Appender> appenderCaptor = ArgumentCaptor.forClass(Appender.class);
        Mockito.verify(parent).addAppender(appenderCaptor.capture());
        Appender capturedAppender = appenderCaptor.getValue();

        // Verify that the appender has been correctly initialised.
        assertEquals("myAppender", capturedAppender.getName());
        assertSame(context, capturedAppender.getContext());

        // Verify that the same instance was pushed onto the mic stack.
        Mockito.verify(mic).pushObject(capturedAppender);
    }
}
