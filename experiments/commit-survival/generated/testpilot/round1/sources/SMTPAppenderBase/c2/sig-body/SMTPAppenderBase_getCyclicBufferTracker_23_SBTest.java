package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_SBTest {

    /**
     * Verify that {@link SMTPAppenderBase#getCyclicBufferTracker()} returns a properly
     * initialised {@link CyclicBufferTracker} after the appender is started and that
     * the tracker respects the configured buffer size.
     */
    @Test
    public void testGetCyclicBufferTracker() {
        // Create a minimal concrete implementation of the abstract SMTPAppenderBase
        SMTPAppenderBase<String> appender = new SMTPAppenderBase<String>() {
            @Override
            protected String getSubject(String eventObject) {
                // Simple subject – not used in this test
                return "test-subject";
            }

            // The default start() implementation in AppenderBase already calls
            // start() on the underlying components, which includes initialising
            // the CyclicBufferTracker. We just expose it via super.start().
            @Override
            public void start() {
                super.start();
            }
        };

        // Configure a small buffer size so we can easily verify the cyclic behaviour
        appender.setBufferSize(2);
        // Start the appender – this should create the CyclicBufferTracker instance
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
