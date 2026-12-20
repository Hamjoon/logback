package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;

import java.lang.reflect.Field;

/**
 * Tests the {@code postHandle} method of {@link StatusListenerModelHandler}.
 */
public class StatusListenerModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // Mock the ModelInterpretationContext (mic)
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // Mock a generic Model (not used by the method under test)
        Model model = Mockito.mock(Model.class);

        // Create a mock that implements both StatusListener and LifeCycle
        StatusListener statusListener = Mockito.mock(
                StatusListener.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        // Cast to LifeCycle so we can verify start() later
        LifeCycle lifeCycle = (LifeCycle) statusListener;

        // mic.peekObject() should return the same statusListener instance
        Mockito.when(mic.peekObject()).thenReturn(statusListener);
        // mic.popObject() does nothing (just need to verify it is called)
        Mockito.doNothing().when(mic).popObject();

        // Create a concrete handler that forces isEffectivelyAdded() to true
        StatusListenerModelHandler handler = new StatusListenerModelHandler() {
            @Override
            protected boolean isEffectivelyAdded() {
                return true;
            }
        };

        // Use reflection to inject the mocked statusListener and ensure inError = false
        Field slField = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        slField.setAccessible(true);
        slField.set(handler, statusListener);

        Field errorField = StatusListenerModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        errorField.setBoolean(handler, false);

        // ----- act -------------------------------------------------------------

        handler.postHandle(mic, model);

        // ----- assert ----------------------------------------------------------

        // Verify that the LifeCycle.start() method was invoked exactly once
        Mockito.verify(lifeCycle, Mockito.times(1)).start();

        // Verify that mic.peekObject() was called (implicitly by the method)
        Mockito.verify(mic, Mockito.times(1)).peekObject();

        // Verify that mic.popObject() was called because the object on the stack
        // matched the statusListener we pushed earlier
        Mockito.verify(mic, Mockito.times(1)).popObject();

        // No warning should have been added; we can check that addWarn was not called
        // by spying on the handler (addWarn is protected in the superclass, so we
        // use a spy to capture the call)
        StatusListenerModelHandler spyHandler = Mockito.spy(handler);
        // Re‑inject the same statusListener into the spy (necessary because spying
        // creates a new proxy instance)
        slField.set(spyHandler, statusListener);
        errorField.setBoolean(spyHandler, false);
        // Run the method again with a matching object on the stack
        spyHandler.postHandle(mic, model);
        // Verify that addWarn was never invoked
        Mockito.verify(spyHandler, Mockito.never()).addWarn(Mockito.anyString());
    }
}
