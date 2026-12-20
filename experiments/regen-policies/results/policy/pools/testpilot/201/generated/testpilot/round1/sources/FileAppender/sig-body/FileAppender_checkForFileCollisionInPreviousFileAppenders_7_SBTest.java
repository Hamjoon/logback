package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_SBTest {

    // Concrete subclass exposing the protected method and capturing error messages
    private static class TestableFileAppender extends FileAppender<Object> {
        final List<String> errorMessages = new ArrayList<>();

        @Override
        protected void addError(String msg) {
            errorMessages.add(msg);
        }

        // expose the protected method for testing
        boolean invokeCheck() {
            return checkForFileCollisionInPreviousFileAppenders();
        }
    }

    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() {
        // ---------- 1. Prepare a shared Context with the collision map ----------
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        Map<String, String> collisionMap = (Map<String, String>) context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        if (collisionMap == null) {
            collisionMap = new HashMap<>();
            context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);
        }

        // ---------- 2. First appender registers its file (no collision expected) ----------
        TestableFileAppender appender1 = new TestableFileAppender();
        appender1.setContext(context);
        appender1.setName("appender1");
        appender1.setFile("target/log1.log");   // setFile delegates to setFileName internally
        boolean firstCheck = appender1.invokeCheck();

        assertFalse("First registration should not detect a collision", firstCheck);
        assertTrue("Collision map must contain the first appender entry",
                collisionMap.containsKey("appender1"));
        assertEquals("File name stored for first appender must match",
                "target/log1.log", collisionMap.get("appender1"));
        assertTrue("No error should have been recorded for first appender", appender1.errorMessages.isEmpty());

        // ---------- 3. Second appender uses the same file (collision expected) ----------
        TestableFileAppender appender2 = new TestableFileAppender();
        appender2.setContext(context);
        appender2.setName("appender2");
        appender2.setFile("target/log1.log");   // same file as appender1
        boolean secondCheck = appender2.invokeCheck();

        assertTrue("Second registration should detect a collision", secondCheck);
        assertTrue("Collision map must now contain the second appender entry",
                collisionMap.containsKey("appender2"));
        assertEquals("File name stored for second appender must match",
                "target/log1.log", collisionMap.get("appender2"));
        assertEquals("Exactly one error message should be recorded for the collision",
                1, appender2.errorMessages.size());
        String errorMsg = appender2.errorMessages.get(0);
        assertThat("Error message should mention the colliding file name",
                errorMsg, org.hamcrest.Matchers.containsString("target/log1.log"));
        assertThat("Error message should mention the previous appender name",
                errorMsg, org.hamcrest.Matchers.containsString("appender1"));

        // ---------- 4. Appender with null fileName should simply return false ----------
        TestableFileAppender appenderNull = new TestableFileAppender();
        appenderNull.setContext(context);
        appenderNull.setName("appenderNull");
        // do NOT call setFile / setFileName -> fileName stays null
        boolean nullCheck = appenderNull.invokeCheck();

        assertFalse("Appender with null fileName must not detect a collision", nullCheck);
        assertTrue("No error should be recorded for null fileName", appenderNull.errorMessages.isEmpty());
        // map should remain unchanged for the null case
        assertFalse("Collision map must not contain an entry for the null fileName appender",
                collisionMap.containsKey("appenderNull"));
    }
}
