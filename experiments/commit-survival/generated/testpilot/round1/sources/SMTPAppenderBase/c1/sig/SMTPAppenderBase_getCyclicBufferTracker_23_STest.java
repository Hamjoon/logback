package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it in the test. The {@code sendBuffer} method is not used for
     * this test, therefore it can be left empty.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op for testing
        }
    }

    @Test
    public void testGetCyclicBufferTracker() {
        // ----- default configuration -------------------------------------------------
        TestSMTPAppender defaultAppender = new TestSMTPAppender();
        // first call creates the tracker
        CyclicBufferTracker<Object> defaultTracker1 = defaultAppender.getCyclicBufferTracker();
        assertNotNull("Tracker should be created on first call", defaultTracker1);
        // second call must return the same instance (no re‑creation)
        CyclicBufferTracker<Object> defaultTracker2 = defaultAppender.getCyclicBufferTracker();
        assertSame("Subsequent calls must return the same tracker instance",
                defaultTracker1, defaultTracker2);

        // ----- custom buffer size ----------------------------------------------------
        TestSMTPAppender customAppender = new TestSMTPAppender();
        int customSize = 7;
        customAppender.setBufferSize(customSize);
        CyclicBufferTracker<Object> customTracker = customAppender.getCyclicBufferTracker();
        assertNotNull("Tracker should be created for custom configuration", customTracker);
        // the tracker must honour the buffer size that was set before its creation
        assertEquals("Tracker should reflect the configured bufferSize",
                customSize, customTracker.getBufferSize());
    }
}
