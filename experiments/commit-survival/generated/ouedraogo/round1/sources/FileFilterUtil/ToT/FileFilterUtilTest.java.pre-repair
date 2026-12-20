package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class FileFilterUtilTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /* -------------------------------------------------------------
     *  Tests for sortFileArrayByName and reverseSortFileArrayByName
     * ------------------------------------------------------------- */
    @Test
    public void testSortFileArrayByName() throws IOException {
        File a = temporaryFolder.newFile("alpha.txt");
        File b = temporaryFolder.newFile("beta.txt");
        File c = temporaryFolder.newFile("gamma.txt");

        File[] unsorted = new File[]{c, a, b};
        FileFilterUtil.sortFileArrayByName(unsorted);

        assertArrayEquals(new File[]{a, b, c}, unsorted);
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File a = temporaryFolder.newFile("alpha.txt");
        File b = temporaryFolder.newFile("beta.txt");
        File c = temporaryFolder.newFile("gamma.txt");

        File[] unsorted = new File[]{a, c, b};
        FileFilterUtil.reverseSortFileArrayByName(unsorted);

        assertArrayEquals(new File[]{c, b, a}, unsorted);
    }

    /* -------------------------------------------------------------
     *  Tests for afterLastSlash
     * ------------------------------------------------------------- */
    @Test
    public void testAfterLastSlash_NoSlash() {
        assertEquals("filename", FileFilterUtil.afterLastSlash("filename"));
    }

    @Test
    public void testAfterLastSlash_WithSlash() {
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/path/to/file.txt"));
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("C:\\path\\to\\file.txt".replace('\\', '/')));
    }

    @Test
    public void testAfterLastSlash_TrailingSlash() {
        assertEquals("", FileFilterUtil.afterLastSlash("/path/to/"));
    }

    /* -------------------------------------------------------------
     *  Tests for isEmptyDirectory
     * ------------------------------------------------------------- */
    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = temporaryFolder.newFolder("empty");
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NotEmpty() throws IOException {
        File dir = temporaryFolder.newFolder("notEmpty");
        temporaryFolder.newFile("notEmpty/file.txt");
        assertFalse(FileFilterUtil.isEmptyDirectory(dir));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File file = temporaryFolder.newFile("justAFile.txt");
        FileFilterUtil.isEmptyDirectory(file);
    }

    /* -------------------------------------------------------------
     *  Tests for filesInFolderMatchingStemRegex
     * ------------------------------------------------------------- */
    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NonExistingOrNotDirectory() throws IOException {
        File file = new File(temporaryFolder.getRoot(), "doesNotExist");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(file, ".*");
        assertEquals(0, result.length);

        File regularFile = temporaryFolder.newFile("regular.txt");
        result = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_Matching() throws IOException {
        File dir = temporaryFolder.newFolder("logs");
        File f1 = new File(dir, "app-2020.log");
        File f2 = new File(dir, "app-2021.log");
        File f3 = new File(dir, "readme.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // stem regex that matches files ending with ".log"
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "app-\\d{4}\\.log");
        assertEquals(2, matches.length);
        // order is not guaranteed, just verify the set
        assertTrue(containsFile(matches, f1));
        assertTrue(containsFile(matches, f2));
    }

    private boolean containsFile(File[] array, File target) {
        for (File f : array) {
            if (f.equals(target)) {
                return true;
            }
        }
        return false;
    }

    /* -------------------------------------------------------------
     *  Tests for extractCounter and findHighestCounter
     * ------------------------------------------------------------- */
    @Test
    public void testExtractCounter_Valid() throws IOException {
        File file = temporaryFolder.newFile("log-123.txt");
        int counter = FileFilterUtil.extractCounter(file, "log-(\\d+)\\.txt");
        assertEquals(123, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NotMatching() throws IOException {
        File file = temporaryFolder.newFile("log-xyz.txt");
        FileFilterUtil.extractCounter(file, "log-(\\d+)\\.txt");
    }

    @Test
    public void testFindHighestCounter() throws IOException {
        File dir = temporaryFolder.newFolder("counters");
        File f1 = new File(dir, "data-5.log");
        File f2 = new File(dir, "data-42.log");
        File f3 = new File(dir, "data-17.log");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        File[] files = new File[]{f1, f2, f3};
        int highest = FileFilterUtil.findHighestCounter(files, "data-(\\d+)\\.log");
        assertEquals(42, highest);
    }

    /* -------------------------------------------------------------
     *  Tests for slashify
     * ------------------------------------------------------------- */
    @Test
    public void testSlashify() {
        String windowsPath = "C:\\folder\\subfolder\\file.txt";
        String expected = "C:/folder/subfolder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(windowsPath));
    }

    @Test
    public void testSlashify_NoBackslashes() {
        String alreadySlash = "/already/with/slash";
        assertEquals(alreadySlash, FileFilterUtil.slashify(alreadySlash));
    }

    /* -------------------------------------------------------------
     *  Tests for removeEmptyParentDirectories
     * ------------------------------------------------------------- */
    @Test
    public void testRemoveEmptyParentDirectories_RemovesUpToThreeLevels() throws IOException {
        // Build a nested structure: /tmp/.../level0/level1/level2/level3/file.txt
        File level0 = temporaryFolder.newFolder("level0");
        File level1 = new File(level0, "level1");
        assertTrue(level1.mkdir());
        File level2 = new File(level1, "level2");
        assertTrue(level2.mkdir());
        File level3 = new File(level2, "level3");
        assertTrue(level3.mkdir());
        File leaf = new File(level3, "file.txt");
        assertTrue(leaf.createNewFile());

        // Delete the leaf file – now level3 becomes empty, etc.
        assertTrue(leaf.delete());

        // Invoke removal starting from the (now non‑existent) leaf file.
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        // level3, level2, level1 should be gone (3 levels). level0 stays because we stop at recursivityCount == 3.
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertFalse(level1.exists());
        assertTrue(level0.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_StopsAtRecursivityLimit() throws IOException {
        // Build a deeper hierarchy: level0/level1/level2/level3/level4/file.txt
        File level0 = temporaryFolder.newFolder("lvl0");
        File level1 = new File(level0, "lvl1");
        assertTrue(level1.mkdir());
        File level2 = new File(level1, "lvl2");
        assertTrue(level2.mkdir());
        File level3 = new File(level2, "lvl3");
        assertTrue(level3.mkdir());
        File level4 = new File(level3, "lvl4");
        assertTrue(level4.mkdir());
        File leaf = new File(level4, "file.txt");
        assertTrue(leaf.createNewFile());

        // Delete leaf file → level4 becomes empty.
        assertTrue(leaf.delete());

        // Call removal
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        // Only three levels (lvl4, lvl3, lvl2) should be removed. lvl1 and lvl0 remain.
        assertFalse(level4.exists());
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertTrue(level1.exists());
        assertTrue(level0.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_NoDeletionWhenParentNotEmpty() throws IOException {
        File parent = temporaryFolder.newFolder("parent");
        File child = new File(parent, "child.txt");
        assertTrue(child.createNewFile());

        // The parent contains a file, so it must not be deleted.
        FileFilterUtil.removeEmptyParentDirectories(child, 0);
        assertTrue(parent.exists());
    }
}
