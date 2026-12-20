package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#getAppender(String)}.
 */
public class AsyncAppenderBase_getAppender_19_STest {

    @Test
    public void testGetAppender() {
        // Create a concrete instance of the abstract AsyncAppenderBase
        AsyncAppenderBase<String> asyncAppender = new AsyncAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op for the purpose of this test
            }
        };

        // Use real AppenderBase implementations instead of mocks
        AppenderBase<String> firstAppender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op
            }
        };
        firstAppender.setName("first");
        firstAppender.start();

        AppenderBase<String> secondAppender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op
            }
        };
        secondAppender.setName("second");
        secondAppender.start();

        // Attach the appenders to the async appender
        asyncAppender.addAppender(firstAppender);
        asyncAppender.addAppender(secondAppender);

        // Verify that getAppender returns the correct instance for a known name
        assertSame("Should return the first appender", firstAppender,
                asyncAppender.getAppender("first"));
        assertSame("Should return the second appender", secondAppender,
                asyncAppender.getAppender("second"));

        // Verify that an unknown name yields null
        assertNull("Unknown name must return null", asyncAppender.getAppender("unknown"));
    }
}
