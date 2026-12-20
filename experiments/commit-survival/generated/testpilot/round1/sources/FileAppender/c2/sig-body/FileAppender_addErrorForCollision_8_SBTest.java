package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class FileAppender_addErrorForCollision_8_SBTest {

    /**
     * A minimal concrete subclass of {@link FileAppender} so that we can instantiate it.
     */
    private static class TestFileAppender extends FileAppender<Object> {
        // No additional behaviour required for this test.
    }

    @Test
    public void testAddErrorForCollision() throws Exception {
        // Arrange: create the appender and give it a fresh context (which contains a StatusManager)
        TestFileAppender appender = new TestFileAppender();
        ContextBase context = new ContextBase();
        appender.setContext(context);

        // Act: invoke the protected addErrorForCollision method via reflection
        Method m = FileAppender.class.getDeclaredMethod(
                "addErrorForCollision",
                String.class,
                String.class,
                String.class);
        m.setAccessible(true);
        m.invoke(appender, "file", "/tmp/log.txt", "myAppender");

        // Assert: exactly one error status was added with the expected message
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statuses.size());

        Status status = statuses.get(0);
        assertTrue("The status should be an ErrorStatus", status instanceof ErrorStatus);

        String expectedMessage = "'file' option has the same value \"/tmp/log.txt\" as that given for appender [myAppender] defined earlier.";
        assertEquals("Error message should match the format produced by addErrorForCollision",
                expectedMessage, status.getMessage());
    }
}
