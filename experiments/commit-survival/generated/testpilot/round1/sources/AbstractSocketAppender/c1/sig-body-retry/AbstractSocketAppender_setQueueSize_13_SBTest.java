package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {

        // The original abstract class in this version also declares an abstract
        // method named {@code getPST()}.  We provide a trivial implementation
        // that returns {@code null} because the test does not depend on its
        // behaviour.
        public Object getPST() {
            return null;
        }

        // The following methods are required by {@link AbstractSocketAppender},
        // but they are not abstract in this particular version.  They are kept
        // without the {@code @Override} annotation to avoid compilation errors
        // when the method signatures differ (e.g., additional throws clauses).
        public String getRemoteHost() {
            return "localhost";
        }

        public int getPort() {
            return 0;
        }

        public InetAddress getRemoteAddress() {
            return null;
        }

        public int getRemotePort() {
            return 0;
        }

        // The {@code append} method is abstract in {@link AppenderBase}, so we
        // must implement it.  No‑op implementation is sufficient for the queue‑size
        // tests.
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the queueSize behaviour.
        }
    }

    @Test
    public void testSetQueueSize() {
        DummySocketAppender appender = new DummySocketAppender();

        // initial value should be the default (usually 0)
        int defaultSize = appender.getQueueSize();
        assertThat(defaultSize, org.hamcrest.Matchers.greaterThanOrEqualTo(0));

        // set a positive queue size and verify
        appender.setQueueSize(42);
        assertEquals(42, appender.getQueueSize());

        // change to another value (including zero) and verify again
        appender.setQueueSize(0);
        assertEquals(0, appender.getQueueSize());

        // set a large value to ensure the setter does not impose hidden limits
        appender.setQueueSize(10_000);
        assertEquals(10_000, appender.getQueueSize());
    }
}
