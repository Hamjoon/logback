package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that supplies the
     * abstract members required for the test.  The implementation does **not**
     * rely on any layout processing – it only initialises the {@link CyclicBufferTracker}
     * so that {@link SMTPAppenderBase#getCyclicBufferTracker()} can be exercised.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /** required abstract method – not used in this test */
        @Override
        protected String getSubject(String eventObject) {
            return "test-subject";
        }

        /** required abstract method – layout handling is irrelevant for the test */
        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String pattern) {
            // Returning {@code null} is acceptable because the test never triggers
            // any layout processing.  The {@code start()} implementation below
            // creates the {@link CyclicBufferTracker} directly, bypassing the
            // default layout initialisation.
            return null;
        }

        /** expose the protected {@code bufferSize} field for the test */
        public void setBufferSizePublic(int size) {
            this.bufferSize = size;
        }

        /** start the appender and initialise the cyclic buffer tracker */
        @Override
        public void start() {
            // Initialise the tracker with the (already configured) buffer size.
            this.cyclicBufferTracker = new CyclicBufferTracker<>(bufferSize);
            // Call the super implementation only to set the started flag.
            super.start();
        }
    }

    /**
     * Verify that {@link SMTPAppenderBase#getCyclicBufferTracker()} returns a properly
     * initialised {@link CyclicBufferTracker} after the appender is started and that
     * the tracker respects the configured buffer size.
     */
    @Test
    public void testGetCyclicBufferTracker() {
        // Create the concrete test appender
        TestSMTPAppender appender = new TestSMTPAppender();

        // Configure a small buffer size so we can easily verify the cyclic behaviour
        appender.setBufferSizePublic(2);

        // Start the appender – this creates the CyclicBufferTracker instance
        appender.start();

        // Retrieve the tracker via the method under test
        CyclicBufferTracker<String> tracker = appender.getCyclicBufferTracker();

        // Basic sanity checks
        assertNotNull("CyclicBufferTracker should not be null after start()", tracker);

        // Add three events; with a buffer size of 2 the first one should be discarded
        tracker.add("first");
        tracker.add("second");
        tracker.add("third");

        // Obtain a snapshot of the current buffer contents
        List<String> snapshot = tracker.getCopyOfBuffer();

        // The buffer should contain exactly the last two events
        assertEquals("Buffer should contain exactly 2 elements", 2, snapshot.size());
        assertTrue("Buffer should contain 'second'", snapshot.contains("second"));
        assertTrue("Buffer should contain 'third'", snapshot.contains("third"));
        // Ensure the oldest element ("first") has been evicted
        assertFalse("Buffer should not contain 'first'", snapshot.contains("first"));
    }
}
