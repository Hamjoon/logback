package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected method {@code FileAppender#checkForFileCollisionInPreviousFileAppenders()}.
 */
public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_SBTest {

    /**
     * Subclass that exposes the protected method and captures calls to {@code addErrorForCollision}.
     */
    private static class TestableFileAppender extends FileAppender<Object> {
        boolean errorCalled = false;
        String errorType;
        String errorFileName;
        String errorAppenderName;

        @Override
        protected void addErrorForCollision(String type, String filename, String appenderName) {
            errorCalled = true;
            errorType = type;
            errorFileName = filename;
            errorAppenderName = appenderName;
        }

        /** Calls the protected method under test. */
        boolean callCheckForFileCollision() {
            return checkForFileCollisionInPreviousFileAppenders();
        }
    }

    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() {
        // Prepare a map that already contains a file name used by another appender.
        Map<String, String> previousFilesMap = new HashMap<>();
        previousFilesMap.put("otherAppender", "shared.log");

        // Mock the Context to return the prepared map when queried.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP))
               .thenReturn(previousFilesMap);

        // Create the testable appender and configure it.
        TestableFileAppender appender = new TestableFileAppender();
        appender.setContext(mockContext);
        appender.setFile("shared.log");   // this is the file name we will test for collision
        appender.setName("testAppender"); // name of the current appender

        // Invoke the method under test.
        boolean collisionDetected = appender.callCheckForFileCollision();

        // Verify that a collision was detected and the appropriate error handling was triggered.
        assertTrue("Collision should be detected when the same file is used by another appender", collisionDetected);
        assertTrue("addErrorForCollision should have been called", appender.errorCalled);
        assertEquals("Error type should be 'File'", "File", appender.errorType);
        assertEquals("Error file name should match the colliding file", "shared.log", appender.errorFileName);
        assertEquals("Error appender name should be the one from the map", "otherAppender", appender.errorAppenderName);

        // Verify that the map has been updated with the current appender's entry.
        assertEquals("Map should contain the current appender's file entry after the call",
                     "shared.log", previousFilesMap.get("testAppender"));
    }
}
