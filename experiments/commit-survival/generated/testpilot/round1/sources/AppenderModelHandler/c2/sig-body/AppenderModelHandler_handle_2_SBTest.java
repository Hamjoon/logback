package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderModelHandler_handle_2_SBTest {

    /**
     * Tests the successful handling of an {@link AppenderModel}.
     * The test verifies that:
     * <ul>
     *   <li>The appender name is correctly substituted.</li>
     *   <li>The {@link ModelInterpretationContext} reports that the appender has dependers.</li>
     *   <li>The appender class is instantiated via {@link OptionHelper}.</li>
     *   <li>The created appender is pushed onto the {@link ModelInterpretationContext} stack.</li>
     *   <li>The appender receives the expected name and context.</li>
     * </ul>
     */
    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Dummy appender class that can be instantiated by reflection.
        class DummyAppender<E> extends ch.qos.logback.core.AppenderBase<E> {
            // No extra behaviour needed for the test.
        }

        // Mocks required by the handler.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        AppenderModel appenderModel = Mockito.mock(AppenderModel.class);
        Context context = Mockito.mock(Context.class);

        // Test data.
        final String appenderName = "myAppender";
        final String appenderClassName = DummyAppender.class.getName();

        // Stub the interactions with the ModelInterpretationContext.
        Mockito.when(appenderModel.getName()).thenReturn(appenderName);
        Mockito.when(mic.subst(appenderName)).thenReturn(appenderName);
        Mockito.when(mic.hasDependers(appenderName)).thenReturn(true);
        Mockito.when(appenderModel.getClassName()).thenReturn(appenderClassName);
        Mockito.when(mic.getImport(appenderClassName)).thenReturn(appenderClassName);

        // ----- Act -----------------------------------------------------------
        AppenderModelHandler handler = new AppenderModelHandler();
        // The handler inherits ContextAwareBase, so we can set the context directly.
        handler.setContext(context);

        // Invoke the method under test.
        handler.handle(mic, appenderModel);

        // ----- Assert ---------------------------------------------------------
        // Capture the object that was pushed onto the MIC stack.
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic).pushObject(pushCaptor.capture());

        Object pushed = pushCaptor.getValue();
        assertThat("Pushed object should be an Appender", pushed, instanceOf(Appender.class));

        @SuppressWarnings("unchecked")
        Appender<Object> pushedAppender = (Appender<Object>) pushed;

        // Verify that the appender's name was set correctly.
        assertEquals("Appender name should be set to the substituted name", appenderName, pushedAppender.getName());

        // Verify that the appender received the same context that we injected into the handler.
        // Since DummyAppender extends AppenderBase, we can cast to that concrete type to inspect the context.
        assertThat("Appender should have the same context as the handler", 
                ((ch.qos.logback.core.AppenderBase<?>) pushedAppender).getContext(), is(context));

        // Ensure that the handler did not mark an error (inError flag is private, but we can infer
        // that no exception was thrown and the push succeeded).
        // Additionally, verify that the model was not marked as skipped.
        Mockito.verify(appenderModel, Mockito.never()).markAsSkipped();
    }
}
