package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ContextBase#toString()}.
 */
public class ContextBase_toString_24_STest {

    @Test
    public void testToString() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // The default toString() should never be null and should contain the class name
        String defaultString = context.toString();
        assertNotNull("toString() must not return null", defaultString);
        assertThat("Default toString() should contain the class name",
                defaultString, Matchers.containsString(ContextBase.class.getSimpleName()));

        // Set a specific name and verify that the name appears in the string representation
        String expectedName = "myTestContext";
        context.setName(expectedName);
        String namedString = context.toString();

        assertNotNull("toString() after setting name must not return null", namedString);
        assertThat("toString() should contain the context name after it is set",
                namedString, Matchers.containsString(expectedName));
        // Also still contain the class name
        assertThat("toString() should still contain the class name after name is set",
                namedString, Matchers.containsString(ContextBase.class.getSimpleName()));
    }
}
