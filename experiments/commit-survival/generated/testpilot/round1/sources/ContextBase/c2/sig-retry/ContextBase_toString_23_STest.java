package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ContextBase_toString_23_STest {

    @Test
    public void testToString() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // The default toString should be null because the name is not set yet
        String defaultString = context.toString();
        assertNull("Default toString should be null when name is not set", defaultString);

        // Set a name and verify that the toString representation reflects it
        String testName = "TestContext";
        context.setName(testName);
        String namedString = context.toString();

        // The new string should contain the assigned name
        assertNotNull("toString should not be null after setting a name", namedString);
        assertThat(namedString, Matchers.containsString(testName));

        // The representation should have changed after setting the name
        assertNotEquals("toString should change after setting a name", defaultString, namedString);
    }
}
