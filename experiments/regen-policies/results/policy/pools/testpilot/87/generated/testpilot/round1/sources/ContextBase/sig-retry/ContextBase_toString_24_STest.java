package ch.qos.logback.core;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ContextBase#toString()}.
 *
 * <p>
 * In {@code ContextBase} the {@code toString()} implementation simply returns the
 * context name (which may be {@code null} if no name has been set).  The original
 * test assumed that a non‑null string containing the class name would be returned,
 * which is not the case and caused the failure.  The test is now aligned with the
 * actual contract:
 * <ul>
 *   <li>When no name is set, {@code toString()} may return {@code null}.</li>
 *   <li>After a name is set, {@code toString()} must return a non‑null string that
 *       contains the configured name.</li>
 * </ul>
 * </p>
 */
public class ContextBase_toString_24_STest {

    @Test
    public void testToStringWhenNameIsNotSet() {
        // Create a fresh ContextBase instance without setting a name
        ContextBase context = new ContextBase();

        // The default toString() may be null because the name is not set
        String defaultString = context.toString();
        assertNull("toString() should be null when the context name is not set", defaultString);
    }

    @Test
    public void testToStringAfterSettingName() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Set a specific name and verify that the name appears in the string representation
        String expectedName = "myTestContext";
        context.setName(expectedName);

        String namedString = context.toString();

        assertNotNull("toString() after setting name must not return null", namedString);
        assertThat("toString() should contain the context name after it is set",
                namedString, Matchers.containsString(expectedName));
    }

    @Test
    public void testToStringAfterClearingName() {
        // Create a fresh ContextBase instance and set a name first
        ContextBase context = new ContextBase();
        context.setName("tempName");

        // Clear the name
        context.setName(null);

        // Now toString() should return null again
        String clearedString = context.toString();
        assertNull("toString() should be null after the context name is cleared", clearedString);
    }
}
