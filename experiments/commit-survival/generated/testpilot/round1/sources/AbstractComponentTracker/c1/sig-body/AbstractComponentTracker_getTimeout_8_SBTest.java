package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getTimeout_8_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * so that we can instantiate it for testing.
     */
    private static class ConcreteTracker extends AbstractComponentTracker {
        // default constructor – uses the default timeout defined in AbstractComponentTracker
        public ConcreteTracker() {
        }

        // constructor that allows us to set a custom timeout value
        public ConcreteTracker(long timeout) {
            // {@code timeout} is a protected field in AbstractComponentTracker
            this.timeout = timeout;
        }

        @Override
        protected void addComponent(Object component) {
            // no‑op for test purposes
        }

        @Override
        protected void removeComponent(Object component) {
            // no‑op for test purposes
        }
    }

    @Test
    public void testGetTimeout() {
        // Verify the default timeout value matches the constant defined by CoreConstants
        ConcreteTracker defaultTracker = new ConcreteTracker();
        long defaultTimeout = defaultTracker.getTimeout();
        assertEquals(CoreConstants.DEFAULT_TIMEOUT_MILLIS, defaultTimeout);

        // Verify that a custom timeout supplied via the constructor is returned correctly
        long customTimeout = 9876L;
        ConcreteTracker customTracker = new ConcreteTracker(customTimeout);
        assertEquals(customTimeout, customTracker.getTimeout());
    }
}
