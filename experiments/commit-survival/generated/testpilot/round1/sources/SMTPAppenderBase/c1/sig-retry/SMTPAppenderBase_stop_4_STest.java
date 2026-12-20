package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link SMTPAppenderBase#stop()} method.
 */
public class SMTPAppenderBase_stop_4_STest {

    /**
     * Verifies that {@code stop()} clears the internal cyclic buffer,
     * stops the attached {@link EventEvaluator}, and marks the appender as not started.
     */
    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a concrete SMTPAppenderBase instance and inject mocks
        // -----------------------------------------------------------------
        class TestSMTPAppender extends SMTPAppenderBase<Object> {
            @Override
            protected String getSubject(Object event) {
                return "subject";
            }

            @Override
            protected String getBody(Object event) {
                return "body";
            }

            /**
             * The abstract method required by {@link SMTPAppenderBase}.
             * For the purpose of this test we simply return a mock {@link Layout}.
             */
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = (Layout<Object>) mock(Layout.class);
                return mockLayout;
            }
        }

        TestSMTPAppender appender = new TestSMTPAppender();

        // mock evaluator – we only care that its stop() method is invoked
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);
        appender.setEvaluator(mockEvaluator);

        // mock layout – required for start() but its behaviour is irrelevant here
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // -----------------------------------------------------------------
        // Act – start the appender, add an event, then stop it
        // -----------------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // add a dummy event so the cyclic buffer contains something
        Object dummyEvent = new Object();
        appender.doAppend(dummyEvent);

        // Verify that the cyclic buffer actually holds the event (via reflection)
        Field bufferField = AppenderBase.class.getDeclaredField("cyclicBuffer");
        bufferField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Object> buffer = (CyclicBuffer<Object>) bufferField.get(appender);
        assertNotNull("CyclicBuffer should have been created", buffer);
        assertEquals("CyclicBuffer should contain one event before stop()", 1, buffer.length());

        // Now stop the appender
        appender.stop();

        // -----------------------------------------------------------------
        // Assert – evaluator stopped, buffer cleared, appender not started
        // -----------------------------------------------------------------
        // 1. Evaluator's stop() must have been called exactly once
        verify(mockEvaluator, times(1)).stop();

        // 2. The cyclic buffer must be cleared (length == 0)
        assertEquals("CyclicBuffer should be cleared after stop()", 0, buffer.length());

        // 3. The appender must report not started
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
