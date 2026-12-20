package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link NOPAppender#append(Object)}.
 * The method is protected and does nothing, so the test verifies that
 * invoking it does not change the appender's state and does not throw.
 */
public class NOPAppender_append_1_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a NOPAppender for String events and start it
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();
        assertTrue("Appender should be started before invoking append", appender.isStarted());

        // Use reflection to access the protected append(E) method
        Method appendMethod = NOPAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);

        // Act: invoke append with a sample event
        String event = "sample-event";
        appendMethod.invoke(appender, event);

        // Assert: no exception was thrown and the appender remains started
        assertTrue("Appender should still be started after invoking append", appender.isStarted());

        // Since NOPAppender does nothing, there is nothing else to verify.
        // The test passes if no exception is thrown and the state is unchanged.
    }
}
