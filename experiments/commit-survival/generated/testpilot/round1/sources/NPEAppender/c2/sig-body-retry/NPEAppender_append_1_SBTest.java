package ch.qos.logback.core.testUtil;

import org.junit.Test;

/**
 * Test class for {@link NPEAppender#append(Object)}.
 * The {@code append} method is overridden to always throw a {@link NullPointerException},
 * so invoking {@code append} must result in that exception.
 */
public class NPEAppender_append_1_SBTest {

    @Test(expected = NullPointerException.class)
    public void testAppend() {
        // Create an instance of the NPEAppender for a generic type (e.g., String)
        NPEAppender<String> appender = new NPEAppender<>();
        // The appender must be started before calling append, as per AppenderBase contract
        appender.start();
        // Directly invoke the overridden append method which throws NullPointerException
        appender.append("test-event");
    }
}
