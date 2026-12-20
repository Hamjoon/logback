package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#getAddress()}.
 */
public class AbstractServerSocketAppender_getAddress_12_SBDTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} used for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        // The abstract class also declares setters for remote host / port,
        // but they are not needed for this particular test.
        @Override
        public void setRemoteHost(String remoteHost) {
            // no‑op for test
        }

        @Override
        public void setPort(int port) {
            // no‑op for test
        }

        // AbstractServerSocketAppender declares an abstract getPST() method.
        // For the purpose of this test we can simply return null.
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testGetAddress() throws Exception {
        // Arrange: create a concrete instance and inject a known address value.
        TestAppender appender = new TestAppender();

        // The 'address' field is declared in AbstractServerSocketAppender.
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        String expectedAddress = "127.0.0.1:1234";
        addressField.set(appender, expectedAddress);

        // Act: retrieve the address via the public getter.
        String actualAddress = appender.getAddress();

        // Assert: the getter returns the value we injected.
        assertEquals("The address returned by getAddress() should match the injected value.",
                     expectedAddress, actualAddress);
    }
}
