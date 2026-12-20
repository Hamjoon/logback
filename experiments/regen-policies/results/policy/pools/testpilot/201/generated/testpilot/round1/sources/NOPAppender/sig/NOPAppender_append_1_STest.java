package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

public class NOPAppender_append_1_STest {

    @Test
    public void testAppend() throws Exception {
        // Create a NOPAppender instance for a generic String event type
        NOPAppender<String> appender = new NOPAppender<>();
        // Start the appender to mimic normal lifecycle (not strictly required for NOPAppender)
        appender.start();

        // Obtain the protected append(E) method via reflection
        Method appendMethod = NOPAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);

        // Invoke the method with a dummy event object; it should perform no action and not throw
        appendMethod.invoke(appender, "dummy event");

        // Verify that the appender remains started and no side‑effects occurred
        assertTrue("Appender should remain started after append", appender.isStarted());
    }
}
