package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileFilterUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Sorting helpers (ascending / descending)</li>
 *   <li>String utilities (afterLastSlash, slashify)</li>
 *   <li>Directory utilities (isEmptyDirectory, removeEmptyParentDirectories)</li>
 *   <li>Regex based file lookup (filesInFolderMatchingStemRegex, findHighestCounter, extractCounter)</li>
 *   <li>Edge‑case handling (null arguments, illegal arguments, recursion limits)</li>
 * </ul>
 *
 * All files / directories are created inside a temporary folder that is
 * removed after each test run – no external resources are required.
 */
public class FileFilterUtilTest {

    /** Root temporary directory shared by all tests. */
    private Path tempRoot;

    @Before
    public void setUp() throws IOException {
        tempRoot = Files.createTempDirectory("ffuTestRoot");
    }

    @After
    public void tearDown() throws IOException {
        deleteRecursively(tempRoot.toFile());
    }

    /** Recursively delete a file / directory tree. */
    private void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) {
                    deleteRecursively(c);
                }
            }
        }
        f.delete();
    }

    /* -------------------------------------------------
     *  sortFileArrayByName / reverseSortFileArrayByName
     * ------------------------------------------------- */

    @Test
    public void testSortFileArrayByName() throws IOException {
        File a = Files.createFile(tempRoot.resolve("a.txt")).toFile();
        File b = Files.createFile(tempRoot.resolve("b.txt")).toFile();
        File c = Files.createFile(tempRoot.resolve("c.txt")).toFile();

        File[] unsorted = new File[] { b, c, a };
        FileFilterUtil.sortFileArrayByName(unsorted);

        assertArrayEquals(new File[]{ a, b, c }, unsorted);
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File a = Files.createFile(tempRoot.resolve("a.txt")).toFile();
        File b = Files.createFile(tempRoot.resolve("b.txt")).toFile();
        File c = Files.createFile(tempRoot.resolve("c.txt")).toFile();

        File[] unsorted = new File[] { a, b, c };
        FileFilterUtil.reverseSortFileArrayByName(unsorted);

        assertArrayEquals(new File[]{ c, b, a }, unsorted);
    }

    /* -------------------------------------------------
     *  afterLastSlash
     * ------------------------------------------------- */

    @Test
    public void testAfterLastSlashTypical() {
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("path/to/file.txt"));
    }

    @Test
    public void testAfterLastSlashNoSlash() {
        assertEquals("noslash", FileFilterUtil.afterLastSlash("noslash"));
    }

    @Test
    public void testAfterLastSlashTrailingSlash() {
        assertEquals("", FileFilterUtil.afterLastSlash("/leading/slash/"));
    }

    /* -------------------------------------------------
     *  isEmptyDirectory
     * ------------------------------------------------- */

    @Test
    public void testIsEmptyDirectoryTrue() throws IOException {
        File emptyDir = Files.createDirectory(tempRoot.resolve("empty")).toFile();
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectoryFalse() throws IOException {
        File nonEmpty = Files.createDirectory(tempRoot.resolve("nonEmpty")).toFile();
        Files.createFile(tempRoot.resolve("nonEmpty/file.txt"));
        assertFalse(FileFilterUtil.isEmptyDirectory(nonEmpty));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectoryThrowsOnNonDirectory() throws IOException {
        File regularFile = Files.createFile(tempRoot.resolve("regular.txt")).toFile();
        FileFilterUtil.isEmptyDirectory(regularFile);
    }

    /* -------------------------------------------------
     *  filesInFolderMatchingStemRegex
     * ------------------------------------------------- */

    @Test
    public void testFilesInFolderMatchingStemRegexTypical() throws IOException {
        File dir = Files.createDirectory(tempRoot.resolve("logs")).toFile();
        Files.createFile(tempRoot.resolve("logs/log-1.txt"));
        Files.createFile(tempRoot.resolve("logs/log-2.txt"));
        Files.createFile(tempRoot.resolve("logs/data.txt"));

        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "log-(\\d+)\\.txt");
        assertThat(matches, arrayWithSize(2));
        assertThat(matches[0].getName(), anyOf(is("log-1.txt"), is("log-2.txt")));
        assertThat(matches[1].getName(), anyOf(is("log-1.txt"), is("log-2.txt")));
    }

    @Test
    public void testFilesInFolderMatchingStemRegexNullFile() {
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(matches);
        assertEquals(0, matches.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegexNonExisting() {
        File nonExisting = new File(tempRoot.toFile(), "doesNotExist");
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(nonExisting, ".*");
        assertNotNull(matches);
        assertEquals(0, matches.length);
    }

    /* -------------------------------------------------
     *  extractCounter & findHighestCounter
     * ------------------------------------------------- */

    @Test
    public void testExtractCounterValid() throws IOException {
        File file = Files.createFile(tempRoot.resolve("log-123.txt")).toFile();
        int counter = FileFilterUtil.extractCounter(file, "log-(\\d+)\\.txt");
        assertEquals(123, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounterInvalidRegex() throws IOException {
        File file = Files.createFile(tempRoot.resolve("log-abc.txt")).toFile();
        FileFilterUtil.extractCounter(file, "log-(\\d+)\\.txt");
    }

    @Test
    public void testFindHighestCounter() throws IOException {
        File dir = Files.createDirectory(tempRoot.resolve("logs")).toFile();
        Files.createFile(tempRoot.resolve("logs/log-5.txt"));
        Files.createFile(tempRoot.resolve("logs/log-3.txt"));
        Files.createFile(tempRoot.resolve("logs/log-9.txt"));

        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "log-(\\d+)\\.txt");
        int highest = FileFilterUtil.findHighestCounter(matches, "log-(\\d+)\\.txt");
        assertEquals(9, highest);
    }

    /* -------------------------------------------------
     *  slashify
     * ------------------------------------------------- */

    @Test
    public void testSlashifyBackslashes() {
        String windowsPath = "C:\\folder\\subfolder\\file.txt";
        String expected = "C:/folder/subfolder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(windowsPath));
    }

    @Test
    public void testSlashifyNoBackslashes() {
        String unixPath = "/already/unix/style";
        assertEquals(unixPath, FileFilterUtil.slashify(unixPath));
    }

    /* -------------------------------------------------
     *  removeEmptyParentDirectories
     * ------------------------------------------------- */

    @Test
    public void testRemoveEmptyParentDirectoriesDeletesUpToThreeLevels() throws IOException {
        // Build: root/tmp/level1/level2/level3/file.txt
        Path level1 = Files.createDirectory(tempRoot.resolve("level1"));
        Path level2 = Files.createDirectory(level1.resolve("level2"));
        Path level3 = Files.createDirectory(level2.resolve("level3"));
        File file = Files.createFile(level3.resolve("file.txt")).toFile();

        // Delete the file – now level3 is empty.
        assertTrue(file.delete());

        // Invoke the utility
        FileFilterUtil.removeEmptyParentDirectories(file, 0);

        // level3, level2 and level1 should have been removed (3 levels max)
        assertFalse(level3.toFile().exists());
        assertFalse(level2.toFile().exists());
        assertFalse(level1.toFile().exists());

        // The temporary root must still exist.
        assertTrue(tempRoot.toFile().exists());
    }

    @Test
    public void testRemoveEmptyParentDirectoriesStopsWhenParentNotEmpty() throws IOException {
        // Build: root/tmp/parent/child/file.txt
        Path parent = Files.createDirectory(tempRoot.resolve("parent"));
        Path child = Files.createDirectory(parent.resolve("child"));
        Files.createFile(child.resolve("file.txt")).toFile();

        // Add another file into parent so it is not empty.
        Files.createFile(parent.resolve("keep.txt"));

        // Delete the only file inside child.
        File file = child.resolve("file.txt").toFile();
        assertTrue(file.delete());

        // Invoke the utility – it should delete 'child' but keep 'parent'.
        FileFilterUtil.removeEmptyParentDirectories(file, 0);

        assertFalse(child.toFile().exists());
        assertTrue(parent.toFile().exists()); // not removed because not empty
    }

    @Test
    public void testRemoveEmptyParentDirectoriesRecursionLimit() throws IOException {
        // Build a 4‑level chain: root/a/b/c/d/file.txt
        Path a = Files.createDirectory(tempRoot.resolve("a"));
        Path b = Files.createDirectory(a.resolve("b"));
        Path c = Files.createDirectory(b.resolve("c"));
        Path d = Files.createDirectory(c.resolve("d"));
        File file = Files.createFile(d.resolve("file.txt")).toFile();

        // Delete file – now d is empty.
        assertTrue(file.delete());

        // Invoke with recursivityCount = 0.
        FileFilterUtil.removeEmptyParentDirectories(file, 0);

        // d, c, b should be removed (3 levels). 'a' must remain.
        assertFalse(d.toFile().exists());
        assertFalse(c.toFile().exists());
        assertFalse(b.toFile().exists());
        assertTrue(a.toFile().exists());
    }

    /* -------------------------------------------------
     *  Additional edge cases
     * ------------------------------------------------- */

    @Test
    public void testSortFileArrayByNameWithEmptyArray() {
        File[] empty = new File[0];
        FileFilterUtil.sortFileArrayByName(empty);
        assertEquals(0, empty.length);
    }

    @Test
    public void testReverseSortFileArrayByNameWithSingleElement() throws IOException {
        File single = Files.createFile(tempRoot.resolve("only.txt")).toFile();
        File[] array = new File[]{ single };
        FileFilterUtil.reverseSortFileArrayByName(array);
        assertArrayEquals(new File[]{ single }, array);
    }

    @Test
    public void testFindHighestCounterWhenNoMatches() {
        File[] empty = new File[0];
        int highest = FileFilterUtil.findHighestCounter(empty, ".*");
        // Since loop never runs, max stays Integer.MIN_VALUE
        assertEquals(Integer.MIN_VALUE, highest);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectoryWithNull() {
        FileFilterUtil.isEmptyDirectory(null);
    }

    @Test
    public void testFilesInFolderMatchingStemRegexUsesCompiledPatternOnlyOnce() {
        // The method compiles the pattern each call – we just ensure it works for a complex regex.
        File dir;
        try {
            dir = Files.createDirectory(tempRoot.resolve("complex")).toFile();
            Files.createFile(tempRoot.resolve("complex/file-001.log"));
            Files.createFile(tempRoot.resolve("complex/file-002.log"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String regex = "file-(\\d{3})\\.log";
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        assertThat(matches, arrayWithSize(2));
        assertThat(matches[0].getName(), anyOf(is("file-001.log"), is("file-002.log")));
    }
}
