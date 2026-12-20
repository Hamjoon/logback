package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ResilientSyslogOutputStream#toString()}.
 */
public class ResilientSyslogOutputStream_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create the object under test using the public constructor.
        // The constructor expects a host name and a port number.
        ResilientSyslogOutputStream resilientStream = new ResilientSyslogOutputStream("localhost", 514);

        // Act: obtain the string representation.
        String actual = resilientStream.toString();

        // Build the expected string using the same identity hash code logic as the implementation.
        String expected = "c.q.l.c.recovery.ResilientSyslogOutputStream@" + System.identityHashCode(resilientStream);

        // Assert: the string matches exactly the expected format.
        assertEquals("toString() should return the class identifier plus identity hash code", expected, actual);

        // Additionally, verify the format with a regular expression for extra safety.
        assertThat("toString() format", actual,
                Matchers.matchesPattern("^c\\.q\\.l\\.c\\.recovery\\.ResilientSyslogOutputStream@\\d+$"));
    }
}
