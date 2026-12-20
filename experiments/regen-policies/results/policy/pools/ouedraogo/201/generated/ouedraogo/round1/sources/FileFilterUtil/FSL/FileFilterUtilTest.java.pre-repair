package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class FileFilterUtilTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /* --------------------------------------------------------------------- */
    /* sortFileArrayByName & reverseSortFileArrayByName                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSortFileArrayByName() throws IOException {
        File a = temporaryFolder.newFile("c.txt");
        File b = temporaryFolder.newFile("a.txt");
        File c = temporaryFolder.newFile("b.txt");

        File[] array = new File[]{a, b, c};
        FileFilterUtil.sortFileArrayByName(array);

        assertEquals("a.txt", array[0].getName());
        assertEquals("b.txt", array[1].getName());
        assertEquals("c.txt", array[2].getName());
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File a = temporaryFolder.newFile("c.txt");
        File b = temporaryFolder.newFile("a.txt");
        File c = temporaryFolder.newFile("b.txt");

        File[] array = new File[]{a, b, c};
        FileFilterUtil.reverseSortFileArrayByName(array);

        assertEquals("c.txt", array[0].getName());
        assertEquals("b.txt", array[1].getName());
        assertEquals("a.txt", array[2].getName());
    }

    /* --------------------------------------------------------------------- */
    /* afterLastSlash                                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAfterLastSlash_NoSlash() {
        assertEquals("filename", FileFilterUtil.afterLastSlash("filename"));
    }

    @Test
    public void testAfterLastSlash_WithSlash() {
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/path/to/file.txt"));
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("C:/path/to/file.txt"));
        assertEquals("", FileFilterUtil.afterLastSlash("trailing/"));
    }

    /* --------------------------------------------------------------------- */
    /* isEmptyDirectory                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = temporaryFolder.newFolder("empty");
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NonEmpty() throws IOException {
        File dir = temporaryFolder.newFolder("nonEmpty");
        temporaryFolder.newFile("nonEmpty/file.txt");
        assertFalse(FileFilterUtil.isEmptyDirectory(dir));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File file = temporaryFolder.newFile("notADir.txt");
        FileFilterUtil.isEmptyDirectory(file);
    }

    /* --------------------------------------------------------------------- */
    /* filesInFolderMatchingStemRegex                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NotExistingOrNotDir() throws IOException {
        File nonExisting = new File(temporaryFolder.getRoot(), "doesNotExist");
        assertFalse(nonExisting.exists());

        File[] result1 = FileFilterUtil.filesInFolderMatchingStemRegex(nonExisting, ".*");
        assertEquals(0, result1.length);

        File regularFile = temporaryFolder.newFile("regular.txt");
        File[] result2 = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertEquals(0, result2.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_Matching() throws IOException {
        File dir = temporaryFolder.newFolder("logs");
        temporaryFolder.newFile("logs/app-1.log");
        temporaryFolder.newFile("logs/app-2.log");
        temporaryFolder.newFile("logs/readme.txt"); // should not match

        // regex captures the whole filename, we only need matches()
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "app-\\d+\\.log");
        assertEquals(2, matches.length);
        // verify that the returned files are the expected ones
        String[] names = Arrays.stream(matches).map(File::getName).sorted().toArray(String[]::new);
        assertArrayEquals(new String[]{"app-1.log", "app-2.log"}, names);
    }

    /* --------------------------------------------------------------------- */
    /* findHighestCounter & extractCounter                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExtractCounter_Valid() throws IOException {
        File dir = temporaryFolder.newFolder("counters");
        File f1 = new File(dir, "file-5.log");
        File f2 = new File(dir, "file-12.log");
        f1.createNewFile();
        f2.createNewFile();

        int c1 = FileFilterUtil.extractCounter(f1, "file-(\\d+)\\.log");
        int c2 = FileFilterUtil.extractCounter(f2, "file-(\\d+)\\.log");
        assertEquals(5, c1);
        assertEquals(12, c2);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NoMatch() throws IOException {
        File dir = temporaryFolder.newFolder("bad");
        File badFile = new File(dir, "no-number.log");
        badFile.createNewFile();

        // regex expects a group that does not exist in the filename
        FileFilterUtil.extractCounter(badFile, "file-(\\d+)\\.log");
    }

    @Test
    public void testFindHighestCounter() throws IOException {
        File dir = temporaryFolder.newFolder("highest");
        File f1 = new File(dir, "log-1.txt");
        File f2 = new File(dir, "log-20.txt");
        File f3 = new File(dir, "log-3.txt");
        f1.createNewFile();
        f2.createNewFile();
        f3.createNewFile();

        File[] files = new File[]{f1, f2, f3};
        int highest = FileFilterUtil.findHighestCounter(files, "log-(\\d+)\\.txt");
        assertEquals(20, highest);
    }

    /* --------------------------------------------------------------------- */
    /* slashify                                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSlashify() {
        assertEquals("a/b/c", FileFilterUtil.slashify("a\\b\\c"));
        assertEquals("already/ok", FileFilterUtil.slashify("already/ok"));
        assertEquals("", FileFilterUtil.slashify(""));
    }

    /* --------------------------------------------------------------------- */
    /* removeEmptyParentDirectories                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testRemoveEmptyParentDirectories_RemovesUpToThreeLevels() throws IOException {
        // Build a 4‑level hierarchy: root/tmp/level1/level2/level3/leaf.txt
        File level1 = temporaryFolder.newFolder("level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        assertTrue(level2.mkdir());
        assertTrue(level3.mkdir());

        File leaf = new File(level3, "leaf.txt");
        assertTrue(leaf.createNewFile());

        // Delete the leaf file – now level3 becomes empty
        assertTrue(leaf.delete());

        // Invoke removal starting from level3 file (which no longer exists)
        FileFilterUtil.removeEmptyParentDirectories(level3, 0);

        // level3, level2, and level1 should have been deleted (3 levels)
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertFalse(level1.exists());
        // The temporary folder itself must still exist
        assertTrue(temporaryFolder.getRoot().exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_StopsAtRecursivityLimit() throws IOException {
        // Build a 5‑level hierarchy (more than the 3‑level limit)
        File l1 = temporaryFolder.newFolder("l1");
        File l2 = new File(l1, "l2"); assertTrue(l2.mkdir());
        File l3 = new File(l2, "l3"); assertTrue(l3.mkdir());
        File l4 = new File(l3, "l4"); assertTrue(l4.mkdir());
        File l5 = new File(l4, "l5"); assertTrue(l5.mkdir());

        File leaf = new File(l5, "leaf.txt");
        assertTrue(leaf.createNewFile());

        // Delete leaf -> l5 becomes empty
        assertTrue(leaf.delete());

        // Start removal from deepest empty directory
        FileFilterUtil.removeEmptyParentDirectories(l5, 0);

        // Expect l5, l4, l3 to be removed (three levels)
        assertFalse(l5.exists());
        assertFalse(l4.exists());
        assertFalse(l3.exists());

        // l2 and l1 should remain because the recursion limit stopped further deletion
        assertTrue(l2.exists());
        assertTrue(l1.exists());
    }

    /* --------------------------------------------------------------------- */
    /* Helper method to create temporary files with a given name inside a folder */
    /* --------------------------------------------------------------------- */
    private File createFile(File parent, String name) throws IOException {
        File f = new File(parent, name);
        assertTrue(f.createNewFile());
        return f;
    }
}
