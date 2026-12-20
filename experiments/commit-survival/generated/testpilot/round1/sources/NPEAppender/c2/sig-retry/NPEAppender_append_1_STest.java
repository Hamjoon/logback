package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

public class NPEAppender_append_1_STest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create and start the appender
        NPEAppender<String> appender = new NPEAppender<>();
        appender.start();

        // Use reflection to access the protected append(E) method
        Method appendMethod = NPEAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);

        // Act & Assert: invoking append should throw a NullPointerException
        try {
            appendMethod.invoke(appender, "dummy event");
            fail("Expected NullPointerException to be thrown by NPEAppender.append");
        } catch (InvocationTargetException ite) {
            // The actual exception is wrapped inside InvocationTargetException
            Throwable cause = ite.getCause();
            assertTrue("Cause should be NullPointerException", cause instanceof NullPointerException);
            // Verify the message (allow null or any string)
            assertThat(cause.getMessage(), Matchers.anything());
        }
    }
}
