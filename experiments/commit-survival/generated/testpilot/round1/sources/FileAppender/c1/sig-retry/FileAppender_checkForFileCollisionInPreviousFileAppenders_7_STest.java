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
 *
 * The implementation of {@code FileAppender} changed between Logback versions:
 * <ul>
 *   <li>the static field that stores used file names is called {@code fileNames}
 *       in older releases and {@code fileNameSet} in newer ones;</li>
 *   <li>the {@code checkForFileCollisionInPreviousFileAppenders()} method no
 *       longer returns a boolean – it simply returns normally or throws an
 *       {@link IllegalStateException} when a collision is detected.</li>
 * </ul>
 * This test works with both variants.
 */
public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_STest {

    @SuppressWarnings("unchecked")
    private static Set<String> getAndClearFileNameSet() throws Exception {
        // Try the two possible field names used by different Logback versions.
        String[] possibleNames = {"fileNames", "fileNameSet"};
        Field field = null;
        for (String name : possibleNames) {
            try {
                field = FileAppender.class.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Neither 'fileNames' nor 'fileNameSet' field found in FileAppender");
        }
        field.setAccessible(true);
        Set<String> set = (Set<String>) field.get(null);
        set.clear();
        return set;
    }

    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() throws Exception {
        // --------------------------------------------------------------------
        // Reset the internal static Set that remembers file names used by
        // FileAppender instances.
        // --------------------------------------------------------------------
        Set<String> fileNames = getAndClearFileNameSet();

        // --------------------------------------------------------------------
        // Prepare reflection access to the protected method we want to test.
        // --------------------------------------------------------------------
        Method checkMethod = FileAppender.class.getDeclaredMethod(
                "checkForFileCollisionInPreviousFileAppenders");
        checkMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // First appender – no previous appender uses the same file, so the
        // method must complete normally and register the file name.
        // --------------------------------------------------------------------
        FileAppender<Object> first = new FileAppender<>();
        first.setFile("collision-test.log");
        // The method returns void; we just invoke it and expect no exception.
        checkMethod.invoke(first);
        assertTrue("File name should be recorded after first check",
                fileNames.contains("collision-test.log"));

        // --------------------------------------------------------------------
        // Second appender – uses the same file name, therefore a collision
        // should be detected and the method must throw IllegalStateException.
        // --------------------------------------------------------------------
        FileAppender<Object> second = new FileAppender<>();
        second.setFile("collision-test.log");
        try {
            checkMethod.invoke(second);
            fail("Second appender should have thrown IllegalStateException due to file collision");
        } catch (Exception e) {
            // InvocationTargetException wraps the actual exception thrown by the method.
            Throwable cause = e.getCause();
            assertTrue("Expected IllegalStateException for file collision",
                    cause instanceof IllegalStateException);
        }
    }
}
