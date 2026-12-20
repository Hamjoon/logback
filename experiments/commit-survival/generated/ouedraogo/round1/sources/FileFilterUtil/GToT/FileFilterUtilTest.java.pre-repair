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
import java.util.Arrays;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileFilterUtil}.
 *
 * The test class covers:
 * <ul>
 *   <li>Basic functionality of each public method.</li>
 *   <li>Edge‑case handling (null arguments, empty strings, non‑existent files, etc.).</li>
 *   <li>Exception scenarios (e.g., IllegalArgumentException, IllegalStateException).</li>
 *   <li>Recursive behaviour of {@code removeEmptyParentDirectories}.</li>
 * </ul>
 *
 * All tests use real {@link java.io.File} objects created in a temporary directory;
 * no mocking frameworks are employed as per the requirements.
 */
public class FileFilterUtilTest {

    /** Root temporary directory used by the tests. */
    private Path tempRoot;

    @Before
    public void setUp() throws IOException {
        tempRoot = Files.createTempDirectory("FileFilterUtilTest");
    }

    @After
    public void tearDown() {
        deleteRecursively(tempRoot.toFile());
    }

    /** Helper to delete a directory tree. */
    private void deleteRecursively(File file) {
        if (file == null) return;
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for sortFileArrayByName & reverseSortFileArrayByName            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSortFileArrayByName_basic() throws IOException {
        File a = Files.createFile(tempRoot.resolve("a.txt")).toFile();
        File c = Files.createFile(tempRoot.resolve("c.txt")).toFile();
        File b = Files.createFile(tempRoot.resolve("b.txt")).toFile();

        File[] unsorted = new File[]{c, a, b};
        FileFilterUtil.sortFileArrayByName(unsorted);

        assertArrayEquals(new File[]{a, b, c}, unsorted);
    }

    @Test
    public void testReverseSortFileArrayByName_basic() throws IOException {
        File a = Files.createFile(tempRoot.resolve("a.txt")).toFile();
        File c = Files.createFile(tempRoot.resolve("c.txt")).toFile();
        File b = Files.createFile(tempRoot.resolve("b.txt")).toFile();

        File[] unsorted = new File[]{a, b, c};
        FileFilterUtil.reverseSortFileArrayByName(unsorted);

        assertArrayEquals(new File[]{c, b, a}, unsorted);
    }

    @Test
    public void testSortFileArrayByName_withDuplicateNames() throws IOException {
        // duplicate names are allowed (different paths)
        File dir1 = Files.createDirectory(tempRoot.resolve("dir1")).toFile();
        File dir2 = Files.createDirectory(tempRoot.resolve("dir2")).toFile();
        File file1 = new File(dir1, "same.txt");
        File file2 = new File(dir2, "same.txt");
        assertTrue(file1.createNewFile());
        assertTrue(file2.createNewFile());

        File[] array = new File[]{file2, file1};
        FileFilterUtil.sortFileArrayByName(array);
        // order is stable because compare is based on name only → both equal, original order kept
        assertArrayEquals(new File[]{file2, file1}, array);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for afterLastSlash                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAfterLastSlash_normalPath() {
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/tmp/dir/file.txt"));
    }

    @Test
    public void testAfterLastSlash_noSlash() {
        assertEquals("justfilename", FileFilterUtil.afterLastSlash("justfilename"));
    }

    @Test
    public void testAfterLastSlash_trailingSlash() {
        // trailing slash means empty string after the last slash
        assertEquals("", FileFilterUtil.afterLastSlash("/tmp/dir/"));
    }

    @Test
    public void testAfterLastSlash_multipleSlashes() {
        assertEquals("c", FileFilterUtil.afterLastSlash("a/b/c"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for isEmptyDirectory                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmptyDirectory_trueWhenEmpty() throws IOException {
        File emptyDir = Files.createDirectory(tempRoot.resolve("empty")).toFile();
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_falseWhenNotEmpty() throws IOException {
        File notEmpty = Files.createDirectory(tempRoot.resolve("notEmpty")).toFile();
        Files.createFile(tempRoot.resolve("notEmpty/file.txt"));
        assertFalse(FileFilterUtil.isEmptyDirectory(notEmpty));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_throwsWhenNotDirectory() throws IOException {
        File regularFile = Files.createFile(tempRoot.resolve("regular.txt")).toFile();
        FileFilterUtil.isEmptyDirectory(regularFile);
    }

    @Test
    public void testIsEmptyDirectory_nullDirectory() {
        // Passing null will cause a NullPointerException before our own check.
        // This is acceptable – the method contract does not define handling null.
        try {
            FileFilterUtil.isEmptyDirectory(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for filesInFolderMatchingStemRegex                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFilesInFolderMatchingStemRegex_basicMatch() throws IOException {
        File dir = Files.createDirectory(tempRoot.resolve("logs")).toFile();
        Files.createFile(tempRoot.resolve("logs/app-1.log"));
        Files.createFile(tempRoot.resolve("logs/app-2.log"));
        Files.createFile(tempRoot.resolve("logs/readme.txt"));

        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "app-(\\d+)\\.log");
        assertThat(matches, arrayWithSize(2));
        assertThat(Arrays.stream(matches).map(File::getName).toArray(),
                arrayContainingInAnyOrder("app-1.log", "app-2.log"));
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_nullFileReturnsEmptyArray() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_nonExistingDirectory() {
        File nonExisting = new File(tempRoot.toFile(), "doesNotExist");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(nonExisting, ".*");
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_notADirectory() throws IOException {
        File regularFile = Files.createFile(tempRoot.resolve("plain.txt")).toFile();
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertEquals(0, result.length);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for findHighestCounter                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFindHighestCounter_normalCase() throws IOException {
        File dir = Files.createDirectory(tempRoot.resolve("data")).toFile();
        Files.createFile(tempRoot.resolve("data/file-10.txt"));
        Files.createFile(tempRoot.resolve("data/file-2.txt"));
        Files.createFile(tempRoot.resolve("data/file-30.txt"));

        File[] files = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "file-(\\d+)\\.txt");
        int highest = FileFilterUtil.findHighestCounter(files, "file-(\\d+)\\.txt");
        assertEquals(30, highest);
    }

    @Test
    public void testFindHighestCounter_emptyArrayReturnsMinValue() {
        File[] empty = new File[0];
        int result = FileFilterUtil.findHighestCounter(empty, ".*");
        assertEquals(Integer.MIN_VALUE, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for extractCounter                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testExtractCounter_valid() throws IOException {
        File f = Files.createFile(tempRoot.resolve("log-123.log")).toFile();
        int counter = FileFilterUtil.extractCounter(f, "log-(\\d+)\\.log");
        assertEquals(123, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_regexDoesNotMatch() throws IOException {
        File f = Files.createFile(tempRoot.resolve("badname.log")).toFile();
        FileFilterUtil.extractCounter(f, "log-(\\d+)\\.log");
    }

    @Test(expected = NumberFormatException.class)
    public void testExtractCounter_nonNumericGroup() throws IOException {
        File f = Files.createFile(tempRoot.resolve("log-XYZ.log")).toFile();
        // The regex matches but group 1 is non‑numeric → parseInt throws NumberFormatException
        FileFilterUtil.extractCounter(f, "log-([A-Z]+)\\.log");
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for slashify                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSlashify_simpleBackslashes() {
        String input = "C:\\temp\\folder\\file.txt";
        String expected = "C:/temp/folder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(input));
    }

    @Test
    public void testSlashify_noBackslashes() {
        String input = "already/clean/path";
        assertEquals(input, FileFilterUtil.slashify(input));
    }

    @Test
    public void testSlashify_mixedSeparators() {
        String input = "C:\\temp/dual\\mix/";
        String expected = "C:/temp/dual/mix/";
        assertEquals(expected, FileFilterUtil.slashify(input));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for removeEmptyParentDirectories                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRemoveEmptyParentDirectories_deletesOneLevel() throws IOException {
        // /tmpRoot/level1/level2/file.txt   (level2 will become empty after deletion)
        File level1 = Files.createDirectory(tempRoot.resolve("level1")).toFile();
        File level2 = Files.createDirectory(tempRoot.resolve("level1/level2")).toFile();
        File file = Files.createFile(tempRoot.resolve("level1/level2/file.txt")).toFile();

        // Delete the file → level2 becomes empty
        assertTrue(file.delete());

        // Invoke removal starting from the former file location
        FileFilterUtil.removeEmptyParentDirectories(file, 0);

        assertFalse("level2 should have been deleted", level2.exists());
        assertTrue("level1 should still exist (non‑empty after removal)", level1.isDirectory());
    }

    @Test
    public void testRemoveEmptyParentDirectories_recursesUpToThreeLevels() throws IOException {
        // Build 4 nested empty directories, but the method should stop after 3 deletions
        File d1 = Files.createDirectory(tempRoot.resolve("d1")).toFile();
        File d2 = Files.createDirectory(tempRoot.resolve("d1/d2")).toFile();
        File d3 = Files.createDirectory(tempRoot.resolve("d1/d2/d3")).toFile();
        File d4 = Files.createDirectory(tempRoot.resolve("d1/d2/d3/d4")).toFile();

        // Starting point is a dummy file inside d4 (the file itself does not need to exist)
        File dummy = new File(d4, "dummy.txt");

        // All four directories are empty; call removal
        FileFilterUtil.removeEmptyParentDirectories(dummy, 0);

        // d4, d3, d2 should be deleted (3 levels). d1 must remain.
        assertFalse(d4.exists());
        assertFalse(d3.exists());
        assertFalse(d2.exists());
        assertTrue(d1.isDirectory());
    }

    @Test
    public void testRemoveEmptyParentDirectories_stopsWhenParentNotEmpty() throws IOException {
        // d1/ (contains a file) -> d2/ (empty) -> dummy file
        File d1 = Files.createDirectory(tempRoot.resolve("d1")).toFile();
        Files.createFile(tempRoot.resolve("d1/keep.txt"));
        File d2 = Files.createDirectory(tempRoot.resolve("d1/d2")).toFile();
        File dummy = new File(d2, "dummy.txt");

        // d2 is empty, but its parent d1 is not. Only d2 should be removed.
        FileFilterUtil.removeEmptyParentDirectories(dummy, 0);

        assertFalse(d2.exists());
        assertTrue(d1.isDirectory());
    }

    @Test
    public void testRemoveEmptyParentDirectories_recursivityLimitZero() throws IOException {
        // Ensure that a recursivityCount >=3 results in immediate return.
        File d1 = Files.createDirectory(tempRoot.resolve("d1")).toFile();
        File d2 = Files.createDirectory(tempRoot.resolve("d1/d2")).toFile();
        File dummy = new File(d2, "dummy.txt");

        // Manually invoke with recursivityCount = 3
        FileFilterUtil.removeEmptyParentDirectories(dummy, 3);

        // No directories should have been deleted.
        assertTrue(d1.isDirectory());
        assertTrue(d2.isDirectory());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional edge‑case tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFilesInFolderMatchingStemRegex_regexWithoutGroup() throws IOException {
        // The method does not require a capturing group for listing,
        // but subsequent methods (e.g., extractCounter) would fail.
        File dir = Files.createDirectory(tempRoot.resolve("misc")).toFile();
        Files.createFile(tempRoot.resolve("misc/a.txt"));
        Files.createFile(tempRoot.resolve("misc/b.txt"));

        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, ".*\\.txt");
        assertThat(matches, arrayWithSize(2));
    }

    @Test
    public void testExtractCounter_nullFileThrowsNPE() {
        try {
            FileFilterUtil.extractCounter(null, ".*");
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testExtractCounter_nullRegexThrowsPatternSyntaxException() throws IOException {
        File f = Files.createFile(tempRoot.resolve("any.txt")).toFile();
        try {
            FileFilterUtil.extractCounter(f, null);
            fail("Expected NullPointerException or PatternSyntaxException");
        } catch (NullPointerException | java.util.regex.PatternSyntaxException ignored) {
        }
    }
}
