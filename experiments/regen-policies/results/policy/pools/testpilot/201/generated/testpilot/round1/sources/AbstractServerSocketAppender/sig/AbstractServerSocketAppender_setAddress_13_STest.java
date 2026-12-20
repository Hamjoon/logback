package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setAddress_13_STest {

    @Test
    public void testSetAddress() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods (like setAddress)
        // are executed while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 1) Normal (non‑null) address
        // -----------------------------------------------------------------
        String testAddress = "127.0.0.1";
        appender.setAddress(testAddress);

        // Use reflection to read the private 'address' field that setAddress should have stored.
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Object storedValue = addressField.get(appender);
        assertEquals("The address field should contain the value passed to setAddress()", testAddress, storedValue);

        // -----------------------------------------------------------------
        // 2) Null address – the field should be cleared
        // -----------------------------------------------------------------
        appender.setAddress(null);
        Object clearedValue = addressField.get(appender);
        assertNull("The address field should be null after calling setAddress(null)", clearedValue);
    }
}
