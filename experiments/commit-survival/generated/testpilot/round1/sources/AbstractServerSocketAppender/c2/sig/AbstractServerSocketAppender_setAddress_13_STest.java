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
        assertEquals("myhost", getField(appender, "remoteHost"));
        assertEquals(1234, (int) getField(appender, "port"));

        // ---- case 2: only host (no port) ----
        appender.setAddress("anotherhost");

        assertEquals("anotherhost", getField(appender, "address"));
        assertEquals("anotherhost", getField(appender, "remoteHost"));
        // When no port is supplied the implementation resets the port to 0
        assertEquals(0, (int) getField(appender, "port"));
    }

    /**
     * Utility to read a (possibly private) field from {@link AbstractServerSocketAppender}.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(AbstractServerSocketAppender<?> instance, String fieldName) throws Exception {
        Field f = AbstractServerSocketAppender.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(instance);
    }
}
