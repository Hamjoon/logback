package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ResilientSyslogOutputStream#getDescription()}.
 */
public class ResilientSyslogOutputStream_getDescription_1_STest {

    @Test
    public void testGetDescription() {
        // Arrange: create a mock SyslogOutputStream that returns a known description.
        SyslogOutputStream mockDelegate = Mockito.mock(SyslogOutputStream.class);
        Mockito.when(mockDelegate.getDescription()).thenReturn("delegateDesc");

        // Act: create the ResilientSyslogOutputStream wrapping the mock and obtain its description.
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(mockDelegate);
        String description = resilient.getDescription();

        // Assert: the description should incorporate the delegate's description
        // and be prefixed with the class name as defined by the implementation.
        String expected = "ResilientSyslogOutputStream(delegateDesc)";
        assertEquals("Description should combine class name and delegate description",
                     expected, description);
    }
}
