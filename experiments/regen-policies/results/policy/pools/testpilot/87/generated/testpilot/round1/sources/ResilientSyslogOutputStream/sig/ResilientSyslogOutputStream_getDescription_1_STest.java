package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ResilientSyslogOutputStream#getDescription()}.
 */
public class ResilientSyslogOutputStream_getDescription_1_STest {

    @Test
    public void testGetDescription() throws Exception {
        // Create a real instance (the constructor arguments are not important for this test)
        ResilientSyslogOutputStream resilient =
                new ResilientSyslogOutputStream("localhost", 514, 0, 0);

        // Mock the underlying SyslogOutputStream and stub its getDescription()
        SyslogOutputStream mockDelegate = Mockito.mock(SyslogOutputStream.class);
        Mockito.when(mockDelegate.getDescription()).thenReturn("mockDescription");

        // Inject the mock into the resilient instance via reflection
        Field delegateField = ResilientSyslogOutputStream.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(resilient, mockDelegate);

        // Exercise the method under test
        String description = resilient.getDescription();

        // Verify that the description is delegated correctly
        assertEquals("mockDescription", description);
    }
}
