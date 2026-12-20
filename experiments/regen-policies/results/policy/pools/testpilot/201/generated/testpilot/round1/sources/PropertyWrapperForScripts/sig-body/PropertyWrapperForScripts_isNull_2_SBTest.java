package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.conditional.PropertyWrapperForScripts;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyWrapperForScripts_isNull_2_SBTest {

    @Test
    public void testIsNull() {
        // Ensure the test keys are not present as system properties before the test starts
        System.clearProperty("sbtest.null.key");
        System.clearProperty("sbtest.notnull.key");

        // Create the wrapper instance (uses default constructor, local and context are null)
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();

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
