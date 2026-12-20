package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SDTest {

    /**
     * Minimal concrete subclass that simply exposes the protected {@code isDiscardable}
     * method for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        // No special behaviour – just expose the protected method.
        boolean isDiscardablePublic(Object event) {
            return super.isDiscardable(event);
        }

        // AsyncAppenderBase is abstract only because it expects a concrete
        // implementation of {@code start} / {@code stop} from its super‑classes.
        // The default implementations are sufficient for this test, so we do not
        // override them.
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Any object can be used as the event; the base implementation should
        // always return false regardless of the event content.
        Object dummyEvent = new Object();

        assertFalse("Base AsyncAppenderBase should never consider an event discardable",
                appender.isDiscardablePublic(dummyEvent));
    }
}
