package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.Test;

/**
 * Test class for {@link NPEAppender#append(Object)}.
 * The {@code append} method is overridden to always throw a {@link NullPointerException},
 * so invoking {@code doAppend} (which delegates to {@code append}) must result in that exception.
 */
public class NPEAppender_append_1_SBTest {

    @Test(expected = NullPointerException.class)
    public void testAppend() {
        // Create an instance of the NPEAppender for a generic type (e.g., String)
        NPEAppender<String> appender = new NPEAppender<>();
        // The appender must be started before calling doAppend, as per AppenderBase contract
        appender.start();
        // This call should propagate the NullPointerException thrown by the overridden append method
        appender.doAppend("test-event");
    }
}
