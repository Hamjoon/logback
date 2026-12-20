package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class FileFilterUtilTest {

    private List<File> tempFilesAndDirs = new ArrayList<>();

    /** Helper to create a temporary directory that will be deleted after the test. */
    private File createTempDir(String prefix) throws IOException {
        File temp = File.createTempFile(prefix, "");
        if (!temp.delete()) {
            throw new IOException("Could not delete temp file: " + temp.getAbsolutePath());
        }
        if (!temp.mkdir()) {
            throw new IOException("Could not create temp directory: " + temp.getAbsolutePath());
        }
        tempFilesAndDirs.add(temp);
        return temp;
    }

    /** Helper to create a temporary file inside a given directory. */
    private File createTempFile(File dir, String name) throws IOException {
        File f = new File(dir, name);
        if (!f.createNewFile()) {
            throw new IOException("Could not create temp file: " + f.getAbsolutePath());
        }
        tempFilesAndDirs.add(f);
        return f;
    }

    @After
    public void cleanUp() {
        // Delete in reverse order to avoid trying to delete non‑empty directories.
        for (int i = tempFilesAndDirs.size() - 1; i >= 0; i--) {
            File f = tempFilesAndDirs.get(i);
            if (f.exists()) {
                f.delete();
            }
        }
        tempFilesAndDirs.clear();
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for sortFileArrayByName                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSortFileArrayByName() throws IOException {
        File dir = createTempDir("sortTest");
        File fB = createTempFile(dir, "b.txt");
        File fA = createTempFile(dir, "a.txt");
        File fC = createTempFile(dir, "c.txt");

        File[] unsorted = new File[] { fB, fC, fA };
        FileFilterUtil.sortFileArrayByName(unsorted);

        assertArrayEquals(new File[] { fA, fB, fC }, unsorted);
    }

    @Test
    public void testSortFileArrayByName_EmptyArray() {
        File[] empty = new File[0];
        // Should not throw any exception
        FileFilterUtil.sortFileArrayByName(empty);
        assertEquals(0, empty.length);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for reverseSortFileArrayByName                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File dir = createTempDir("revSortTest");
        File f1 = createTempFile(dir, "1.log");
        File f2 = createTempFile(dir, "2.log");
        File f3 = createTempFile(dir, "10.log");

        File[] unsorted = new File[] { f2, f1, f3 };
        FileFilterUtil.reverseSortFileArrayByName(unsorted);

        assertArrayEquals(new File[] { f3, f2, f1 }, unsorted);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for afterLastSlash                                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAfterLastSlash_NoSlash() {
        assertEquals("filename.txt", FileFilterUtil.afterLastSlash("filename.txt"));
    }

    @Test
    public void testAfterLastSlash_WithSlash() {
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/path/to/file.txt"));
    }

    @Test
    public void testAfterLastSlash_TrailingSlash() {
        assertEquals("", FileFilterUtil.afterLastSlash("/path/to/"));
    }

    @Test
    public void testAfterLastSlash_MultipleSlashes() {
        assertEquals("last", FileFilterUtil.afterLastSlash("a/b/c/last"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for isEmptyDirectory                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = createTempDir("emptyDir");
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NotEmpty() throws IOException {
        File dir = createTempDir("notEmptyDir");
        createTempFile(dir, "someFile.txt");
        assertFalse(FileFilterUtil.isEmptyDirectory(dir));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File file = createTempFile(createTempDir("parent"), "regular.txt");
        // The method must throw because the argument is not a directory.
        FileFilterUtil.isEmptyDirectory(file);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for filesInFolderMatchingStemRegex                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testFilesInFolderMatchingStemRegex_MatchingFiles() throws IOException {
        File dir = createTempDir("regexMatch");
        createTempFile(dir, "log-1.txt");
        createTempFile(dir, "log-2.txt");
        createTempFile(dir, "other.txt");

        String regex = "log-(\\d+)\\.txt";
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);

        assertNotNull(matches);
        assertEquals(2, matches.length);
        // verify that both expected files are present
        List<String> names = new ArrayList<>();
        for (File f : matches) {
            names.add(f.getName());
        }
        assertTrue(names.contains("log-1.txt"));
        assertTrue(names.contains("log-2.txt"));
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NoDirectory() throws IOException {
        File file = createTempFile(createTempDir("parent"), "notADir.txt");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(file, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for findHighestCounter                                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testFindHighestCounter_MultipleFiles() throws IOException {
        File dir = createTempDir("counterTest");
        File f1 = createTempFile(dir, "log-10.txt");
        File f2 = createTempFile(dir, "log-3.txt");
        File f3 = createTempFile(dir, "log-7.txt");

        File[] files = new File[] { f1, f2, f3 };
        int highest = FileFilterUtil.findHighestCounter(files, "log-(\\d+)\\.txt");
        assertEquals(10, highest);
    }

    @Test
    public void testFindHighestCounter_EmptyArray() {
        int highest = FileFilterUtil.findHighestCounter(new File[0], ".*");
        assertEquals(Integer.MIN_VALUE, highest);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for extractCounter                                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExtractCounter_Valid() throws IOException {
        File dir = createTempDir("extractTest");
        File f = createTempFile(dir, "backup-42.log");
        int counter = FileFilterUtil.extractCounter(f, "backup-(\\d+)\\.log");
        assertEquals(42, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NoMatch() throws IOException {
        File dir = createTempDir("extractNoMatch");
        File f = createTempFile(dir, "nomatch.txt");
        // The regex does not match the file name, should throw.
        FileFilterUtil.extractCounter(f, "log-(\\d+)\\.txt");
    }

    @Test(expected = NumberFormatException.class)
    public void testExtractCounter_NonNumericGroup() throws IOException {
        File dir = createTempDir("extractNonNumeric");
        File f = createTempFile(dir, "log-abc.txt");
        // Group captures "abc" which cannot be parsed as int.
        FileFilterUtil.extractCounter(f, "log-(\\w+)\\.txt");
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for slashify                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSlashify_MixedSeparators() {
        String input = "C:\\temp\\folder/file\\name";
        String expected = "C:/temp/folder/file/name";
        assertEquals(expected, FileFilterUtil.slashify(input));
    }

    @Test
    public void testSlashify_NoBackslashes() {
        String input = "already/clean/path";
        assertEquals(input, FileFilterUtil.slashify(input));
    }

    @Test
    public void testSlashify_EmptyString() {
        assertEquals("", FileFilterUtil.slashify(""));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for removeEmptyParentDirectories                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testRemoveEmptyParentDirectories_DeletesEmptyChain() throws IOException {
        // Build /tmp/level0/level1/level2
        File level0 = createTempDir("lvl0");
        File level1 = new File(level0, "lvl1");
        assertTrue(level1.mkdir());
        tempFilesAndDirs.add(level1);
        File level2 = new File(level1, "lvl2");
        assertTrue(level2.mkdir());
        tempFilesAndDirs.add(level2);

        // Create a file inside the deepest directory.
        File leaf = createTempFile(level2, "leaf.txt");
        // Delete the leaf file to make the chain empty.
        assertTrue(leaf.delete());

        // Invoke the method – it should delete lvl2, lvl1 and lvl0 (max 3 levels).
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        assertFalse(level2.exists());
        assertFalse(level1.exists());
        assertFalse(level0.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_StopsAtRecursionLimit() throws IOException {
        // Build a chain of 4 levels: root/dir1/dir2/dir3/dir4
        File root = createTempDir("root");
        File dir1 = new File(root, "d1");
        assertTrue(dir1.mkdir()); tempFilesAndDirs.add(dir1);
        File dir2 = new File(dir1, "d2");
        assertTrue(dir2.mkdir()); tempFilesAndDirs.add(dir2);
        File dir3 = new File(dir2, "d3");
        assertTrue(dir3.mkdir()); tempFilesAndDirs.add(dir3);
        File dir4 = new File(dir3, "d4");
        assertTrue(dir4.mkdir()); tempFilesAndDirs.add(dir4);

        // Create a leaf file inside dir4 and delete it.
        File leaf = createTempFile(dir4, "leaf.txt");
        assertTrue(leaf.delete());

        // Recursivity count starts at 0, limit is 3 – only dir4, dir3, dir2 should be removed.
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        assertFalse(dir4.exists());   // level 4 removed
        assertFalse(dir3.exists());   // level 3 removed
        assertFalse(dir2.exists());   // level 2 removed
        assertTrue(dir1.exists());    // level 1 remains (recursion limit reached)
        assertTrue(root.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_DoNotDeleteNonEmptyParent() throws IOException {
        File root = createTempDir("nonEmptyRoot");
        File child = new File(root, "child");
        assertTrue(child.mkdir()); tempFilesAndDirs.add(child);
        // Add a file inside child so it is not empty.
        File inner = createTempFile(child, "inner.txt");
        // Create a leaf file inside child and delete it.
        File leaf = createTempFile(child, "leaf.txt");
        assertTrue(leaf.delete());

        // Call the method – child should NOT be deleted because it still contains inner.txt.
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        assertTrue(child.exists());
        assertTrue(inner.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_RecursivityCountTooHigh() throws IOException {
        File root = createTempDir("highRecursivity");
        File child = new File(root, "child");
        assertTrue(child.mkdir()); tempFilesAndDirs.add(child);
        File leaf = createTempFile(child, "leaf.txt");
        assertTrue(leaf.delete());

        // Pass recursivityCount = 3 (already at limit); nothing should happen.
        FileFilterUtil.removeEmptyParentDirectories(leaf, 3);
        assertTrue(child.exists());
    }
}
