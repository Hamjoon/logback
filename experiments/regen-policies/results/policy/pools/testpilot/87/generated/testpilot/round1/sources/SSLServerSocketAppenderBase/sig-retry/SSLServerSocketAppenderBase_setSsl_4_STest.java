package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 *
 * The original test tried to create a minimal concrete subclass of
 * {@link SSLServerSocketAppenderBase}, but the abstract method {@code getPST()}
 * (introduced in newer Logback versions) prevented compilation and the
 * protected fields were not directly accessible.  This fixed version uses the
 * real concrete implementation {@link SSLServerSocketAppender} and accesses the
 * relevant protected fields via reflection, keeping the test logic unchanged.
 */
public class SSLServerSocketAppenderBase_setSsl_4_STest {

    /**
     * Helper to read a protected field from an {@link SSLServerSocketAppenderBase}
     * instance using reflection.
     *
     * @param appender the appender instance
     * @param fieldName the name of the field to read
     * @return the field value (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static Object getField(SSLServerSocketAppenderBase<?> appender,
                                   String fieldName) throws Exception {
        Field f = SSLServerSocketAppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(appender);
    }

    @Test
    public void testSetSsl() throws Exception {
        // Use the concrete implementation provided by Logback.
        SSLServerSocketAppender<Object> appender = new SSLServerSocketAppender<>();

        // Initially there is no SSL configuration nor factory.
        assertNull("ServerSocketFactory should be null before setSsl()",
                getField(appender, "serverSocketFactory"));
        assertNull("SSL configuration should be null before setSsl()",
                getField(appender, "ssl"));

        // Set a non‑null SSLConfiguration and verify the factory is created.
        SSLConfiguration cfg = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(cfg);

        assertNotNull("ServerSocketFactory must be created when SSLConfiguration is set",
                getField(appender, "serverSocketFactory"));
        assertSame("SSLConfiguration stored in appender must be the one supplied",
                cfg, getField(appender, "ssl"));

        // Reset to null and verify the factory and configuration are cleared.
        appender.setSsl(null);

        assertNull("ServerSocketFactory must be cleared when SSLConfiguration is set to null",
                getField(appender, "serverSocketFactory"));
        assertNull("SSL configuration must be cleared when set to null",
                getField(appender, "ssl"));
    }
}
