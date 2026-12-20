package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractServerSocketAppender#setAddress(String)}.
 */
public class AbstractServerSocketAppender_setAddress_13_SBDTest {

    @Test
    public void testSetAddress() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the
        // concrete setAddress method while avoiding the need to implement all abstract members.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // First scenario: set a normal IPv4 address string.
        String ipv4 = "127.0.0.1";
        appender.setAddress(ipv4);

        // Verify that the protected field 'address' now holds the supplied value.
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        String storedAddress = (String) addressField.get(appender);
        assertEquals("The address field should contain the IPv4 string that was set", ipv4, storedAddress);

        // Second scenario: set a hostname.
        String hostname = "localhost";
        appender.setAddress(hostname);
        storedAddress = (String) addressField.get(appender);
        assertEquals("The address field should be updated to the new hostname", hostname, storedAddress);

        // Third scenario: set null – the field should simply become null.
        appender.setAddress(null);
        storedAddress = (String) addressField.get(appender);
        assertNull("The address field should be null after setting null", storedAddress);
    }
}
