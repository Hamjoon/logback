package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code append(E)} method of {@link SMTPAppenderBase}.
 * The test verifies that:
 * <ul>
 *   <li>Events are added to the cyclic buffer only when the evaluator returns {@code true}.</li>
 *   <li>When the buffer becomes full, {@code sendBuffer()} is invoked exactly once.</li>
 *   <li>Events rejected by the evaluator do not trigger a send.</li>
 * </ul>
 */
public class SMTPAppenderBase_append_2_SDTest {

    /**
     * Concrete subclass that records how many times {@code sendBuffer()} is called.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {
        private int sendCount = 0;

        @Override
        protected void sendBuffer() {
            sendCount++;
        }

        /**
         * The abstract method required by {@link SMTPAppenderBase}.
         * For the purpose of this test a {@code null} layout is sufficient.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        int getSendCount() {
            return sendCount;
        }

        /** Helper to expose buffer‑size configuration for the test. */
        public void setBufferSize(int size) {
            // {@code bufferSize} is a protected field in the base class.
            this.bufferSize = size;
        }
    }

    @Test
    public void testAppend() {
        // -----------------------------------------------------------------
        // Arrange – create a mock evaluator that returns true for the first
        // two events and false for the third.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);
        Object ev1 = new Object();
        Object ev2 = new Object();
        Object ev3 = new Object();

        Mockito.when(evaluator.evaluate(ev1)).thenReturn(true);
        Mockito.when(evaluator.evaluate(ev2)).thenReturn(true);
        Mockito.when(evaluator.evaluate(ev3)).thenReturn(false);

        // -----------------------------------------------------------------
        // Arrange – instantiate the test appender, configure it and start it.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setEvaluator(evaluator);
        appender.setBufferSize(2);          // small buffer to trigger send quickly
        appender.start();                  // creates the internal CyclicBuffer

        // -----------------------------------------------------------------
        // Act & Assert – first event: buffer not full, no send yet.
        // -----------------------------------------------------------------
        appender.append(ev1);
        assertEquals("sendBuffer should not have been called after first event",
                0, appender.getSendCount());

        // -----------------------------------------------------------------
        // Act & Assert – second event: buffer becomes full, sendBuffer invoked.
        // -----------------------------------------------------------------
        appender.append(ev2);
        assertEquals("sendBuffer should be called once when buffer fills",
                1, appender.getSendCount());

        // -----------------------------------------------------------------
        // Act & Assert – third event is rejected by evaluator; no additional send.
        // -----------------------------------------------------------------
        appender.append(ev3);
        assertEquals("sendBuffer should not be called for events rejected by evaluator",
                1, appender.getSendCount());

        // Clean up
        appender.stop();
    }
}
