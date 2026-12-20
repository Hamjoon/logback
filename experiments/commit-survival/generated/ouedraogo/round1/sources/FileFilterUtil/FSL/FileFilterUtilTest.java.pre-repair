package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.regex.Pattern;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileFilterUtil}.
 * Covers sorting, path handling, regex based file selection,
 * counter extraction, slash conversion and recursive empty‑directory removal.
 */
public class FileFilterUtilTest {

    private File tempRoot;

    @Before
    public void setUp() throws IOException {
        // create a dedicated temporary directory for the whole test class
        tempRoot = Files.createTempDirectory("ffuTestRoot").toFile();
        tempRoot.deleteOnExit();
    }

    @After
    public void tearDown() {
        deleteRecursively(tempRoot);
    }

    /** Helper to delete a directory tree. */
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

    /* ---------------------------------------------------------------------- */
    /* sortFileArrayByName & reverseSortFileArrayByName                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSortFileArrayByName() throws IOException {
        File a = new File(tempRoot, "b.txt");
        File b = new File(tempRoot, "a.txt");
        File c = new File(tempRoot, "c.txt");
        assertTrue(a.createNewFile());
        assertTrue(b.createNewFile());
        assertTrue(c.createNewFile());

        File[] arr = new File[] { a, b, c };
        FileFilterUtil.sortFileArrayByName(arr);
        assertArrayEquals(new File[] { b, a, c }, arr);
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File a = new File(tempRoot, "a.txt");
        File b = new File(tempRoot, "b.txt");
        File c = new File(tempRoot, "c.txt");
        a.createNewFile(); b.createNewFile(); c.createNewFile();

        File[] arr = new File[] { a, b, c };
        FileFilterUtil.reverseSortFileArrayByName(arr);
        assertArrayEquals(new File[] { c, b, a }, arr);
    }

    /* ---------------------------------------------------------------------- */
    /* afterLastSlash                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAfterLastSlash_NoSlash() {
        assertEquals("noslash", FileFilterUtil.afterLastSlash("noslash"));
    }

    @Test
    public void testAfterLastSlash_WithSlash() {
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/tmp/dir/file.txt"));
    }

    @Test
    public void testAfterLastSlash_TrailingSlash() {
        assertEquals("", FileFilterUtil.afterLastSlash("/tmp/dir/"));
    }

    /* ---------------------------------------------------------------------- */
    /* isEmptyDirectory                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = new File(tempRoot, "empty");
        assertTrue(emptyDir.mkdir());
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_NonEmpty() throws IOException {
        File nonEmpty = new File(tempRoot, "nonEmpty");
        assertTrue(nonEmpty.mkdir());
        new File(nonEmpty, "a.txt").createNewFile();
        assertFalse(FileFilterUtil.isEmptyDirectory(nonEmpty));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File regularFile = new File(tempRoot, "regular.txt");
        regularFile.createNewFile();
        FileFilterUtil.isEmptyDirectory(regularFile);
    }

    /* ---------------------------------------------------------------------- */
    /* filesInFolderMatchingStemRegex                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NotDirectory() throws IOException {
        File regular = new File(tempRoot, "regular.txt");
        regular.createNewFile();
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(regular, ".*");
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_Matching() throws IOException {
        File dir = new File(tempRoot, "logs");
        assertTrue(dir.mkdir());

        new File(dir, "app1.log").createNewFile();
        new File(dir, "app2.log").createNewFile();
        new File(dir, "readme.txt").createNewFile();

        // stemRegex captures the counter as group(1)
        String stemRegex = "app(\\d+)\\.log";

        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, stemRegex);
        assertThat(matches, arrayWithSize(2));
        assertThat(matches, arrayContainingInAnyOrder(
                new File(dir, "app1.log"),
                new File(dir, "app2.log")
        ));
    }

    /* ---------------------------------------------------------------------- */
    /* findHighestCounter & extractCounter                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testExtractCounter_Valid() throws IOException {
        File f = new File(tempRoot, "file42.log");
        f.createNewFile();
        int counter = FileFilterUtil.extractCounter(f, "file(\\d+)\\.log");
        assertEquals(42, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_Invalid() throws IOException {
        File f = new File(tempRoot, "badname.log");
        f.createNewFile();
        FileFilterUtil.extractCounter(f, "file(\\d+)\\.log");
    }

    @Test
    public void testFindHighestCounter() throws IOException {
        File dir = new File(tempRoot, "counters");
        assertTrue(dir.mkdir());

        File f1 = new File(dir, "file1.log"); f1.createNewFile();
        File f2 = new File(dir, "file5.log"); f2.createNewFile();
        File f3 = new File(dir, "file3.log"); f3.createNewFile();

        File[] array = new File[] { f1, f2, f3 };
        int highest = FileFilterUtil.findHighestCounter(array, "file(\\d+)\\.log");
        assertEquals(5, highest);
    }

    /* ---------------------------------------------------------------------- */
    /* slashify                                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSlashify_MixedSeparators() {
        String original = "C:\\temp\\folder\\file.txt";
        String expected = "C:/temp/folder/file.txt";
        assertEquals(expected, FileFilterUtil.slashify(original));
    }

    @Test
    public void testSlashify_NoBackslashes() {
        String path = "/already/forward/slash";
        assertEquals(path, FileFilterUtil.slashify(path));
    }

    /* ---------------------------------------------------------------------- */
    /* removeEmptyParentDirectories                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRemoveEmptyParentDirectories_ThreeLevels() throws IOException {
        // Build: tempRoot/level1/level2/level3/file.txt
        File level1 = new File(tempRoot, "level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        assertTrue(level1.mkdir());
        assertTrue(level2.mkdir());
        assertTrue(level3.mkdir());

        File leaf = new File(level3, "file.txt");
        leaf.createNewFile();

        // Delete the leaf file so that level3 becomes empty
        assertTrue(leaf.delete());

        // Invoke removal
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        // level3, level2, level1 should be gone (recursivity limit = 3)
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertFalse(level1.exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_RecursionLimit() throws IOException {
        // Build a 4‑level hierarchy: tempRoot/l1/l2/l3/l4/file.txt
        File l1 = new File(tempRoot, "l1");
        File l2 = new File(l1, "l2");
        File l3 = new File(l2, "l3");
        File l4 = new File(l3, "l4");
        assertTrue(l1.mkdir());
        assertTrue(l2.mkdir());
        assertTrue(l3.mkdir());
        assertTrue(l4.mkdir());

        File leaf = new File(l4, "file.txt");
        leaf.createNewFile();

        // Remove leaf, making l4 empty
        assertTrue(leaf.delete());

        // Run removal – should delete l4, l3, l2 (three levels) but keep l1
        FileFilterUtil.removeEmptyParentDirectories(leaf, 0);

        assertFalse(l4.exists()); // deleted
        assertFalse(l3.exists()); // deleted
        assertFalse(l2.exists()); // deleted
        assertTrue(l1.exists());  // still present because recursion limit reached
    }

    @Test
    public void testRemoveEmptyParentDirectories_NonEmptyParentStops() throws IOException {
        // tempRoot/parent/child/file.txt (parent will have another file)
        File parent = new File(tempRoot, "parent");
        File child = new File(parent, "child");
        assertTrue(parent.mkdir());
        assertTrue(child.mkdir());

        File file1 = new File(child, "file.txt");
        file1.createNewFile();

        // Additional file in parent makes it non‑empty
        File extra = new File(parent, "keep.me");
        extra.createNewFile();

        // Delete leaf file
        assertTrue(file1.delete());

        // Invoke removal – child should be deleted, parent must stay because it is not empty
        FileFilterUtil.removeEmptyParentDirectories(file1, 0);

        assertFalse(child.exists());
        assertTrue(parent.exists());
        assertTrue(extra.exists());
    }
}
