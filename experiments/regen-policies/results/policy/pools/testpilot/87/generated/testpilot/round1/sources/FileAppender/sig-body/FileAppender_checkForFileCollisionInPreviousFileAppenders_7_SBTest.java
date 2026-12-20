package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected method {@code FileAppender#checkForFileCollisionInPreviousFileAppenders()}.
 */
public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_SBTest {

    /**
     * Verifies that:
     * <ul>
     *   <li>When no previous entry exists, the method returns {@code false} and registers the current appender.</li>
     *   <li>When a previous appender already uses the same file, the method returns {@code true}
     *       and the overridden {@code addErrorForCollision} is invoked.</li>
     * </ul>
     */
    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() {
        // -----------------------------------------------------------------
        // Set up a shared Context with the collision‑map that FileAppender expects.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        Map<String, String> collisionMap = new HashMap<>();
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        // -----------------------------------------------------------------
        // First appender – no collision expected.
        // -----------------------------------------------------------------
        TestableFileAppender appender1 = new TestableFileAppender();
        appender1.setContext(context);
        appender1.setFile("test.log");
        appender1.setName("appender1");

        boolean result1 = appender1.callCheck();
        assertFalse("First appender should not detect a collision", result1);
        assertTrue("Collision map must contain the first appender entry",
                collisionMap.containsKey("appender1") && "test.log".equals(collisionMap.get("appender1")));
        assertFalse("addErrorForCollision must not have been called for the first appender",
                appender1.collisionErrorCalled);

        // -----------------------------------------------------------------
        // Second appender – same file name, different appender name → collision.
        // -----------------------------------------------------------------
        TestableFileAppender appender2 = new TestableFileAppender();
        appender2.setContext(context);
        appender2.setFile("test.log");          // same file as appender1
        appender2.setName("appender2");

        boolean result2 = appender2.callCheck();
        assertTrue("Second appender should detect a collision", result2);
        assertTrue("addErrorForCollision must have been called for the second appender",
                appender2.collisionErrorCalled);
        assertEquals("Error message must contain the colliding file name",
                "test.log", appender2.errorFile);
        assertEquals("Error message must contain the name of the previous appender",
                "appender1", appender2.errorOtherAppender);
    }

    /**
     * Subclass of {@link FileAppender} that exposes the protected method under test
     * and intercepts the {@code addErrorForCollision} callback.
     */
    private static class TestableFileAppender extends FileAppender<Object> {
        // Flags used by the test to verify that the error handling path was taken.
        boolean collisionErrorCalled = false;
        String errorFile = null;
        String errorOtherAppender = null;

        @Override
        protected void addErrorForCollision(String type, String file, String otherAppenderName) {
            this.collisionErrorCalled = true;
            this.errorFile = file;
            this.errorOtherAppender = otherAppenderName;
        }

        /** Exposes the protected method for the test. */
        boolean callCheck() {
            return super.checkForFileCollisionInPreviousFileAppenders();
        }
    }
}
