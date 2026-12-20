package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretContext;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.ModelHandlerException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_handle_2_STest {

    /**
     * Verifies that {@link AppenderModelHandler#handle(ModelInterpretationContext, Model)}
     * correctly:
     * <ul>
     *   <li>instantiates the appender class defined in the model,</li>
     *   <li>sets its name and context,</li>
     *   <li>adds it to the parent {@link AppenderAttachable}, and</li>
     *   <li>pushes the newly created appender onto the {@link ModelInterpretationContext} stack.</li>
     * </ul>
     */
    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Joran interpretation context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context mockContext = mock(Context.class);
        when(mic.getContext()).thenReturn(mockContext);

        // mock a parent that can accept an appender
        AppenderAttachable parent = mock(AppenderAttachable.class);
        when(mic.peekObject()).thenReturn(parent);

        // build a model that refers to our dummy appender class
        AppenderModel model = new AppenderModel();
        model.setName("myDummyAppender");
        model.setClassName(DummyAppender.class.getName());

        // the handler under test
        AppenderModelHandler handler = new AppenderModelHandler();

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert --------------------------------------------------------
        // capture the appender that was added to the parent
        ArgumentCaptor<Appender> addCaptor = ArgumentCaptor.forClass(Appender.class);
        verify(parent, times(1)).addAppender(addCaptor.capture());
        Appender<?> addedAppender = addCaptor.getValue();

        // verify that the same appender instance was pushed onto the stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mic, times(1)).pushObject(pushCaptor.capture());
        assertSame("Pushed object must be the same appender instance", addedAppender, pushCaptor.getValue());

        // verify the appender's configuration
        assertEquals("Appender name must be set from the model", "myDummyAppender", addedAppender.getName());
        assertSame("Appender context must be the one supplied by the MIC", mockContext, addedAppender.getContext());

        // sanity check: the concrete type must be our DummyAppender
        assertTrue("Created appender must be an instance of DummyAppender",
                addedAppender instanceof DummyAppender);
    }

    /**
     * Minimal concrete appender used only for the purpose of this test.
     * Extends {@link AppenderBase} so that it inherits the standard
     * {@code setName}/{@code getName} and {@code setContext}/{@code getContext}
     * implementations.
     */
    public static class DummyAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – this appender is never started in the test.
        }
    }
}
