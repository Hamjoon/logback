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
    public TemporaryFolder tmp = new TemporaryFolder();

    // -------------------------------------------------------------------------
    // sortFileArrayByName & reverseSortFileArrayByName
    // -------------------------------------------------------------------------
    @Test
    public void testSortFileArrayByName() throws IOException {
        File a = tmp.newFile("b.txt");
        File b = tmp.newFile("a.txt");
        File c = tmp.newFile("c.txt");
        File[] array = new File[]{a, b, c};

        FileFilterUtil.sortFileArrayByName(array);

        assertEquals("a.txt", array[0].getName());
        assertEquals("b.txt", array[1].getName());
        assertEquals("c.txt", array[2].getName());
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File a = tmp.newFile("a.txt");
        File b = tmp.newFile("b.txt");
        File c = tmp.newFile("c.txt");
        File[] array = new File[]{a, b, c};

        FileFilterUtil.reverseSortFileArrayByName(array);

        assertEquals("c.txt", array[0].getName());
        assertEquals("b.txt", array[1].getName());
        assertEquals("a.txt", array[2].getName());
    }

    // -------------------------------------------------------------------------
    // afterLastSlash
    // -------------------------------------------------------------------------
    @Test
    public void testAfterLastSlash_NoSlash() {
        assertEquals("filename", FileFilterUtil.afterLastSlash("filename"));
    }

    @Test
    public void testAfterLastSlash_SingleSlash() {
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("dir/file.txt"));
    }

    @Test
    public void testAfterLastSlash_MultipleSlashes() {
        assertEquals("final", FileFilterUtil.afterLastSlash("a/b/c/final"));
    }

    @Test
    public void testAfterLastSlash_TrailingSlash() {
        assertEquals("", FileFilterUtil.afterLastSlash("path/to/"));
    }

    // -------------------------------------------------------------------------
    // isEmptyDirectory
    // -------------------------------------------------------------------------
    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = tmp.newFolder("empty");
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NonEmpty() throws IOException {
        File nonEmptyDir = tmp.newFolder("nonEmpty");
        tmp.newFile("nonEmpty/file.txt");
        assertFalse(FileFilterUtil.isEmptyDirectory(nonEmptyDir));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File notDir = tmp.newFile("notDir.txt");
        FileFilterUtil.isEmptyDirectory(notDir);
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
    public void testFilesInFolderMatchingStemRegex_NotExistingOrNotDirectory() throws IOException {
        File file = new File(tmp.getRoot(), "doesNotExist");
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(file, ".*");
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_Matching() throws IOException {
        File folder = tmp.newFolder("logs");
        File f1 = new File(folder, "app-1.log");
        File f2 = new File(folder, "app-2.log");
        File f3 = new File(folder, "readme.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // regex that matches files ending with .log and captures the numeric counter
        String regex = "app-(\\d+)\\.log";
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(folder, regex);
        assertEquals(2, matches.length);
        // order is not guaranteed, verify names
        assertTrue(matches[0].getName().startsWith("app-"));
        assertTrue(matches[1].getName().startsWith("app-"));
    }

    // -------------------------------------------------------------------------
    // findHighestCounter & extractCounter
    // -------------------------------------------------------------------------
    @Test
    public void testExtractCounter_Valid() throws IOException {
        File f = tmp.newFile("42.txt");
        int counter = FileFilterUtil.extractCounter(f, "(\\d+)\\.txt");
        assertEquals(42, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NoMatch() throws IOException {
        File f = tmp.newFile("noNumber.txt");
        FileFilterUtil.extractCounter(f, "(\\d+)\\.txt");
    }

    @Test
    public void testFindHighestCounter_MultipleFiles() throws IOException {
        File folder = tmp.newFolder("counters");
        File f1 = new File(folder, "file-10.log");
        File f2 = new File(folder, "file-200.log");
        File f3 = new File(folder, "file-3.log");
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

    // -------------------------------------------------------------------------
    // slashify
    // -------------------------------------------------------------------------
    @Test
    public void testSlashify() {
        String windowsPath = "C:\\temp\\folder\\file.txt";
        String expected = "C:/temp/folder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(windowsPath));
    }

    @Test
    public void testSlashify_NoBackslashes() {
        String alreadyUnix = "/usr/local/bin";
        assertEquals(alreadyUnix, FileFilterUtil.slashify(alreadyUnix));
    }

    // -------------------------------------------------------------------------
    // removeEmptyParentDirectories
    // -------------------------------------------------------------------------
    @Test
    public void testRemoveEmptyParentDirectories_DeletesUpToThreeLevels() throws IOException {
        // Create a three‑level nested empty directory structure:
        // root/level1/level2/level3
        File root = tmp.newFolder("root");
        File level1 = new File(root, "level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        assertTrue(level1.mkdir());
        assertTrue(level2.mkdir());
        assertTrue(level3.mkdir());

        // Create a file inside level3 so that level3 is NOT empty.
        File leafFile = new File(level3, "data.txt");
        assertTrue(leafFile.createNewFile());

        // Delete the leaf file – now level3 becomes empty.
        assertTrue(leafFile.delete());

        // Invoke the utility on the (now empty) leaf directory.
        FileFilterUtil.removeEmptyParentDirectories(level3, 0);

        // level3, level2 and level1 should have been removed, but root stays.
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertFalse(level1.exists());
        assertTrue(root.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_StopsAtRecursivityLimit() throws IOException {
        // Build a four‑level hierarchy: top/one/two/three/four
        File top = tmp.newFolder("top");
        File one = new File(top, "one");
        File two = new File(one, "two");
        File three = new File(two, "three");
        File four = new File(three, "four");
        assertTrue(one.mkdir());
        assertTrue(two.mkdir());
        assertTrue(three.mkdir());
        assertTrue(four.mkdir());

        // Make 'four' empty and call removeEmptyParentDirectories.
        FileFilterUtil.removeEmptyParentDirectories(four, 0);

        // According to the implementation, only three levels above the original
        // file can be removed (four, three, two). 'one' must remain.
        assertFalse(four.exists());
        assertFalse(three.exists());
        assertFalse(two.exists());
        assertTrue(one.exists());
        assertTrue(top.exists());
    }
}
