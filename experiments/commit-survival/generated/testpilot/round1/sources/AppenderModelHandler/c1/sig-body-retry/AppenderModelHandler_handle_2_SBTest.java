package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderModelHandler_handle_2_SBTest {

    /**
     * Verify that {@link AppenderModelHandler#handle(ModelInterpretationContext, Model)} correctly
     * instantiates an appender, sets its context and name, and pushes it onto the
     * {@link ModelInterpretationContext} when the appender is referenced.
     */
    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Logback context that will be injected into the handler.
        Context mockContext = Mockito.mock(Context.class);

        // Create the handler and inject the mocked context.
        // The handler is generic; we can use a wildcard as the type argument.
        AppenderModelHandler<?> handler = new AppenderModelHandler<>(mockContext);

        // Mock the ModelInterpretationContext used during processing.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Mock the AppenderModel that represents the XML element.
        AppenderModel appenderModel = Mockito.mock(AppenderModel.class);
        Mockito.when(appenderModel.getName()).thenReturn("myAppender");
        Mockito.when(appenderModel.getClassName()).thenReturn(TestAppender.class.getName());

        // Define the behaviour of the MIC for name substitution and dependency check.
        Mockito.when(mic.subst("myAppender")).thenReturn("myAppender");
        Mockito.when(mic.hasDependers("myAppender")).thenReturn(true);
        // The import mechanism simply returns the fully‑qualified class name we supplied.
        Mockito.when(mic.getImport(TestAppender.class.getName())).thenReturn(TestAppender.class.getName());

        // ----- Act -----------------------------------------------------------
        handler.handle(mic, appenderModel);

        // ----- Assert --------------------------------------------------------
        // Capture the object that the handler pushed onto the MIC.
        ArgumentCaptor<Appender> captor = ArgumentCaptor.forClass(Appender.class);
        Mockito.verify(mic).pushObject(captor.capture());

        Appender<?> pushedAppender = captor.getValue();
        assertNotNull("The pushed appender should not be null", pushedAppender);
        assertTrue("The pushed object should be an instance of TestAppender",
                pushedAppender instanceof TestAppender);

        // Verify that the appender received the correct name.
        assertEquals("myAppender", pushedAppender.getName());

        // Verify that the appender's context was set to the mock context.
        assertSame("The appender's context should be the mock context",
                mockContext, ((TestAppender<?>) pushedAppender).getContext());
    }

    /**
     * Minimal concrete appender used for reflection‑based instantiation.
     */
    public static class TestAppender<E> extends ch.qos.logback.core.AppenderBase<E> {
        @Override
        protected void append(E eventObject) {
            // No‑op – we only need a concrete class for instantiation.
        }
    }
}
