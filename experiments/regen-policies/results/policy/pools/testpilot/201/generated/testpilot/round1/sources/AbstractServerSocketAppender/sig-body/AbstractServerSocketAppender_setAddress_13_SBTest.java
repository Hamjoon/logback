package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#setAddress(String)}.
 */
public class AbstractServerSocketAppender_setAddress_13_SBTest {

    @Test
    public void testSetAddress() throws Exception {
        // Create a real‑method mock of the abstract class so that the concrete
        // implementation of setAddress is executed while we avoid having to
        // implement all abstract members.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // The address we want to set.
        String expected = "192.168.1.100";

        // Invoke the method under test.
        appender.setAddress(expected);

        // Use reflection to read the (protected) field that stores the address.
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Object actual = addressField.get(appender);

        // Verify that the field now contains the value we passed.
        assertEquals("The address field should be set to the supplied value", expected, actual);
    }
}
