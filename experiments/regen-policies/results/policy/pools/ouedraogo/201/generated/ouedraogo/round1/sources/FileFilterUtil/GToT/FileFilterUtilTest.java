package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

/**
 * Comprehensive JUnit 4 test suite for {@link FileFilterUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal behaviour of each public method</li>
 *   <li>edge cases (empty inputs, nulls, unusual strings)</li>
 *   <li>exceptional situations (illegal arguments, regex mismatches)</li>
 *   <li>recursive directory cleanup respecting the 3‑level limit</li>
 * </ul>
 */
public class FileFilterUtilTest {

    // -------------------------------------------------------------------------
    // Helper fields & methods for temporary file system structures
    // -------------------------------------------------------------------------

    private File tempRoot;

    @Before
    public void setUp() throws IOException {
        // Create a unique temporary directory for each test class execution.
        tempRoot = File.createTempFile("FileFilterUtilTest", "");
        assertTrue(tempRoot.delete()); // delete the file placeholder
        assertTrue(tempRoot.mkdir());
    }

    @After
    public void tearDown() {
        deleteRecursively(tempRoot);
    }

    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    // -------------------------------------------------------------------------
    // Tests for sortFileArrayByName & reverseSortFileArrayByName
    // -------------------------------------------------------------------------

    @Test
    public void testSortFileArrayByName_basic() {
        File a = new File(tempRoot, "a.txt");
        File c = new File(tempRoot, "c.txt");
        File b = new File(tempRoot, "b.txt");
        File[] array = new File[] { c, a, b };

        FileFilterUtil.sortFileArrayByName(array);
        assertArrayEquals(new File[] { a, b, c }, array);
    }

    @Test
    public void testSortFileArrayByName_emptyArray() {
        File[] empty = new File[0];
        FileFilterUtil.sortFileArrayByName(empty);
        assertEquals(0, empty.length);
    }

    @Test
    public void testReverseSortFileArrayByName_basic() {
        File a = new File(tempRoot, "a.txt");
        File c = new File(tempRoot, "c.txt");
        File b = new File(tempRoot, "b.txt");
        File[] array = new File[] { a, b, c };

        FileFilterUtil.reverseSortFileArrayByName(array);
        assertArrayEquals(new File[] { c, b, a }, array);
    }

    @Test
    public void testReverseSortFileArrayByName_singleElement() {
        File only = new File(tempRoot, "only.txt");
        File[] array = new File[] { only };
        FileFilterUtil.reverseSortFileArrayByName(array);
        assertArrayEquals(new File[] { only }, array);
    }

    // -------------------------------------------------------------------------
    // Tests for afterLastSlash
    // -------------------------------------------------------------------------

    @Test
    public void testAfterLastSlash_noSlash() {
        assertEquals("filename.txt", FileFilterUtil.afterLastSlash("filename.txt"));
    }

    @Test
    public void testAfterLastSlash_withMultipleSlashes() {
        String path = "/var/log/app/2021/12/31/logfile.log";
        assertEquals("logfile.log", FileFilterUtil.afterLastSlash(path));
    }

    @Test
    public void testAfterLastSlash_trailingSlash() {
        assertEquals("", FileFilterUtil.afterLastSlash("some/dir/"));
    }

    // -------------------------------------------------------------------------
    // Tests for isEmptyDirectory
    // -------------------------------------------------------------------------

