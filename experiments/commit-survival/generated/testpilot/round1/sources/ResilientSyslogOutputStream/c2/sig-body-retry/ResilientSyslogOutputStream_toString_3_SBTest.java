package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a ResilientSyslogOutputStream using the public constructor.
        // The constructor expects a host name and a port. Using localhost and a typical
        // syslog port (514) does not attempt any network I/O that would affect the test.
        ResilientSyslogOutputStream resilientStream =
                new ResilientSyslogOutputStream("localhost", 514);

        // Act: invoke toString()
        String actual = resilientStream.toString();

        // Assert: the string must match the default Object.toString() format
        // i.e. fully‑qualified class name + '@' + hex representation of the identity hash code.
        String expected = resilientStream.getClass().getName()
                + "@"
                + Integer.toHexString(System.identityHashCode(resilientStream));

        assertEquals("toString() should return the class identifier plus identity hash code",
                expected, actual);
    }
}
