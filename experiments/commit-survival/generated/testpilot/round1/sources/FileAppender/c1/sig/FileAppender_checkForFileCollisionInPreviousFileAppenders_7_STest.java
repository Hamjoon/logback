package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;

/**
 * Tests the protected {@code checkForFileCollisionInPreviousFileAppenders()}
 * method of {@link FileAppender}. The test clears the internal static set that
 * tracks file names, then verifies that the first appender does not report a
 * collision while a second appender using the same file name does.
 */
public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_STest {

    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() throws Exception {
        // --------------------------------------------------------------------
        // Reset the internal static Set that remembers file names used by
        // FileAppender instances. The field name in Logback 1.x is "fileNames".
        // --------------------------------------------------------------------
        Field fileNamesField = FileAppender.class.getDeclaredField("fileNames");
        fileNamesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> fileNames = (Set<String>) fileNamesField.get(null);
        fileNames.clear();

        // --------------------------------------------------------------------
        // Prepare reflection access to the protected method we want to test.
        // --------------------------------------------------------------------
        Method checkMethod = FileAppender.class.getDeclaredMethod(
                "checkForFileCollisionInPreviousFileAppenders");
        checkMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // First appender – no previous appender uses the same file, so the
        // method must return false and register the file name.
        // --------------------------------------------------------------------
        FileAppender<Object> first = new FileAppender<>();
        first.setFile("collision-test.log");
        boolean firstResult = (Boolean) checkMethod.invoke(first);
        assertFalse("First appender should not detect a file collision", firstResult);
        assertTrue("File name should be recorded after first check",
                fileNames.contains("collision-test.log"));

        // --------------------------------------------------------------------
        // Second appender – uses the same file name, therefore a collision
        // should be detected and the method must return true.
        // --------------------------------------------------------------------
        FileAppender<Object> second = new FileAppender<>();
        second.setFile("collision-test.log");
        boolean secondResult = (Boolean) checkMethod.invoke(second);
        assertTrue("Second appender should detect a file collision", secondResult);
    }
}
