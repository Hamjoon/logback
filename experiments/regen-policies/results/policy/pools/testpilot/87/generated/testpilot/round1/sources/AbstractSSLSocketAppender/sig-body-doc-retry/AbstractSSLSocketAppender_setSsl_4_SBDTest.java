package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;

/**
 * Tests for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_SBDTest {

    /**
     * Concrete subclass of {@link AbstractSSLSocketAppender} that exposes the
     * protected {@code ssl} field via reflection for verification.
     *
     * The only abstract method that must be implemented from the superclass
     * hierarchy is {@code getPST()}, which is not used by this test, so we
     * simply return {@code null}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected PatternLayoutEncoder getPST() {
            // Not needed for the current test – return a dummy value.
            return null;
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);

        // Act – set a non‑null SSL configuration
        appender.setSsl(mockConfig);

        // Assert – the private field "ssl" must now reference the mockConfig
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object fieldValue = sslField.get(appender);
        assertSame("The ssl field should be set to the provided configuration", mockConfig, fieldValue);

        // Act – set a null SSL configuration (clearing it)
        appender.setSsl(null);

        // Assert – the field should now be null
        Object clearedValue = sslField.get(appender);
        assertNull("The ssl field should be cleared when setSsl(null) is called", clearedValue);
    }
}
