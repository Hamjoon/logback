package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileFilterUtilTest {

    private File tempRoot;

    @Before
    public void setUp() throws IOException {
        // create a dedicated temporary directory for all tests
        tempRoot = File.createTempFile("FileFilterUtilTestRoot", "");
        assertTrue(tempRoot.delete());
        assertTrue(tempRoot.mkdir());
        tempRoot.deleteOnExit();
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
    // sortFileArrayByName & reverseSortFileArrayByName
    // -------------------------------------------------------------------------

    @Test
    public void testSortFileArrayByName_ascendingOrder() throws IOException {
        File a = new File(tempRoot, "a.txt");
        File c = new File(tempRoot, "c.txt");
        File b = new File(tempRoot, "b.txt");
        assertTrue(a.createNewFile());
        assertTrue(b.createNewFile());
        assertTrue(c.createNewFile());

        File[] unsorted = new File[]{c, a, b};
        FileFilterUtil.sortFileArrayByName(unsorted);
        File[] expected = new File[]{a, b, c};
        assertArrayEquals("Files should be sorted alphabetically ascending", expected, unsorted);
    }

    @Test
    public void testReverseSortFileArrayByName_descendingOrder() throws IOException {
        File a = new File(tempRoot, "a.log");
        File b = new File(tempRoot, "b.log");
        File c = new File(tempRoot, "c.log");
        assertTrue(a.createNewFile());
        assertTrue(b.createNewFile());
        assertTrue(c.createNewFile());

        File[] unsorted = new File[]{a, c, b};
        FileFilterUtil.reverseSortFileArrayByName(unsorted);
        File[] expected = new File[]{c, b, a};
        assertArrayEquals("Files should be sorted alphabetically descending", expected, unsorted);
    }

    // -------------------------------------------------------------------------
    // afterLastSlash
    // -------------------------------------------------------------------------

    @Test
    public void testAfterLastSlash_WithSlash() {
        String input = "/var/log/app/2021-01-01.log";
        String result = FileFilterUtil.afterLastSlash(input);
        assertEquals("2021-01-01.log", result);
    }

    @Test
    public void testAfterLastSlash_NoSlash() {
        String input = "plainfilename.txt";
        String result = FileFilterUtil.afterLastSlash(input);
        assertEquals(input, result);
    }

    @Test
    public void testAfterLastSlash_MultipleSlashes() {
        String input = "a/b/c/d/e.txt";
        String result = FileFilterUtil.afterLastSlash(input);
        assertEquals("e.txt", result);
    }

    // -------------------------------------------------------------------------
    // isEmptyDirectory
    // -------------------------------------------------------------------------

    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = new File(tempRoot, "empty");
        assertTrue(emptyDir.mkdir());
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NotEmpty() throws IOException {
        File notEmpty = new File(tempRoot, "notEmpty");
        assertTrue(notEmpty.mkdir());
        File child = new File(notEmpty, "child.txt");
        assertTrue(child.createNewFile());
        assertFalse(FileFilterUtil.isEmptyDirectory(notEmpty));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File regularFile = new File(tempRoot, "regular.txt");
        assertTrue(regularFile.createNewFile());
        FileFilterUtil.isEmptyDirectory(regularFile);
    }

    // -------------------------------------------------------------------------
    // filesInFolderMatchingStemRegex
    // -------------------------------------------------------------------------

    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NotExistingOrNotDirectory() {
        File notExisting = new File(tempRoot, "doesNotExist");
        File[] result1 = FileFilterUtil.filesInFolderMatchingStemRegex(notExisting, ".*");
        assertEquals(0, result1.length);

        File regularFile = new File(tempRoot, "regular.txt");
        try {
            assertTrue(regularFile.createNewFile());
        } catch (IOException e) {
            fail("Unable to create regular file");
        }
        File[] result2 = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertEquals(0, result2.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_Matching() throws IOException {
        File folder = new File(tempRoot, "logs");
        assertTrue(folder.mkdir());

        // create files: app-1.log, app-2.log, other.txt
        File f1 = new File(folder, "app-1.log");
        File f2 = new File(folder, "app-2.log");
        File f3 = new File(folder, "other.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // stem regex with a capturing group for the counter (used later by other methods)
        String stemRegex = "app-(\\d+)\\.log";

        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(folder, stemRegex);
        // order is not guaranteed by listFiles, so sort for assertion
        Arrays.sort(matches, (o1, o2) -> o1.getName().compareTo(o2.getName()));
        assertThat(matches, arrayWithSize(2));
        assertEquals("app-1.log", matches[0].getName());
        assertEquals("app-2.log", matches[1].getName());
    }

    // -------------------------------------------------------------------------
    // findHighestCounter & extractCounter
    // -------------------------------------------------------------------------

    @Test
    public void testExtractCounter_Valid() throws IOException {
        File file = new File(tempRoot, "backup-42.zip");
        assertTrue(file.createNewFile());

        int counter = FileFilterUtil.extractCounter(file, "backup-(\\d+)\\.zip");
        assertEquals(42, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NotMatching() throws IOException {
        File file = new File(tempRoot, "invalid-name.zip");
        assertTrue(file.createNewFile());

        FileFilterUtil.extractCounter(file, "backup-(\\d+)\\.zip");
    }

    @Test
    public void testFindHighestCounter_MultipleFiles() throws IOException {
        File folder = new File(tempRoot, "archive");
        assertTrue(folder.mkdir());

        File f1 = new File(folder, "log-3.txt");
        File f2 = new File(folder, "log-15.txt");
        File f3 = new File(folder, "log-7.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        File[] array = new File[]{f1, f2, f3};
        int highest = FileFilterUtil.findHighestCounter(array, "log-(\\d+)\\.txt");
        assertEquals(15, highest);
    }

    @Test
    public void testFindHighestCounter_EmptyArray() {
        File[] empty = new File[0];
        int highest = FileFilterUtil.findHighestCounter(empty, "any-(\\d+)\\.txt");
        assertEquals(Integer.MIN_VALUE, highest);
    }

    // -------------------------------------------------------------------------
    // slashify
    // -------------------------------------------------------------------------

    @Test
    public void testSlashify_ReplacesBackslashes() {
        String windowsPath = "C:\\temp\\folder\\file.txt";
        String expected = "C:/temp/folder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(windowsPath));
    }

    @Test
    public void testSlashify_NoBackslashes() {
        String alreadyFine = "/unix/style/path";
        assertEquals(alreadyFine, FileFilterUtil.slashify(alreadyFine));
    }

    // -------------------------------------------------------------------------
    // removeEmptyParentDirectories
    // -------------------------------------------------------------------------

    @Test
    public void testRemoveEmptyParentDirectories_RemovesUpToThreeLevels() throws IOException {
        // Build 3 nested empty directories: level3/level2/level1
        File level3 = new File(tempRoot, "level3");
        File level2 = new File(level3, "level2");
        File level1 = new File(level2, "level1");
        assertTrue(level1.mkdirs());

        // Create a file inside level1 and then delete it, leaving a chain of empty dirs
        File leafFile = new File(level1, "data.txt");
        assertTrue(leafFile.createNewFile());
        assertTrue(leafFile.delete());

        // Invoke the helper on the (now non‑existent) file with recursion count 0
        FileFilterUtil.removeEmptyParentDirectories(leafFile, 0);

        // All three directories should have vanished
        assertFalse(level1.exists());
        assertFalse(level2.exists());
        assertFalse(level3.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_DoesNotDeleteNonEmptyParent() throws IOException {
        // Build 2 levels: top/inner
        File top = new File(tempRoot, "top");
        File inner = new File(top, "inner");
        assertTrue(inner.mkdirs());

        // Create a file inside 'top' (so 'top' is not empty)
        File sibling = new File(top, "keep.txt");
        assertTrue(sibling.createNewFile());

        // Create and delete a file inside 'inner' to make 'inner' empty
        File leaf = new File(inner, "temp.txt");
        assertTrue(leaf.createNewFile());
        assertTrue(leaf.delete());

        // Run removal starting from leaf (which is already deleted)
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        // 'inner' should be removed, but 'top' must remain because it contains sibling
        assertFalse(inner.exists());
        assertTrue(top.exists());
        assertTrue(sibling.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_StopsAtRecursionLimit() throws IOException {
        // Build 4 nested directories: d4/d3/d2/d1
        File d4 = new File(tempRoot, "d4");
        File d3 = new File(d4, "d3");
        File d2 = new File(d3, "d2");
        File d1 = new File(d2, "d1");
        assertTrue(d1.mkdirs());

        // Create a file inside d1 then delete it → all dirs become empty
        File leaf = new File(d1, "file.txt");
        assertTrue(leaf.createNewFile());
        assertTrue(leaf.delete());

        // Run removal; it should delete at most 3 levels (d1, d2, d3) but leave d4
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        assertFalse(d1.exists());
        assertFalse(d2.exists());
        assertFalse(d3.exists());
        assertTrue(d4.exists()); // should remain because recursion limit was hit
    }
}
