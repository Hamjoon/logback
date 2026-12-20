package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the protected method {@code FileAppender#checkForFileCollisionInPreviousFileAppenders()}.
 * The test clears the static {@code previousFileAppenders} list, registers a first appender
 * with a given file name and then verifies that a second appender that uses the same file
 * name reports a collision, while a different file name does not.
 *
 * The original test failed because the static field {@code previousFileAppenders}
 * is declared in a superclass of {@code FileAppender}.  The fix searches the class
 * hierarchy for the field instead of looking only in {@code FileAppender} itself.
 */
public class FileAppender_checkForFileCollisionInPreviousFileAppenders_7_STest {

    /**
     * Retrieves a {@link Field} with the given name from the supplied class or any of its
     * super‑classes. The field is made accessible before being returned.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldInHierarchy(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testCheckForFileCollisionInPreviousFileAppenders() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a clean static state (previousFileAppenders list)
        // -----------------------------------------------------------------
        Field listField = findFieldInHierarchy(FileAppender.class, "previousFileAppenders");
        @SuppressWarnings("unchecked")
        List<FileAppender<?>> previous = (List<FileAppender<?>>) listField.get(null);
        // Ensure we start from a fresh list to avoid cross‑test contamination
        previous.clear();

        // -----------------------------------------------------------------
        // 2. Create a temporary file that will be used by the first appender
        // -----------------------------------------------------------------
        File tempFile1 = File.createTempFile("logback-test-", ".log");
        tempFile1.deleteOnExit();
        String path1 = tempFile1.getAbsolutePath();

        // -----------------------------------------------------------------
        // 3. First appender – registers itself in the static list
        // -----------------------------------------------------------------
        FileAppender<Object> firstAppender = new FileAppender<>();
        firstAppender.setFile(path1);
        // The method is protected, but we are in the same package, so we can call it directly.
        // No previous appenders → should return false.
        assertFalse("First appender must not detect a collision",
                firstAppender.checkForFileCollisionInPreviousFileAppenders());

        // Manually add the first appender to the static list (start() would do this,
        // but we avoid I/O by adding it ourselves).
        previous.add(firstAppender);

        // -----------------------------------------------------------------
        // 4. Second appender – same file name → collision expected
        // -----------------------------------------------------------------
        FileAppender<Object> secondAppenderSame = new FileAppender<>();
        secondAppenderSame.setFile(path1);
        boolean collisionSame = secondAppenderSame.checkForFileCollisionInPreviousFileAppenders();
        assertTrue("Second appender with identical file should detect a collision", collisionSame);

        // -----------------------------------------------------------------
        // 5. Third appender – different file name → no collision
        // -----------------------------------------------------------------
        File tempFile2 = File.createTempFile("logback-test-", ".log");
        tempFile2.deleteOnExit();
        String path2 = tempFile2.getAbsolutePath();

        FileAppender<Object> thirdAppenderDiff = new FileAppender<>();
        thirdAppenderDiff.setFile(path2);
        boolean collisionDiff = thirdAppenderDiff.checkForFileCollisionInPreviousFileAppenders();
        assertFalse("Appender with a different file should not detect a collision", collisionDiff);
    }
}
