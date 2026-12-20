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
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from FileFilterUtil
     * ---------------------------------------------------------------------- */
    // public static void sortFileArrayByName(File[] fileArray)
    // public static void reverseSortFileArrayByName(File[] fileArray)
    // public static String afterLastSlash(String sregex)
    // public static boolean isEmptyDirectory(File dir)
    // public static File[] filesInFolderMatchingStemRegex(File file, final String stemRegex)
    // public static int findHighestCounter(File[] matchingFileArray, final String stemRegex)
    // public static int extractCounter(File file, final String stemRegex)
    // public static String slashify(String in)
    // public static void removeEmptyParentDirectories(File file, int recursivityCount)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSortFileArrayByName() throws IOException {
        File a = tmpFolder.newFile("b.txt");
        File b = tmpFolder.newFile("a.txt");
        File[] arr = new File[]{a, b};
        FileFilterUtil.sortFileArrayByName(arr);
        assertEquals("a.txt", arr[0].getName());
        assertEquals("b.txt", arr[1].getName());
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File a = tmpFolder.newFile("a.txt");
        File b = tmpFolder.newFile("b.txt");
        File[] arr = new File[]{a, b};
        FileFilterUtil.reverseSortFileArrayByName(arr);
        assertEquals("b.txt", arr[0].getName());
        assertEquals("a.txt", arr[1].getName());
    }

    @Test
    public void testAfterLastSlash_NoSlash() {
        String input = "filename.txt";
        assertEquals("filename.txt", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_WithSlash() {
        String input = "/path/to/file.txt";
        assertEquals("file.txt", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_TrailingSlash() {
        String input = "/path/to/dir/";
        assertEquals("", FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testSlashify() {
        assertEquals("a/b\\c/d", FileFilterUtil.slashify("a\\b\\c/d"));
        assertEquals("already/clean", FileFilterUtil.slashify("already/clean"));
    }

    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = tmpFolder.newFolder("empty");
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NonEmpty() throws IOException {
        File dir = tmpFolder.newFolder("nonEmpty");
        tmpFolder.newFile("nonEmpty/file.txt");
        assertFalse(FileFilterUtil.isEmptyDirectory(dir));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File file = tmpFolder.newFile("notADir.txt");
        FileFilterUtil.isEmptyDirectory(file);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NormalCase() throws IOException {
        File dir = tmpFolder.newFolder("logs");
        File f1 = new File(dir, "app-2021.log");
        File f2 = new File(dir, "app-2022.log");
        File f3 = new File(dir, "readme.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // stem regex: app-(\\d{4})\\.log
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "app-(\\d{4})\\.log");
        assertNotNull(result);
        assertEquals(2, result.length);
        // order is not guaranteed, just check names
        assertTrue(containsFileNamed(result, "app-2021.log"));
        assertTrue(containsFileNamed(result, "app-2022.log"));
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NoMatch() throws IOException {
        File dir = tmpFolder.newFolder("emptyMatch");
        tmpFolder.newFile("emptyMatch/ignore.txt");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "doesNotExist-(\\d+)\\.txt");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NotDirectory() throws IOException {
        File file = tmpFolder.newFile("plain.txt");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(file, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testExtractCounter_Valid() throws IOException {
        File file = tmpFolder.newFile("log-12345.txt");
        int counter = FileFilterUtil.extractCounter(file, "log-(\\d+)\\.txt");
        assertEquals(12345, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NoMatch() throws IOException {
        File file = tmpFolder.newFile("log-no-number.txt");
        FileFilterUtil.extractCounter(file, "log-(\\d+)\\.txt");
    }

    @Test
    public void testFindHighestCounter_MultipleFiles() throws IOException {
        File dir = tmpFolder.newFolder("counters");
        File f1 = new File(dir, "file-10.log");
        File f2 = new File(dir, "file-200.log");
        File f3 = new File(dir, "file-3.log");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        File[] files = new File[]{f1, f2, f3};
        int highest = FileFilterUtil.findHighestCounter(files, "file-(\\d+)\\.log");
        assertEquals(200, highest);
    }

    @Test
    public void testFindHighestCounter_EmptyArray() {
        File[] empty = new File[0];
        int highest = FileFilterUtil.findHighestCounter(empty, ".*");
        assertEquals(Integer.MIN_VALUE, highest);
    }

    @Test
    public void testRemoveEmptyParentDirectories_SimpleDeletion() throws IOException {
        // Build /tmp/.../parent/child/file.txt
        File parent = tmpFolder.newFolder("parent");
        File child = new File(parent, "child");
        assertTrue(child.mkdir());
        File file = new File(child, "data.txt");
        assertTrue(file.createNewFile());

        // Delete the file, then ask to clean up empty parents
        assertTrue(file.delete());

        // child is now empty, parent contains child (empty)
        FileFilterUtil.removeEmptyParentDirectories(file, 0);

        // child should be deleted, parent should still exist because it now has no subdirs (empty) but recursion limit is 3, so it will be deleted as well
        assertFalse(child.exists());
        // parent should also be deleted (second level)
        assertFalse(parent.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_RecursivityLimit() throws IOException {
        // Build a three‑level hierarchy: level0/level1/level2/level3/file.txt
        File level0 = tmpFolder.newFolder("level0");
        File level1 = new File(level0, "level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        assertTrue(level1.mkdir());
        assertTrue(level2.mkdir());
        assertTrue(level3.mkdir());

        File file = new File(level3, "tmp.txt");
        assertTrue(file.createNewFile());

        // Delete the file – now level3 is empty
        assertTrue(file.delete());

        // Invoke removal with recursivityCount = 2 (so it may delete level3 and level2, but must stop before deleting level0)
        FileFilterUtil.removeEmptyParentDirectories(file, 2);

        assertFalse(level3.exists()); // deleted
        assertFalse(level2.exists()); // deleted
        assertTrue(level1.exists());  // should remain because recursivityCount prevented further deletion
        assertTrue(level0.exists());  // unchanged
    }

    /* ----------------------------------------------------------------------
     *  Helper methods for assertions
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
