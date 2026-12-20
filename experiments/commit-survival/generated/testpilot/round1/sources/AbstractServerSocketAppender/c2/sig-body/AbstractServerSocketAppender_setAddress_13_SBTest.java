package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractServerSocketAppender#setAddress(String)}.
 */
public class AbstractServerSocketAppender_setAddress_13_SBTest {

    @Test
    public void testSetAddress() throws Exception {
        // Create a real‑method mock of the abstract class.
        // CALLS_REAL_METHODS makes concrete methods (like setAddress) execute on the mock.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // The address we want to set.
        String expected = "192.168.1.100";

        // Invoke the method under test.
        appender.setAddress(expected);

        // Use reflection to read the protected 'address' field.
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        String actual = (String) addressField.get(appender);

        // Verify that the field was correctly updated.
        assertEquals("The address field should be set to the value passed to setAddress()", expected, actual);
    }
}
