package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ResilientSyslogOutputStream#getDescription()}.
 */
public class ResilientSyslogOutputStream_getDescription_1_STest {

    @Test
    public void testGetDescription() throws Exception {
        // The ResilientSyslogOutputStream constructor only needs host and port.
        ResilientSyslogOutputStream resilient =
                new ResilientSyslogOutputStream("localhost", 514);

        // Create a concrete SyslogOutputStream that returns a known description.
        SyslogOutputStream fakeDelegate = new SyslogOutputStream("localhost", 514) {
            @Override
            public String getDescription() {
                return "mockDescription";
            }
        };

        // Inject the fake delegate into the resilient instance via reflection.
        Field delegateField = ResilientSyslogOutputStream.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(resilient, fakeDelegate);

        // Exercise the method under test.
        String description = resilient.getDescription();

        // Verify that the description is delegated correctly.
        assertEquals("mockDescription", description);
    }
}
