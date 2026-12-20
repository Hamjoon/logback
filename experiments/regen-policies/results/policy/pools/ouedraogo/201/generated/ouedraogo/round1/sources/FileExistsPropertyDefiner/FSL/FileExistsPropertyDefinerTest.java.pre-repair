package ch.qos.logback.core.property;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive tests for {@link FileExistsPropertyDefiner}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Setting and retrieving the {@code path} property.</li>
 *   <li>Correct boolean string result when the referenced file exists, does not exist, or is a directory.</li>
 *   <li>Handling of {@code null}, empty and whitespace‑only path values – the method must return {@code null}
 *       and record an error message.</li>
 * </ul>
 *
 * <p>Because {@link FileExistsPropertyDefiner} inherits {@code addError(String)} from
 * {@link ch.qos.logback.core.spi.ContextAwareBase}, a small test‑specific subclass is used to capture
 * error messages without resorting to mocking frameworks.</p>
 */
public class FileExistsPropertyDefinerTest {

    /** JUnit rule that creates a temporary folder for file‑system based tests. */
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Subclass of {@link FileExistsPropertyDefiner} that records any error messages
     * passed to {@code addError(String)} so that the tests can assert on them.
     */
    private static class TestableFileExistsPropertyDefiner extends FileExistsPropertyDefiner {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        /** Returns the list of captured error messages. */
        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /** Simple sanity check for the getter / setter pair. */
    @Test
    public void testSetAndGetPath() {
        TestableFileExistsPropertyDefiner definer = new TestableFileExistsPropertyDefiner();
        String samplePath = "/some/irrelevant/path";
        definer.setPath(samplePath);
        assertEquals("The path set via setPath should be returned by getPath.", samplePath, definer.getPath());
    }

    /** When the file exists, {@code getPropertyValue} must return the string {@code "true"}. */
    @Test
    public void testGetPropertyValueWhenFileExists() throws IOException {
        // Create a temporary file that definitely exists.
        File tempFile = temporaryFolder.newFile("existingFile.txt");
        assertTrue("Temporary file should exist.", tempFile.exists());

        TestableFileExistsPropertyDefiner definer = new TestableFileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("File exists → property value must be \"true\".", "true", result);
        assertTrue("No error should be recorded for a valid path.", definer.getErrorMessages().isEmpty());
    }

    /** When the referenced file does not exist, {@code getPropertyValue} must return {@code "false"}. */
    @Test
    public void testGetPropertyValueWhenFileDoesNotExist() {
        // Choose a path that is extremely unlikely to exist.
        File nonExisting = new File(temporaryFolder.getRoot(), "nonExistingFile.xyz");
        assertFalse("File should not exist before the test.", nonExisting.exists());

        TestableFileExistsPropertyDefiner definer = new TestableFileExistsPropertyDefiner();
        definer.setPath(nonExisting.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("Non‑existent file → property value must be \"false\".", "false", result);
        assertTrue("No error should be recorded for a valid (but missing) path.", definer.getErrorMessages().isEmpty());
    }

    /** Directories are also considered existing files for the purpose of this definer. */
    @Test
    public void testGetPropertyValueWhenDirectoryExists() throws IOException {
        // Create a temporary directory.
        File tempDir = temporaryFolder.newFolder("existingDir");
        assertTrue("Temporary directory should exist.", tempDir.isDirectory());

        TestableFileExistsPropertyDefiner definer = new TestableFileExistsPropertyDefiner();
        definer.setPath(tempDir.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("Existing directory → property value must be \"true\".", "true", result);
        assertTrue("No error should be recorded for a valid directory path.", definer.getErrorMessages().isEmpty());
    }

    /** Passing {@code null} as the path must cause an error and return {@code null}. */
    @Test
    public void testGetPropertyValueWithNullPath() {
        TestableFileExistsPropertyDefiner definer = new TestableFileExistsPropertyDefiner();
        definer.setPath(null);

        String result = definer.getPropertyValue();
        assertNull("Null path should result in a null property value.", result);
        assertEquals("Exactly one error message should be recorded.", 1, definer.getErrorMessages().size());
        assertTrue("Error message must contain the expected text.",
                definer.getErrorMessages().get(0).contains("The \"path\" property must be set."));
    }

    /** Passing an empty string as the path must cause an error and return {@code null}. */
    @Test
    public void testGetPropertyValueWithEmptyPath() {
        TestableFileExistsPropertyDefiner definer = new TestableFileExistsPropertyDefiner();
        definer.setPath("");

        String result = definer.getPropertyValue();
        assertNull("Empty path should result in a null property value.", result);
        assertEquals("Exactly one error message should be recorded.", 1, definer.getErrorMessages().size());
        assertTrue("Error message must contain the expected text.",
                definer.getErrorMessages().get(0).contains("The \"path\" property must be set."));
    }

    /** Passing a string consisting only of whitespace must behave like an empty path. */
    @Test
    public void testGetPropertyValueWithWhitespaceOnlyPath() {
        TestableFileExistsPropertyDefiner definer = new TestableFileExistsPropertyDefiner();
        definer.setPath("   \t  ");

        String result = definer.getPropertyValue();
        assertNull("Whitespace‑only path should result in a null property value.", result);
        assertEquals("Exactly one error message should be recorded.", 1, definer.getErrorMessages().size());
        assertTrue("Error message must contain the expected text.",
                definer.getErrorMessages().get(0).contains("The \"path\" property must be set."));
    }

    /** Verify that the helper method {@code OptionHelper.isNullOrEmptyOrAllSpaces}
     *  correctly influences the behaviour of {@code getPropertyValue}. */
    @Test
    public void testOptionHelperIntegration() {
        // Directly call the static helper to ensure its contract matches the expectations used in the definer.
        assertTrue("null should be treated as empty.", OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue("empty string should be treated as empty.", OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue("string with only spaces should be treated as empty.", OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse("non‑empty, non‑space string should not be treated as empty.", OptionHelper.isNullOrEmptyOrAllSpaces("foo"));
    }
}
