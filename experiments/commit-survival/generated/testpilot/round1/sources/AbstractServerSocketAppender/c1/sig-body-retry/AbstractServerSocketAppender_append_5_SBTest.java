package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractServerSocketAppender_append_5_SBTest {

    /**
     * Tests the protected {@code append(E)} method of {@link AbstractServerSocketAppender}.
     * <p>
     * The test verifies three behaviours:
     * <ul>
     *   <li>When the supplied event is {@code null} the method returns without delegating
     *       to any collaborator.</li>
     *   <li>When the event is non‑null the method calls {@code postProcessEvent},
     *       transforms the event via the {@link PreSerializationTransformer},
     *       and finally offers the transformed (serializable) object to every
     *       {@link RemoteReceiverClient} visited by the {@code ServerRunner}.</li>
     *   <li>The {@code ClientVisitor} created inside {@code append} correctly forwards the
     *       transformed event to the client.</li>
     * </ul>
     * </p>
     */
    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // Mocks & test data
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        PreSerializationTransformer<Object> mockPst = mock(PreSerializationTransformer.class);
        ServerRunner mockRunner = mock(ServerRunner.class);
        RemoteReceiverClient mockClient = mock(RemoteReceiverClient.class);
        Object testEvent = new Object();
        Serializable transformed = "serialized-event";

        when(mockPst.transform(testEvent)).thenReturn(transformed);

        // -----------------------------------------------------------------
        // Concrete appender (minimal implementation) and injection of mocks
        // -----------------------------------------------------------------
        class TestAppender extends AbstractServerSocketAppender<Object> {
            @Override
            public String getName() { return "test"; }

            @Override
            public void start() {}

            @Override
            public void stop() {}

            // Abstract method introduced in newer Logback versions
            @Override
            protected PreSerializationTransformer<Object> getPST() {
                // The field 'pst' is set via reflection in the test, so we simply
                // return its current value.
                return this.pst;
            }
        }

        TestAppender appender = new TestAppender();

        // inject the mocked PST and runner via reflection (fields are protected in the
        // abstract class)
        java.lang.reflect.Field pstField = AbstractServerSocketAppender.class.getDeclaredField("pst");
        pstField.setAccessible(true);
        pstField.set(appender, mockPst);

        java.lang.reflect.Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, mockRunner);

        // Spy the appender to verify the protected postProcessEvent call
        TestAppender spyAppender = Mockito.spy(appender);

        // -----------------------------------------------------------------
        // 1) Null‑event case – should be a no‑op
        // -----------------------------------------------------------------
        spyAppender.append(null);

        // No interaction with PST, runner or postProcessEvent
        verify(mockPst, never()).transform(any());
        verify(mockRunner, never()).accept(any());
        verify(spyAppender, never()).postProcessEvent(any());

        // -----------------------------------------------------------------
        // 2) Normal event – verify the whole flow
        // -----------------------------------------------------------------
        spyAppender.append(testEvent);

        // postProcessEvent must have been called exactly once with the original event
        verify(spyAppender, times(1)).postProcessEvent(testEvent);

        // PST must have been used to transform the event
        verify(mockPst, times(1)).transform(testEvent);

        // Capture the ClientVisitor passed to the runner
        ArgumentCaptor<Object> visitorCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockRunner, times(1)).accept(visitorCaptor.capture());

        // Simulate the runner visiting a client
        Object capturedVisitor = visitorCaptor.getValue();

        // The visitor is an inner class that implements a method `visit(RemoteReceiverClient)`.
        // Use reflection to invoke it.
        Method visitMethod = capturedVisitor.getClass()
                .getMethod("visit", RemoteReceiverClient.class);
        visitMethod.invoke(capturedVisitor, mockClient);

        // The client must have received the transformed (serializable) event
        verify(mockClient, times(1)).offer(transformed);
    }
}
