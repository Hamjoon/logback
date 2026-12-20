package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link AbstractComponentTracker#getTimeout()}.
 *
 * <p>This test provides a minimal concrete implementation of the abstract
 * {@code AbstractComponentTracker} so that we can instantiate it and verify the
 * behaviour of {@code getTimeout()} both for the default timeout and for a
 * custom timeout supplied via a constructor.</p>
 */
public class AbstractComponentTracker_getTimeout_8_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * required for testing.
     *
     * <p>The implementation supplies no‑op bodies for the abstract component‑
     * handling methods and a trivial {@code isComponentStale} implementation.
     * It also exposes a constructor that allows the timeout to be set
     * explicitly.</p>
     */
    private static class ConcreteTracker extends AbstractComponentTracker {

        /** Default constructor – uses the timeout defined in {@link AbstractComponentTracker}. */
        public ConcreteTracker() {
            // nothing to do; the superclass initialises {@code timeout} with its default value
        }

        /** Constructor that allows a custom timeout value to be injected. */
        public ConcreteTracker(long timeout) {
            // {@code timeout} is a protected field in the superclass
            this.timeout = timeout;
        }

        @Override
        protected void addComponent(Object component) {
            // No‑op – not needed for this test
        }

        @Override
        protected void removeComponent(Object component) {
            // No‑op – not needed for this test
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we can simply say that a component is never stale.
            return false;
        }
    }

    @Test
    public void testGetTimeout() {
        // --------------------------------------------------------------------
        // 1. Verify the default timeout value.
        // --------------------------------------------------------------------
        ConcreteTracker defaultTracker = new ConcreteTracker();
        long defaultTimeout = defaultTracker.getTimeout();

        // The default timeout used by Logback is 60 000 ms (1 minute).  This value
        // is defined in Logback's source as CoreConstants.DEFAULT_TIMEOUT_MILLIS,
        // but that constant is not present in the version used for this kata.
        // Therefore we assert against the literal value that Logback uses.
        final long EXPECTED_DEFAULT_TIMEOUT = 60_000L;
        assertEquals("Default timeout should be 60 000 ms", EXPECTED_DEFAULT_TIMEOUT, defaultTimeout);

        // --------------------------------------------------------------------
        // 2. Verify that a custom timeout supplied via the constructor is returned.
        // --------------------------------------------------------------------
        long customTimeout = 9_876L;
        ConcreteTracker customTracker = new ConcreteTracker(customTimeout);
        assertEquals("Custom timeout should be returned unchanged", customTimeout, customTracker.getTimeout());
    }
}
