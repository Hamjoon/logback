package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

/**
 * Comprehensive JUnit 4 test suite for {@link FileFilterUtil}.
 */
public class FileFilterUtilTest {

    // ------------------------------------------------------------------------
    // Helper methods for creating temporary files / directories
    // ------------------------------------------------------------------------

    private File createTempDirectory(String prefix) throws IOException {
        File temp = File.createTempFile(prefix, "");
        assertTrue("Temp file should be deleted", temp.delete());
        assertTrue("Temp directory should be created", temp.mkdir());
        temp.deleteOnExit();
        return temp;
    }

    private File createTempFile(File dir, String name) throws IOException {
        File f = new File(dir, name);
        assertTrue("File should be created", f.createNewFile());
        f.deleteOnExit();
        return f;
    }

    // ------------------------------------------------------------------------
    // Tests for sortFileArrayByName and reverseSortFileArrayByName
    // ------------------------------------------------------------------------

    @Test
    public void testSortFileArrayByName() throws IOException {
        File dir = createTempDirectory("sortTest");
        File fC = createTempFile(dir, "c.txt");
        File fA = createTempFile(dir, "a.txt");
        File fB = createTempFile(dir, "b.txt");

        File[] unsorted = new File[] { fC, fA, fB };
        FileFilterUtil.sortFileArrayByName(unsorted);

        assertArrayEquals(new File[] { fA, fB, fC }, unsorted);
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File dir = createTempDirectory("revSortTest");
        File f1 = createTempFile(dir, "1.log");
        File f3 = createTempFile(dir, "3.log");
        File f2 = createTempFile(dir, "2.log");

        File[] unsorted = new File[] { f1, f2, f3 };
        FileFilterUtil.reverseSortFileArrayByName(unsorted);

        assertArrayEquals(new File[] { f3, f2, f1 }, unsorted);
    }

    // ------------------------------------------------------------------------
    // Tests for afterLastSlash
    // ------------------------------------------------------------------------

