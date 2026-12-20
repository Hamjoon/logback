package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class NOPAppender_append_1_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create a NOPAppender and start it (required for a real appender lifecycle)
        NOPAppender<Object> appender = new NOPAppender<>();
        appender.start();

        // Act: invoke the protected append method via reflection with a dummy event object
        Object dummyEvent = new Object();
        Method appendMethod = NOPAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        appendMethod.invoke(appender, dummyEvent);

        // Assert: no exception was thrown and the appender remains started (no side‑effects)
        assertTrue("Appender should remain started after append()", appender.isStarted());
    }
}
