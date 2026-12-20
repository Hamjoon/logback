package ch.qos.logback.core.joran.conditional;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link PropertyWrapperForScripts#isNull(String)}.
 */
public class PropertyWrapperForScripts_isNull_2_STest {

    /**
     * A concrete subclass that supplies deterministic values for {@code getProperty(String)}.
     * This allows us to test {@code isNull(String)} without relying on any external state.
     */
    private static class TestWrapper extends PropertyWrapperForScripts {
        @Override
        protected String getProperty(String key) {
            switch (key) {
                case "missingKey":
                    return null;          // simulate a missing property
                case "emptyKey":
                    return "";            // simulate an empty property
                case "presentKey":
                    return "someValue";   // simulate a non‑empty property
                default:
                    return null;
            }
        }
    }

    @Test
    public void testIsNull() {
        PropertyWrapperForScripts wrapper = new TestWrapper();

        // null and empty strings should be considered “null” by the API
        assertTrue("Expected null key to be reported as null", wrapper.isNull("missingKey"));
        assertTrue("Expected empty string to be reported as null", wrapper.isNull("emptyKey"));

        // any non‑empty value must not be reported as null
        assertFalse("Expected non‑empty value to be reported as not null", wrapper.isNull("presentKey"));
    }
}
