package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getCyclicBufferTracker_23_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it in the test. The {@code sendBuffer} method is not used for
     * this test, therefore it can be left empty.  The abstract
     * {@code makeNewToPatternLayout} method is also implemented with a very
     * simple {@link Layout} that just returns {@code toString()} of the event.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // no‑op for testing
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // a tiny layout implementation sufficient for the test
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return event == null ? "" : event.toString();
                }

                @Override
                public void start() {
                    // nothing to start
                }

                @Override
                public void stop() {
                    // nothing to stop
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }
    }

    @Test
    public void testGetCyclicBufferTracker() throws Exception {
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

        // The current version of SMTPAppenderBase does not expose a public
        // setBufferSize(int) method, so we set the protected field via reflection.
        Field bufferSizeField = SMTPAppenderBase.class.getDeclaredField("bufferSize");
        bufferSizeField.setAccessible(true);
        bufferSizeField.setInt(customAppender, customSize);

        CyclicBufferTracker<Object> customTracker = customAppender.getCyclicBufferTracker();
        assertNotNull("Tracker should be created for custom configuration", customTracker);

        // the tracker must honour the buffer size that was set before its creation
        assertEquals("Tracker should reflect the configured bufferSize",
                customSize, customTracker.getBufferSize());
    }
}
