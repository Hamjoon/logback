package ch.qos.logback.core.property;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link FileExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public accessor methods {@code getPath()} and {@code setPath(String)}</li>
 *   <li>Normal behaviour of {@code getPropertyValue()} for existing files, non‑existing files,
 *       and existing directories</li>
 *   <li>Edge cases where the {@code path} property is {@code null} or empty</li>
 * </ul>
 *
 * The class under test does not expose its internal {@link ch.qos.logback.core.status.StatusManager},
 * therefore the tests verify the observable contract (return values) rather than the side‑effect
 * of {@code addError()}.
 */
public class FileExistsPropertyDefinerTest {

    private FileExistsPropertyDefiner definer;

    // Temporary resources created for the tests
    private Path existingFile;
    private Path nonExistingFile;
    private Path existingDirectory;

    @Before
    public void setUp() throws IOException {
        definer = new FileExistsPropertyDefiner();

        // 1. a real temporary file that exists
        existingFile = Files.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        existingFile.toFile().deleteOnExit();

        // 2. a path that does NOT exist – create a temp file and delete it immediately
        Path temp = Files.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        Files.deleteIfExists(temp);
        nonExistingFile = temp; // now points to a non‑existent file

        // 3. a temporary directory
        existingDirectory = Files.createTempDirectory("FileExistsPropertyDefinerTestDir");
        existingDirectory.toFile().deleteOnExit();
    }

    @After
    public void tearDown() throws IOException {
        // Cleanup – best‑effort, ignore failures
        try { Files.deleteIfExists(existingFile); } catch (IOException ignored) {}
        try { Files.deleteIfExists(nonExistingFile); } catch (IOException ignored) {}
        try { Files.deleteIfExists(existingDirectory); } catch (IOException ignored) {}
    }

    /**
     * PUBLIC METHOD: getPath() / setPath(String)
     */
    @Test
    public void testSetAndGetPath() {
        String testPath = existingFile.toAbsolutePath().toString();
        definer.setPath(testPath);
        assertEquals("Getter should return the value supplied to setter", testPath, definer.getPath());
    }

    /**
     * PUBLIC METHOD: getPropertyValue()
     * Scenario: the supplied path points to an existing regular file.
     */
    @Test
    public void testGetPropertyValue_FileExists() {
        definer.setPath(existingFile.toAbsolutePath().toString());
        String value = definer.getPropertyValue();
        assertNotNull("When path is valid the method must not return null", value);
        assertEquals("Existing file should yield \"true\"", "true", value);
    }

    /**
     * PUBLIC METHOD: getPropertyValue()
     * Scenario: the supplied path points to a non‑existing file.
     */
    @Test
    public void testGetPropertyValue_FileDoesNotExist() {
        definer.setPath(nonExistingFile.toAbsolutePath().toString());
        String value = definer.getPropertyValue();
        assertNotNull("When path is valid the method must not return null", value);
        assertEquals("Non‑existing file should yield \"false\"", "false", value);
    }

    /**
     * PUBLIC METHOD: getPropertyValue()
     * Scenario: the supplied path points to an existing directory.
     * {@link java.io.File#exists()} returns true for directories as well,
     * therefore the property should be "true".
     */
    @Test
    public void testGetPropertyValue_DirectoryExists() {
        definer.setPath(existingDirectory.toAbsolutePath().toString());
        String value = definer.getPropertyValue();
        assertNotNull(value);
        assertEquals("Existing directory should also yield \"true\"", "true", value);
    }

    /**
     * Edge case: {@code path} is {@code null}.
     * Expected behaviour – an error is logged and {@code null} is returned.
     */
    @Test
    public void testGetPropertyValue_NullPath() {
        definer.setPath(null);
        String value = definer.getPropertyValue();
        assertNull("Null path should cause getPropertyValue() to return null", value);
    }

    /**
     * Edge case: {@code path} is an empty string.
     * Expected behaviour – an error is logged and {@code null} is returned.
     */
    @Test
    public void testGetPropertyValue_EmptyPath() {
        definer.setPath("");
        String value = definer.getPropertyValue();
        assertNull("Empty path should cause getPropertyValue() to return null", value);
    }

    /**
     * Edge case: {@code path} contains only whitespace.
     * {@link OptionHelper#isNullOrEmpty(String)} treats only null or zero‑length strings
     * as empty, therefore whitespace is considered a valid path.
     * The test verifies that the method attempts to resolve the path and returns
     * "false" because such a file cannot exist.
     */
    @Test
    public void testGetPropertyValue_WhitespacePath() {
        definer.setPath("   "); // three spaces
        String value = definer.getPropertyValue();
        // The whitespace string is not null/empty, so the method proceeds.
        // No file with that name can exist, therefore we expect "false".
        assertEquals("Whitespace path should be treated as a regular (non‑existent) path",
                "false", value);
    }
}