    @Test
    public void testIsEmptyDirectory_true() {
        File emptyDir = new File(tempRoot, "empty");
        assertTrue(emptyDir.mkdir());
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_false() throws IOException {
        File nonEmpty = new File(tempRoot, "nonEmpty");
        assertTrue(nonEmpty.mkdir());
        File child = new File(nonEmpty, "child.txt");
        assertTrue(child.createNewFile());
        assertFalse(FileFilterUtil.isEmptyDirectory(nonEmpty));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_notDirectoryThrows() throws IOException {
        File regularFile = new File(tempRoot, "regular.txt");
        assertTrue(regularFile.createNewFile());
        FileFilterUtil.isEmptyDirectory(regularFile);
    }

    // -------------------------------------------------------------------------
    // Tests for filesInFolderMatchingStemRegex
    // -------------------------------------------------------------------------

    @Test
    public void testFilesInFolderMatchingStemRegex_nullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_nonExisting() {
        File nonExisting = new File(tempRoot, "doesNotExist");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(nonExisting, ".*");
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_notDirectory() throws IOException {
        File regular = new File(tempRoot, "file.txt");
        assertTrue(regular.createNewFile());
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(regular, ".*");
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_matches() throws IOException {
        File folder = new File(tempRoot, "logs");
        assertTrue(folder.mkdir());

        File f1 = new File(folder, "app-2021.log");
        File f2 = new File(folder, "app-2022.log");
        File f3 = new File(folder, "readme.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // stemRegex captures the year as group 1
        String stemRegex = "app-(\\d{4})\\.log";
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(folder, stemRegex);
        assertThat(Arrays.asList(matches), containsInAnyOrder(f1, f2));
        assertEquals(2, matches.length);
    }

    // -------------------------------------------------------------------------
    // Tests for findHighestCounter
    // -------------------------------------------------------------------------

    @Test
    public void testFindHighestCounter_normal() throws IOException {
        File folder = new File(tempRoot, "counters");
        assertTrue(folder.mkdir());

        // Files named like "file-001.txt", "file-42.txt"
        File f1 = new File(folder, "file-001.txt");
        File f2 = new File(folder, "file-42.txt");
        File f3 = new File(folder, "file-7.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        File[] array = new File[] { f1, f2, f3 };
        int highest = FileFilterUtil.findHighestCounter(array, "file-(\\d+)\\.txt");
        assertEquals(42, highest);
    }

    @Test
    public void testFindHighestCounter_emptyArray() {
        File[] empty = new File[0];
        int highest = FileFilterUtil.findHighestCounter(empty, ".*");
        assertEquals(Integer.MIN_VALUE, highest);
    }

    // -------------------------------------------------------------------------
    // Tests for extractCounter
    // -------------------------------------------------------------------------

    @Test
    public void testExtractCounter_valid() {
        File dummy = new File("file-123.log");
        int counter = FileFilterUtil.extractCounter(dummy, "file-(\\d+)\\.log");
        assertEquals(123, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_noMatchThrows() {
        File dummy = new File("unrelated.txt");
        FileFilterUtil.extractCounter(dummy, "file-(\\d+)\\.log");
    }

    @Test(expected = NumberFormatException.class)
    public void testExtractCounter_invalidNumberFormatThrows() {
        File dummy = new File("file-abc.log");
        FileFilterUtil.extractCounter(dummy, "file-(\\w+)\\.log");
    }

    // -------------------------------------------------------------------------
    // Tests for slashify
    // -------------------------------------------------------------------------

    @Test
    public void testSlashify_replacesBackslashes() {
        String input = "C:\\temp\\folder\\file.txt";
        String expected = "C:/temp/folder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(input));
    }

    @Test
    public void testSlashify_noBackslashes() {
        String input = "/already/forward/slash";
        assertEquals(input, FileFilterUtil.slashify(input));
    }

    // -------------------------------------------------------------------------
    // Tests for removeEmptyParentDirectories
    // -------------------------------------------------------------------------

    @Test
    public void testRemoveEmptyParentDirectories_deletesEmptyParents() throws IOException {
        // Build a three‑level hierarchy: root/tmp/level1/level2/target.txt
        File level1 = new File(tempRoot, "level1");
        File level2 = new File(level1, "level2");
        assertTrue(level2.mkdirs());

        File target = new File(level2, "target.txt");
        assertTrue(target.createNewFile());

        // Delete the file so that level2 becomes empty, then invoke cleanup.
        assertTrue(target.delete());

        FileFilterUtil.removeEmptyParentDirectories(target, 0);

        // level2 and level1 should be removed, but tempRoot stays.
        assertFalse(level2.exists());
        assertFalse(level1.exists());
        assertTrue(tempRoot.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_respectsRecursivityLimit() throws IOException {
        // Build a four‑level hierarchy to exceed the 3‑level limit.
        File l1 = new File(tempRoot, "l1");
        File l2 = new File(l1, "l2");
        File l3 = new File(l2, "l3");
        File l4 = new File(l3, "l4");
        assertTrue(l4.mkdirs());

        File target = new File(l4, "file.txt");
        assertTrue(target.createNewFile());

        // Delete the file, making l4 empty.
        assertTrue(target.delete());

        // Run cleanup starting from the file we just deleted.
        FileFilterUtil.removeEmptyParentDirectories(target, 0);

        // l4, l3, and l2 should be removed (three levels), l1 must remain.
        assertFalse(l4.exists());
        assertFalse(l3.exists());
        assertFalse(l2.exists());
        assertTrue(l1.exists());
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks (null handling, NPE expectations)
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testSortFileArrayByName_nullArrayThrows() {
        FileFilterUtil.sortFileArrayByName(null);
    }

    @Test(expected = NullPointerException.class)
    public void testReverseSortFileArrayByName_nullArrayThrows() {
        FileFilterUtil.reverseSortFileArrayByName(null);
    }
}
