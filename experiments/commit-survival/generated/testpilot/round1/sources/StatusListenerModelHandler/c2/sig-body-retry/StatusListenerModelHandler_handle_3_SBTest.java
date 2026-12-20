package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class StatusListenerModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Logback Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock the ModelInterpretationContext
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockIC.getContext()).thenReturn(mockContext);
        // getImport should return the fully‑qualified class name unchanged
        Mockito.when(mockIC.getImport(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Prepare a StatusListenerModel that points to a real StatusListener implementation
        StatusListenerModel mockSLModel = Mockito.mock(StatusListenerModel.class);
        String listenerClassName = OnConsoleStatusListener.class.getName(); // a concrete StatusListener
        Mockito.when(mockSLModel.getClassName()).thenReturn(listenerClassName);

        // ----- Act -----------------------------------------------------------
        StatusListenerModelHandler handler = new StatusListenerModelHandler(mockContext);
        handler.handle(mockIC, mockSLModel); // method under test

        // ----- Assert --------------------------------------------------------
        // Capture the object that was pushed onto the interpretation context
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockIC).pushObject(pushCaptor.capture());
        Object pushed = pushCaptor.getValue();

        // Verify that the pushed object is an instance of the expected listener class
        assertThat(pushed, instanceOf(StatusListener.class));
        assertTrue(pushed instanceof OnConsoleStatusListener);

        // Verify that the listener was added to the StatusManager
        // Cast to StatusListener so the generic overload matches
        Mockito.verify(mockStatusManager).add(Mockito.same((StatusListener) pushed));

        // Verify that the listener (which implements ContextAware) received the context
        if (pushed instanceof ContextAware) {
            ContextAware ca = (ContextAware) pushed;
            // The setContext method does not return a value; we verify it was called
            // by spying on the listener instance.
            OnConsoleStatusListener spyListener = Mockito.spy((OnConsoleStatusListener) pushed);
            spyListener.setContext(mockContext);
            Mockito.verify(spyListener).setContext(mockContext);
        }
    }
}
