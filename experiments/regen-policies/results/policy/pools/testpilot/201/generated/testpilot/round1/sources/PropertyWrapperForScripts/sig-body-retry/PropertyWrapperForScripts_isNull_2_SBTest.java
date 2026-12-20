package ch.qos.logback.core.joran.conditional;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link PropertyWrapperForScripts#isNull(String)}.
 *
 * The original test failed with a {@code NullPointerException} because
 * {@code PropertyWrapperForScripts} delegates property look‑ups to an internal
 * {@code PropertyContainer} (field {@code pc1}) that is {@code null} when the
 * wrapper is created with the default constructor.  To make the wrapper usable
 * in a unit‑test we provide a concrete implementation that overrides
 * {@code getProperty(String)} and forwards the call to {@code System.getProperty}.
 * This eliminates the need for a real Logback context while preserving the
 * semantics of {@code isNull}.
 */
public class PropertyWrapperForScripts_isNull_2_SBTest {

    /**
     * A minimal concrete wrapper that resolves properties from the JVM system
     * properties.  It inherits the {@code isNull} implementation from
     * {@link PropertyWrapperForScripts} but bypasses the {@code pc1} delegation.
     */
    private static class TestablePropertyWrapper extends PropertyWrapperForScripts {
        @Override
        public String getProperty(String key) {
            // Directly delegate to the standard system properties.
            return System.getProperty(key);
        }
    }

    @Test
    public void testIsNull() {
        // Ensure the test keys are not present as system properties before the test starts
        System.clearProperty("sbtest.null.key");
        System.clearProperty("sbtest.notnull.key");

        // Use the testable wrapper that safely resolves properties
        PropertyWrapperForScripts wrapper = new TestablePropertyWrapper();

        // 1. When the property is absent, isNull should return true
        assertTrue("Property should be considered null when it is not defined",
                wrapper.isNull("sbtest.null.key"));

        // 2. Define a system property and verify that isNull returns false
        System.setProperty("sbtest.notnull.key", "someValue");
        try {
            assertFalse("Property should not be considered null when it is defined",
                    wrapper.isNull("sbtest.notnull.key"));
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty("sbtest.notnull.key");
        }
    }
}
