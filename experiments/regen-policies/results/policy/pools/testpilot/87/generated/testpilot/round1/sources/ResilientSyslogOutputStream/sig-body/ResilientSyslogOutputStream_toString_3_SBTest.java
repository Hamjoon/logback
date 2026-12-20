package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ResilientSyslogOutputStream#toString()}.
 */
public class ResilientSyslogOutputStream_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock SyslogOutputStream (the delegate) and the object under test.
        SyslogOutputStream mockDelegate = Mockito.mock(SyslogOutputStream.class);
        ResilientSyslogOutputStream resilientStream = new ResilientSyslogOutputStream(mockDelegate);

        // Act: obtain the string representation.
        String actual = resilientStream.toString();

        // Build the expected string using the same identity hash code logic as the implementation.
        String expected = "c.q.l.c.recovery.ResilientSyslogOutputStream@" + System.identityHashCode(resilientStream);

        // Assert: the string matches exactly the expected format.
        assertEquals("toString() should return the class identifier plus identity hash code", expected, actual);

        // Additionally, verify the format with a regular expression for extra safety.
        assertThat("toString() format", actual, Matchers.matchesPattern("^c\\.q\\.l\\.c\\.recovery\\.ResilientSyslogOutputStream@\\d+$"));
    }
}
