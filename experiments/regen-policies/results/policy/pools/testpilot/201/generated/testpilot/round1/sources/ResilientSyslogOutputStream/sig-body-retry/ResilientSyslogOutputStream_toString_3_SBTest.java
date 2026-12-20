package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ResilientSyslogOutputStream with dummy host/port.
        // The actual host/port values are irrelevant for the toString test.
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream("localhost", 514);

        // Act: invoke toString()
        String actual = resilient.toString();

        // Assert: verify format and identity hash code
        String expectedPrefix = "ch.qos.logback.core.recovery.ResilientSyslogOutputStream@";
        assertTrue("toString should start with the expected prefix", actual.startsWith(expectedPrefix));

        // Extract the hash part and compare with System.identityHashCode
        String hashPart = actual.substring(expectedPrefix.length());
        try {
            int hashFromString = Integer.parseInt(hashPart);
            int actualHash = System.identityHashCode(resilient);
            assertEquals("Identity hash code in toString should match System.identityHashCode()", actualHash, hashFromString);
        } catch (NumberFormatException e) {
            fail("The hash part of toString is not a valid integer: " + hashPart);
        }
    }
}
