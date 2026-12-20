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
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code postHandle} method of {@link StatusListenerModelHandler}.
 * The test verifies that when the handler is not in error state, the
 * {@link LifeCycle} start method is invoked, the object on the
 * {@link ModelInterpretationContext} stack is the same as the status listener,
 * and the object is correctly popped without emitting a warning.
 */
public class StatusListenerModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the ModelInterpretationContext (mic) – only peekObject and popObject
        // are used by the method under test.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class); // not used, but required by signature

        // Create a mock StatusListener that also implements LifeCycle.
        StatusListener listenerMock = Mockito.mock(StatusListener.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));
        LifeCycle lifeCycleMock = (LifeCycle) listenerMock; // safe cast because of extra interface

        // mic.peekObject() should return the same listener instance.
        Mockito.when(mic.peekObject()).thenReturn(listenerMock);

        // Mock a Context required by the superclass constructor.
        Context contextMock = Mockito.mock(Context.class);

        // -----------------------------------------------------------------
        // Create a concrete handler that exposes the needed protected fields
        // and overrides behaviour that would otherwise depend on external state.
        // -----------------------------------------------------------------
        class TestHandler extends StatusListenerModelHandler {
            // capture warnings emitted via addWarn
            final List<String> warnings = new ArrayList<>();

            TestHandler(Context ctx, StatusListener sl) {
                // invoke the superclass constructor that expects a Context
                super(ctx);
                // the superclass fields are protected, so we can assign them directly
                this.statusListener = sl;
                this.inError = false; // ensure we are not in error state
            }

            // The original class does not declare this method, so we do not annotate with @Override.
            protected boolean isEffectivelyAdded() {
                // For the purpose of this test we force the handler to think the
                // listener has been added.
                return true;
            }

            @Override
            public void addWarn(String msg) {
                warnings.add(msg);
            }
        }

        TestHandler handler = new TestHandler(contextMock, listenerMock);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.postHandle(mic, model);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // 1. LifeCycle.start() must have been called exactly once.
        Mockito.verify(lifeCycleMock, Mockito.times(1)).start();

        // 2. mic.popObject() must have been called because the object on the stack
        //    matched the status listener.
        Mockito.verify(mic, Mockito.times(1)).popObject();

        // 3. No warning should have been recorded.
        assertTrue("No warnings should be emitted", handler.warnings.isEmpty());
    }
}
