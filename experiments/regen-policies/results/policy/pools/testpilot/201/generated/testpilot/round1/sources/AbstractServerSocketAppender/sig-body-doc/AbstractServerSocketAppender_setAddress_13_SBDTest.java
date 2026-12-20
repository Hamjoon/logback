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
        // Create a partial mock that calls real methods (so the protected field is really set)
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // 1. Normal address
        String host = "192.168.1.100";
        appender.setAddress(host);

        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        String actual = (String) addressField.get(appender);
        assertEquals("The address field should contain the value passed to setAddress()", host, actual);

        // 2. Null address – should simply store null without throwing
        appender.setAddress(null);
        String actualNull = (String) addressField.get(appender);
        assertNull("The address field should be null after setting a null value", actualNull);
    }
}
