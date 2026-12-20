package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class FileFilterUtilTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (extracted from FileFilterUtil)
     * ---------------------------------------------------------------------- */
    // 1. public static void sortFileArrayByName(File[] fileArray)
    // 2. public static void reverseSortFileArrayByName(File[] fileArray)
    // 3. public static String afterLastSlash(String sregex)
    // 4. public static boolean isEmptyDirectory(File dir)
    // 5. public static File[] filesInFolderMatchingStemRegex(File file, final String stemRegex)
    // 6. public static int findHighestCounter(File[] matchingFileArray, final String stemRegex)
    // 7. public static int extractCounter(File file, final String stemRegex)
    // 8. public static String slashify(String in)
    // 9. public static void removeEmptyParentDirectories(File file, int recursivityCount)

    /* ----------------------------------------------------------------------
     *  Test fixtures
     * ---------------------------------------------------------------------- */
    private File tempRoot;

    @Before
    public void setUp() throws IOException {
        // Create a temporary directory that will hold all test files/folders
        tempRoot = Files.createTempDirectory("FileFilterUtilTest").toFile();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempRoot);
    }

    private void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSortFileArrayByName() throws IOException {
        File a = new File(tempRoot, "b.txt");
        File b = new File(tempRoot, "a.txt");
        a.createNewFile();
        b.createNewFile();

        File[] array = new File[]{a, b};
        FileFilterUtil.sortFileArrayByName(array);

        assertEquals("a.txt", array[0].getName());
        assertEquals("b.txt", array[1].getName());
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File a = new File(tempRoot, "a.txt");
        File b = new File(tempRoot, "b.txt");
        a.createNewFile();
        b.createNewFile();

        File[] array = new File[]{a, b};
        FileFilterUtil.reverseSortFileArrayByName(array);

        assertEquals("b.txt", array[0].getName());
        assertEquals("a.txt", array[1].getName());
    }

    @Test
    public void testAfterLastSlash_NoSlash() {
        String input = "filename.txt";
        assertEquals("filename.txt", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_WithSlash() {
        String input = "/some/path/to/file.txt";
        assertEquals("file.txt", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_TrailingSlash() {
        String input = "/some/path/";
        assertEquals("", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = new File(tempRoot, "empty");
        emptyDir.mkdir();
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NonEmpty() throws IOException {
        File nonEmptyDir = new File(tempRoot, "nonEmpty");
        nonEmptyDir.mkdir();
        new File(nonEmptyDir, "file.txt").createNewFile();
        assertFalse(FileFilterUtil.isEmptyDirectory(nonEmptyDir));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File notDir = new File(tempRoot, "file.txt");
        notDir.createNewFile();
        FileFilterUtil.isEmptyDirectory(notDir);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NormalCase() throws IOException {
        File dir = new File(tempRoot, "logs");
        dir.mkdir();
        new File(dir, "log1.txt").createNewFile();
        new File(dir, "log2.txt").createNewFile();
        new File(dir, "readme.md").createNewFile();

        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "log(\\d+)\\.txt");
        assertNotNull(result);
        assertEquals(2, result.length);
        // Ensure both expected files are present
        assertTrue(containsFileNamed(result, "log1.txt"));
        assertTrue(containsFileNamed(result, "log2.txt"));
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NotDirectory() throws IOException {
        File regularFile = new File(tempRoot, "regular.txt");
        regularFile.createNewFile();
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFindHighestCounter_NormalCase() throws IOException {
        File dir = new File(tempRoot, "counters");
        dir.mkdir();
        new File(dir, "file-10.log").createNewFile();
        new File(dir, "file-3.log").createNewFile();
        new File(dir, "file-27.log").createNewFile();

        File[] files = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "file-(\\d+)\\.log");
        int highest = FileFilterUtil.findHighestCounter(files, "file-(\\d+)\\.log");
        assertEquals(27, highest);
    }

    @Test
    public void testFindHighestCounter_EmptyArray() {
        File[] empty = new File[0];
        int highest = FileFilterUtil.findHighestCounter(empty, ".*");
        assertEquals(Integer.MIN_VALUE, highest);
    }

    @Test
    public void testExtractCounter_Valid() throws IOException {
        File file = new File(tempRoot, "data-42.txt");
        file.createNewFile();
        int counter = FileFilterUtil.extractCounter(file, "data-(\\d+)\\.txt");
        assertEquals(42, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NoMatch() throws IOException {
        File file = new File(tempRoot, "nomatch.txt");
        file.createNewFile();
        FileFilterUtil.extractCounter(file, "data-(\\d+)\\.txt");
    }

    @Test(expected = NumberFormatException.class)
    public void testExtractCounter_NonNumericGroup() throws IOException {
        File file = new File(tempRoot, "data-abc.txt");
        file.createNewFile();
        FileFilterUtil.extractCounter(file, "data-(\\w+)\\.txt");
    }

    @Test
    public void testSlashify() {
        String windowsPath = "C:\\folder\\subfolder\\file.txt";
        String expected = "C:/folder/subfolder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(windowsPath));
    }

    @Test
    public void testRemoveEmptyParentDirectories_DeletesUpToThreeLevels() throws IOException {
        // Build a three‑level empty hierarchy: level1/level2/level3
        File level1 = new File(tempRoot, "level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        assertTrue(level3.mkdirs());

        // Create a temporary file inside the deepest level and then delete it
        File leafFile = new File(level3, "temp.txt");
        leafFile.createNewFile();
        assertTrue(leafFile.delete());

        // Invoke the utility – it should delete level3, level2 and level1
        FileFilterUtil.removeEmptyParentDirectories(leafFile, 0);

        assertFalse("level3 should be deleted", level3.exists());
        assertFalse("level2 should be deleted", level2.exists());
        assertFalse("level1 should be deleted", level1.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_RecursivityLimit() throws IOException {
        // Build a four‑level structure: l1/l2/l3/l4
        File l1 = new File(tempRoot, "l1");
        File l2 = new File(l1, "l2");
        File l3 = new File(l2, "l3");
        File l4 = new File(l3, "l4");
        assertTrue(l4.mkdirs());

        // Create a file in the deepest directory and delete it
        File leaf = new File(l4, "tmp.txt");
        leaf.createNewFile();
        assertTrue(leaf.delete());

        // Call with recursivityCount = 3 – only l4 should be removed, the rest stay
        FileFilterUtil.removeEmptyParentDirectories(leaf, 3);

        assertFalse("l4 should be deleted", l4.exists());
        assertTrue("l3 should remain because recursion limit hit", l3.exists());
        assertTrue("l2 should remain", l2.exists());
        assertTrue("l1 should remain", l1.exists());
    }

    /* ----------------------------------------------------------------------
     *  Helper methods for tests
     * ---------------------------------------------------------------------- */
    private boolean containsFileNamed(File[] files, String name) {
        for (File f : files) {
            if (f.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }
}
