package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /**
         * The current Logback version defines an abstract {@code getPST()} method
         * that must be implemented.  For the purpose of this test a dummy
         * {@link OutputStream} is sufficient.
         */
        @Override
        protected OutputStream getPST() {
            // Return a dummy stream; the actual content is irrelevant for this test.
            return new ByteArrayOutputStream();
        }

        @Override
        public void start() {
            // No‑op for testing.
        }

        @Override
        public void stop() {
            // No‑op for testing.
        }
    }

    @Test
    public void testSetRemoteHost() throws Exception {
        // Arrange
        TestSocketAppender appender = new TestSocketAppender();
        String expectedHost = "logback.example.org";

        // Act
        appender.setRemoteHost(expectedHost);

        // Assert – use reflection to read the private field 'remoteHost'
        Field remoteHostField = AbstractSocketAppender.class.getDeclaredField("remoteHost");
        remoteHostField.setAccessible(true);
        String actualHost = (String) remoteHostField.get(appender);

        assertEquals(
                "The remoteHost field should be set to the value passed to setRemoteHost",
                expectedHost,
                actualHost);
    }
}
