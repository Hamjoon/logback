package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setAddress_13_STest {

    @Test
    public void testSetAddress() throws Exception {
        // Create a mock that calls real methods for concrete logic (setAddress is concrete)
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // ---- case 1: host and port ----
        appender.setAddress("myhost:1234");

        assertEquals("myhost:1234", getField(appender, "address"));
        assertEquals("myhost", getRemoteHost(appender));
        assertEquals(1234, (int) getField(appender, "port"));

        // ---- case 2: only host (no port) ----
        appender.setAddress("anotherhost");

        assertEquals("anotherhost", getField(appender, "address"));
        assertEquals("anotherhost", getRemoteHost(appender));
        // When no port is supplied the implementation resets the port to 0
        assertEquals(0, (int) getField(appender, "port"));
    }

    /**
     * Reads a (possibly private) field from {@link AbstractServerSocketAppender}.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(AbstractServerSocketAppender<?> instance, String fieldName) throws Exception {
        Field f = AbstractServerSocketAppender.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(instance);
    }

    /**
     * Retrieves the remote host value.  In older Logback versions the field is called
     * {@code remoteHost}; in newer versions it was renamed to {@code host}.  This helper
     * abstracts over that change.
     */
    private static String getRemoteHost(AbstractServerSocketAppender<?> instance) throws Exception {
        try {
            // try the original name first
            return getField(instance, "remoteHost");
        } catch (NoSuchFieldException e) {
            // fallback to the newer name
            return getField(instance, "host");
        }
    }
}
