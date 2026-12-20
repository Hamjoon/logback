package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests for {@link AbstractSocketAppender#setReconnectionDelay(Duration)}.
 */
public class AbstractSocketAppender_setReconnectionDelay_11_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * so that we can instantiate it for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected OutputStream getOutputStream() {
            // No real socket is opened – just return a dummy stream.
            return new ByteArrayOutputStream();
        }

        @Override
        public String getName() {
            return "test-socket-appender";
        }

        /**
         * {@link AbstractSocketAppender} declares this method as abstract.
         * For the purpose of the test we can return any non‑null string.
         */
        @Override
        protected String getPST() {
            return "test-protocol";
        }
    }

    @Test
    public void testSetReconnectionDelay() throws Exception {
        // Arrange
        TestSocketAppender appender = new TestSocketAppender();
        Duration delay = new Duration(5_000L); // 5 seconds

        // Act
        appender.setReconnectionDelay(delay);

        // Assert – use reflection to read the private field
        Field reconDelayField = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        reconDelayField.setAccessible(true);
        Duration storedDelay = (Duration) reconDelayField.get(appender);

        // The stored instance should be the same one we passed in
        assertThat(storedDelay, sameInstance(delay));
    }
}
