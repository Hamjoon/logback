package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientSyslogOutputStream;
import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ResilientSyslogOutputStream_toString_3_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a mock SyslogOutputStream (the delegate) and the ResilientSyslogOutputStream under test
        SyslogOutputStream mockDelegate = Mockito.mock(SyslogOutputStream.class);
        ResilientSyslogOutputStream resilientStream = new ResilientSyslogOutputStream(mockDelegate);

        // Act: invoke toString()
        String actual = resilientStream.toString();

        // Assert: the string must match the format defined in the implementation
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        int expectedHash = System.identityHashCode(resilientStream);
        String expected = expectedPrefix + expectedHash;

        assertEquals("toString() should return the class identifier plus identity hash code", expected, actual);
    }
}