    @Test
    public void testAfterLastSlash_WithSlash() {
        String input = "/var/log/app.log";
        assertEquals("app.log", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_NoSlash() {
        String input = "plainfilename";
        assertEquals("plainfilename", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_MultipleSlashes() {
        String input = "/a/b/c/d.txt";
        assertEquals("d.txt", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_EndsWithSlash() {
        String input = "/path/ending/";
        assertEquals("", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_EmptyString() {
        assertEquals("", FileFilterUtil.afterLastSlash(""));
    }

    // ------------------------------------------------------------------------
    // Tests for isEmptyDirectory
    // ------------------------------------------------------------------------

    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = createTempDirectory("emptyDir");
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NotEmpty() throws IOException {
        File dir = createTempDirectory("notEmptyDir");
        createTempFile(dir, "someFile.txt");
        assertFalse(FileFilterUtil.isEmptyDirectory(dir));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File file = createTempFile(createTempDirectory("parentDir"), "regular.txt");
        FileFilterUtil.isEmptyDirectory(file);
    }

    // ------------------------------------------------------------------------
    // Tests for filesInFolderMatchingStemRegex
    // ------------------------------------------------------------------------

    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NonExistingOrNotDirectory() {
        File notDir = new File("someNonExistingPath");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(notDir, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_MatchingFiles() throws IOException {
        File dir = createTempDirectory("regexMatch");
        createTempFile(dir, "log-1.txt");
        createTempFile(dir, "log-2.txt");
        createTempFile(dir, "other.log");

        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "log-(\\d+)\\.txt");
        assertEquals(2, matches.length);
        // Ensure both expected files are present
        String[] names = new String[] { matches[0].getName(), matches[1].getName() };
        assertThat(Arrays.asList(names), Matchers.containsInAnyOrder("log-1.txt", "log-2.txt"));
    }

    // ------------------------------------------------------------------------
    // Tests for extractCounter and findHighestCounter
    // ------------------------------------------------------------------------

    @Test
    public void testExtractCounter_Valid() throws IOException {
        File dir = createTempDirectory("extractCounter");
        File f = createTempFile(dir, "data-42.log");
        int counter = FileFilterUtil.extractCounter(f, "data-(\\d+)\\.log");
        assertEquals(42, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NoMatch() throws IOException {
        File dir = createTempDirectory("extractNoMatch");
        File f = createTempFile(dir, "badname.log");
        FileFilterUtil.extractCounter(f, "good-(\\d+)\\.log");
    }

    @Test
    public void testFindHighestCounter_MultipleFiles() throws IOException {
        File dir = createTempDirectory("findHighest");
        File f1 = createTempFile(dir, "file-5.txt");
        File f2 = createTempFile(dir, "file-12.txt");
        File f3 = createTempFile(dir, "file-3.txt");

        File[] array = new File[] { f1, f2, f3 };
        int max = FileFilterUtil.findHighestCounter(array, "file-(\\d+)\\.txt");
        assertEquals(12, max);
    }

    @Test
    public void testFindHighestCounter_EmptyArray() {
        File[] empty = new File[0];
        int max = FileFilterUtil.findHighestCounter(empty, "any-(\\d+)");
        // Since no files are examined, max stays at Integer.MIN_VALUE
        assertEquals(Integer.MIN_VALUE, max);
    }

    // ------------------------------------------------------------------------
    // Tests for slashify
    // ------------------------------------------------------------------------

    @Test
    public void testSlashify_ConvertsBackslashes() {
        String windowsPath = "C:\\temp\\folder\\file.txt";
        String expected = "C:/temp/folder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(windowsPath));
    }

    @Test
    public void testSlashify_NoBackslashes() {
        String unixPath = "/var/log/app.log";
        assertEquals(unixPath, FileFilterUtil.slashify(unixPath));
    }

    @Test
    public void testSlashify_MixedSeparators() {
        String mixed = "C:\\temp/inner\\file";
        String expected = "C:/temp/inner/file";
        assertEquals(expected, FileFilterUtil.slashify(mixed));
    }

    // ------------------------------------------------------------------------
    // Tests for removeEmptyParentDirectories
    // ------------------------------------------------------------------------

    @Test
    public void testRemoveEmptyParentDirectories_RemovesUpToThreeLevels() throws IOException {
        // Build a 4‑level directory tree: base/level1/level2/level3/leaf
        File base = createTempDirectory("removeEmptyBase");
        File level1 = new File(base, "level1");
        assertTrue(level1.mkdir());
        File level2 = new File(level1, "level2");
        assertTrue(level2.mkdir());
        File level3 = new File(level2, "level3");
        assertTrue(level3.mkdir());
        File leaf = new File(level3, "leaf.txt");
        assertTrue(leaf.createNewFile());

        // Delete the leaf file, then invoke the utility.
        assertTrue(leaf.delete());

        // After removal, level3, level2, and level1 should be deleted (3 levels),
        // but base must remain.
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        assertFalse("level3 should be deleted", level3.exists());
        assertFalse("level2 should be deleted", level2.exists());
        assertFalse("level1 should be deleted", level1.exists());
        assertTrue("base directory must still exist", base.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_StopsAtRecursivityLimit() throws IOException {
        // Build a 5‑level directory tree: base/dir1/dir2/dir3/dir4/leaf
        File base = createTempDirectory("limitBase");
        File dir1 = new File(base, "dir1");
        assertTrue(dir1.mkdir());
        File dir2 = new File(dir1, "dir2");
        assertTrue(dir2.mkdir());
        File dir3 = new File(dir2, "dir3");
        assertTrue(dir3.mkdir());
        File dir4 = new File(dir3, "dir4");
        assertTrue(dir4.mkdir());
        File leaf = new File(dir4, "leaf.log");
        assertTrue(leaf.createNewFile());

        // Delete leaf and invoke removal.
        assertTrue(leaf.delete());
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        // Recursivity limit is 3, so dir4, dir3, dir2 should be removed,
        // but dir1 must stay (it is the 4th level up).
        assertFalse(dir4.exists());
        assertFalse(dir3.exists());
        assertFalse(dir2.exists());
        assertTrue("dir1 must remain because of recursivity limit", dir1.exists());
        assertTrue(base.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_NonEmptyAncestorStopsDeletion() throws IOException {
        // base/parent/child (child empty, parent contains a file)
        File base = createTempDirectory("nonEmptyBase");
        File parent = new File(base, "parent");
        assertTrue(parent.mkdir());
        File child = new File(parent, "child");
        assertTrue(child.mkdir());
        File sibling = createTempFile(parent, "keep.txt");

        // Delete child directory (make it empty) and attempt removal.
        assertTrue(child.delete());

        // The child directory is now empty; its parent contains a file,
        // so only the child should be removed.
        FileFilterUtil.removeEmptyParentDirectories(child, 0);

        assertFalse("child should be removed", child.exists());
        assertTrue("parent must stay because it is not empty", parent.exists());

        // Cleanup
        sibling.delete();
    }

    // ------------------------------------------------------------------------
    // Utility assertion helper
    // ------------------------------------------------------------------------

    private void assertArrayEquals(File[] expected, File[] actual) {
        assertEquals("Array length differs", expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Element at index " + i + " differs", expected[i].getName(), actual[i].getName());
        }
    }
}
