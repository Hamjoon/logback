package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.AppenderModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

/**
 * Test for {@link AppenderModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class AppenderModelHandler_handle_2_STest {

    /**
     * Simple appender used for the test. It does not start any background threads
     * and simply records the context it receives.
     */
    public static class TestAppender extends AppenderBase<Object> {
        // No additional behaviour required for the test.

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test appender does not process events.
        }
    }

    @Test
    public void testHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a model that describes the TestAppender.
        AppenderModel model = new AppenderModel();
        model.setName("testAppender");
        model.setClassName(TestAppender.class.getName());

        // Mock the ModelInterpretationContext and its Context.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // The handler under test – it needs the Context in its constructor.
        AppenderModelHandler handler = new AppenderModelHandler(mockContext);

        // Capture the object that the handler pushes onto the MIC stack.
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.doNothing().when(mic).pushObject(pushCaptor.capture());

        // ----- act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- assert ---------------------------------------------------------
        // Verify that pushObject was called exactly once.
        Mockito.verify(mic, Mockito.times(1)).pushObject(Mockito.any());

        // Retrieve the object that was pushed.
        Object pushed = pushCaptor.getValue();
        assertTrue("Pushed object should be an Appender", pushed instanceof Appender);
        Appender<?> appender = (Appender<?>) pushed;

        // The appender should be an instance of our TestAppender.
        assertThat(appender, Matchers.instanceOf(TestAppender.class));

        // The appender's context must be the mock context supplied by the MIC.
        assertSame("Appender context should be the one provided by ModelInterpretationContext",
                mockContext, appender.getContext());

        // The appender's name must match the name set in the model.
        assertEquals("testAppender", appender.getName());
    }
}
