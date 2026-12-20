package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SDTest {

    /**
     * Concrete subclass of AsyncAppenderBase that simply forwards the protected
     * {@code isDiscardable} method via a public wrapper so it can be exercised
     * from the test.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need the class to be concrete
        }

        /** Expose the protected method for testing. */
        public boolean isDiscardablePublic(Object event) {
            // Call the (potentially overridden) protected method, not the super implementation.
            return isDiscardable(event);
        }
    }

    /**
     * Subclass that overrides {@code isDiscardable} to return {@code true},
     * allowing us to verify that the base implementation really returns {@code false}
     * and that overriding works as expected.
     */
    private static class OverridingAsyncAppender extends TestAsyncAppender {
        @Override
        protected boolean isDiscardable(Object eventObject) {
            return true;
        }
    }

    @Test
    public void testIsDiscardable() {
        Object dummyEvent = new Object();

        // Base implementation should always return false
        TestAsyncAppender baseAppender = new TestAsyncAppender();
        assertFalse("Base AsyncAppenderBase should not discard events",
                baseAppender.isDiscardablePublic(dummyEvent));

        // Overridden implementation should return true (sanity check)
        OverridingAsyncAppender overridingAppender = new OverridingAsyncAppender();
        assertTrue("Overridden isDiscardable should return true",
                overridingAppender.isDiscardablePublic(dummyEvent));
    }
}
