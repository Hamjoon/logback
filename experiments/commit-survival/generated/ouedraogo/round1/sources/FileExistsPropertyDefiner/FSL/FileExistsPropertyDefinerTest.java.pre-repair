package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link FileExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code path}</li>
 *   <li>Behaviour when {@code path} is {@code null} or empty</li>
 *   <li>Behaviour for an existing file</li>
 *   <li>Behaviour for a non‑existing file</li>
 *   <li>Handling of a path that is not {@code null/empty} but points to no file</li>
 *   <li>Visibility of the protected static {@code booleanAsStr} helper</li>
 * </ul>
 *
 * No external mocking frameworks are used – a small concrete subclass
 * overrides {@code addError} to capture error messages.
 */
public class FileExistsPropertyDefinerTest {

    /**
     * A testable subclass that records calls to {@code addError}.
     * It lives in the same package, therefore it can access the
     * protected static {@code booleanAsStr} method.
     */
    private static class TestableDefiner extends FileExistsPropertyDefiner {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // For completeness – delegate to the single‑arg version.
            errorMessages.add(msg);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    @Test
    public void testSetAndGetPath() {
        TestableDefiner definer = new TestableDefiner();
        String expected = "some/path/to/file.txt";
        definer.setPath(expected);
        assertEquals("Getter should return the value set by the setter", expected, definer.getPath());
    }

    @Test
    public void testNullPathResultsInErrorAndNullValue() {
        TestableDefiner definer = new TestableDefiner();
        definer.setPath(null);
        assertNull("When path is null the property value must be null", definer.getPropertyValue());
        assertThat("An appropriate error message must be recorded",
                definer.getErrorMessages(),
                Matchers.contains("The \"path\" property must be set."));
    }

    @Test
    public void testEmptyPathResultsInErrorAndNullValue() {
        TestableDefiner definer = new TestableDefiner();
        definer.setPath("");
        assertNull("When path is empty the property value must be null", definer.getPropertyValue());
        assertThat(definer.getErrorMessages(),
                Matchers.contains("The \"path\" property must be set."));
    }

    @Test
    public void testExistingFileReturnsTrue() throws IOException {
        // Create a temporary file that definitely exists.
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        tempFile.deleteOnExit();

        TestableDefiner definer = new TestableDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        assertEquals("Existing file should yield \"true\"",
                "true", definer.getPropertyValue());
    }

    @Test
    public void testNonExistingFileReturnsFalse() throws IOException {
        // Create a temporary file and delete it so the path points to a non‑existent file.
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        String path = tempFile.getAbsolutePath();
        assertTrue("Temp file must exist before deletion", tempFile.delete());

        // Ensure the file really does not exist.
        assertFalse("File must be absent for this test", new File(path).exists());

        TestableDefiner definer = new TestableDefiner();
        definer.setPath(path);

        assertEquals("Non‑existent file should yield \"false\"",
                "false", definer.getPropertyValue());
    }

    @Test
    public void testWhitespacePathIsTreatedAsNonEmptyAndReturnsFalse() {
        // A whitespace string is not null/empty according to OptionHelper.isNullOrEmpty.
        String whitespacePath = "   ";
        TestableDefiner definer = new TestableDefiner();
        definer.setPath(whitespacePath);

        assertEquals("Whitespace path (no file) should yield \"false\"",
                "false", definer.getPropertyValue());
        assertTrue("No error should be recorded for a non‑null/empty path",
                definer.getErrorMessages().isEmpty());
    }

    @Test
    public void testProtectedBooleanAsStrHelper() {
        // The protected static method is accessible from the subclass.
        assertEquals("booleanAsStr(true) must return \"true\"",
                "true", TestableDefiner.booleanAsStr(true));
        assertEquals("booleanAsStr(false) must return \"false\"",
                "false", TestableDefiner.booleanAsStr(false));
    }
}
