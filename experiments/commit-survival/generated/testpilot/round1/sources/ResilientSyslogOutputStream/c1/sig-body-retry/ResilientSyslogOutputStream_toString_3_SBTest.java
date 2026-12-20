package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create the ResilientSyslogOutputStream with a valid host and port
        ResilientSyslogOutputStream resilientStream = new ResilientSyslogOutputStream("localhost", 514);

        // Act: invoke toString()
        String actual = resilientStream.toString();

        // Assert: the string must match the format defined in the implementation
        String expectedPrefix = "ch.qos.logback.core.recovery.ResilientSyslogOutputStream@";
        int expectedHash = System.identityHashCode(resilientStream);
        String expected = expectedPrefix + expectedHash;

        assertEquals("toString() should return the class identifier plus identity hash code",
                     expected, actual);
    }
}
