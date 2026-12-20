package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractComponentTracker#getMaxComponents()}.
 */
public class AbstractComponentTracker_getMaxComponents_10_STest {

    @Test
    public void testGetMaxComponents() {
        final String PROP_NAME = "logback.component.max";

        // Preserve any existing value so we can restore it after the test
        String original = System.getProperty(PROP_NAME);
        try {
            // -----------------------------------------------------------------
            // 1. Verify the default (no system property) is UNBOUNDED
            // -----------------------------------------------------------------
            System.clearProperty(PROP_NAME);
            AbstractComponentTracker defaultTracker = new AbstractComponentTracker() {
                @Override
                public void addComponent(Object component) {
                    // no‑op
                }

                @Override
                public void removeComponent(Object component) {
                    // no‑op
                }

                @Override
                public int getComponentCount() {
                    return 0;
                }

                @Override
                public boolean isComponentStale(Object component) {
                    // No components are ever stale in this test double
                    return false;
                }
            };
            assertEquals("When the system property is not set, the tracker should report UNBOUNDED",
                    AbstractComponentTracker.UNBOUNDED, defaultTracker.getMaxComponents());

            // -----------------------------------------------------------------
            // 2. Verify a concrete system property value is honoured
            // -----------------------------------------------------------------
            System.setProperty(PROP_NAME, "7");
            AbstractComponentTracker limitedTracker = new AbstractComponentTracker() {
                @Override
                public void addComponent(Object component) {
                    // no‑op
                }

                @Override
                public void removeComponent(Object component) {
                    // no‑op
                }

                @Override
                public int getComponentCount() {
                    return 0;
                }

                @Override
                public boolean isComponentStale(Object component) {
                    return false;
                }
            };
            assertEquals("When the system property is set, the tracker should return that value",
                    7, limitedTracker.getMaxComponents());
        } finally {
            // Restore the original property value (or clear it) to avoid side‑effects
            if (original != null) {
                System.setProperty(PROP_NAME, original);
            } else {
                System.clearProperty(PROP_NAME);
            }
        }
    }
}
