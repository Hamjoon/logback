package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PostProcessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBTest {

    /**
     * Verifies that the {@code acceptConnectionTimeout} field is correctly updated
     * when {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)} is invoked.
     */
    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Arrange: create a minimal concrete subclass of the abstract class.
        class TestAppender extends AbstractSocketAppender<Object> {
            // AbstractSocketAppender defines a few abstract methods.  Only the
            // {@code getPST()} method is still abstract in recent Logback versions,
            // the others have concrete implementations, so we do not need to
            // override them here.
            @Override
            public PostProcessor<Object> getPST() {
                // No post‑processing is required for this test.
                return null;
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op – the test does not exercise actual logging.
            }
        }

        TestAppender appender = new TestAppender();

        // Act: set a specific timeout value.
        int expectedTimeout = 12345;
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Assert: the private field must contain the value we set.
        Field timeoutField = AbstractSocketAppender.class
                .getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);
        assertEquals("acceptConnectionTimeout should be set to the value passed to the setter",
                expectedTimeout, actualTimeout);
    }
}
