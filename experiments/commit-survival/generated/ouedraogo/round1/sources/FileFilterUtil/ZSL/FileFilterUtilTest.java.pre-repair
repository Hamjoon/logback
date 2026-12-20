package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link FileFilterUtil}.
 */
public class FileFilterUtilTest {

    /* ---------------------------------------------------------------------- */
    /* sortFileArrayByName & reverseSortFileArrayByName                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSortFileArrayByName() throws IOException {
        File dir = createTempDirectory("sortTest");
        File f1 = new File(dir, "b.txt");
        File f2 = new File(dir, "a.txt");
        File f3 = new File(dir, "c.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        File[] array = new File[]{f1, f2, f3};
        FileFilterUtil.sortFileArrayByName(array);

        assertEquals("a.txt", array[0].getName());
        assertEquals("b.txt", array[1].getName());
        assertEquals("c.txt", array[2].getName());

        deleteRecursively(dir);
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        File dir = createTempDirectory("reverseSortTest");
        File f1 = new File(dir, "a.log");
        File f2 = new File(dir, "c.log");
        File f3 = new File(dir, "b.log");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        File[] array = new File[]{f1, f2, f3};
        FileFilterUtil.reverseSortFileArrayByName(array);

        assertEquals("c.log", array[0].getName());
        assertEquals("b.log", array[1].getName());
        assertEquals("a.log", array[2].getName());

        deleteRecursively(dir);
    }

    /* ---------------------------------------------------------------------- */
    /* afterLastSlash                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAfterLastSlash_WithSlash() {
        String input = "/var/log/app.log";
        String result = FileFilterUtil.afterLastSlash(input);
        assertEquals("app.log", result);
    }

    @Test
    public void testAfterLastSlash_WithoutSlash() {
        String input = "plainfilename.txt";
        String result = FileFilterUtil.afterLastSlash(input);
        assertEquals("plainfilename.txt", result);
    }

    @Test
    public void testAfterLastSlash_WithMultipleSlashes() {
        String input = "/a/b/c/d/e.txt";
        String result = FileFilterUtil.afterLastSlash(input);
        assertEquals("e.txt", result);
    }

    /* ---------------------------------------------------------------------- */
    /* isEmptyDirectory                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmptyDirectory_Empty() throws IOException {
        File emptyDir = createTempDirectory("emptyDir");
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
        deleteRecursively(emptyDir);
    }

    @Test
    public void testIsEmptyDirectory_NotEmpty() throws IOException {
        File notEmptyDir = createTempDirectory("notEmptyDir");
        File file = new File(notEmptyDir, "tmp.txt");
        assertTrue(file.createNewFile());

        assertFalse(FileFilterUtil.isEmptyDirectory(notEmptyDir));
        deleteRecursively(notEmptyDir);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        File regularFile = File.createTempFile("regular", ".txt");
        try {
            FileFilterUtil.isEmptyDirectory(regularFile);
        } finally {
            regularFile.delete();
        }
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
        File regularFile = File.createTempFile("regular", ".txt");
        try {
            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
            assertNotNull(result);
            assertEquals(0, result.length);
        } finally {
            regularFile.delete();
        }
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_MatchingFiles() throws IOException {
        File dir = createTempDirectory("regexMatch");
        File f1 = new File(dir, "log-1.txt");
        File f2 = new File(dir, "log-2.txt");
        File f3 = new File(dir, "data.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        String regex = "log-(\\d+)\\.txt";
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        assertNotNull(matches);
        List<String> names = new ArrayList<>();
        for (File f : matches) {
            names.add(f.getName());
        }
        assertThat(names, Matchers.containsInAnyOrder("log-1.txt", "log-2.txt"));

        deleteRecursively(dir);
    }

    /* ---------------------------------------------------------------------- */
    /* extractCounter & findHighestCounter                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testExtractCounter_Valid() throws IOException {
        File dir = createTempDirectory("extractCounter");
        File f = new File(dir, "archive-42.log");
        assertTrue(f.createNewFile());

        int counter = FileFilterUtil.extractCounter(f, "archive-(\\d+)\\.log");
        assertEquals(42, counter);

        deleteRecursively(dir);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_NoMatch() throws IOException {
        File dir = createTempDirectory("extractNoMatch");
        File f = new File(dir, "no-number.log");
        assertTrue(f.createNewFile());

        // This regex expects a number, which is not present.
        FileFilterUtil.extractCounter(f, "no-number-(\\d+)\\.log");
    }

    @Test
    public void testFindHighestCounter() throws IOException {
        File dir = createTempDirectory("highestCounter");
        File f1 = new File(dir, "file-5.txt");
        File f2 = new File(dir, "file-12.txt");
        File f3 = new File(dir, "file-3.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        File[] files = new File[]{f1, f2, f3};
        int highest = FileFilterUtil.findHighestCounter(files, "file-(\\d+)\\.txt");
        assertEquals(12, highest);

        deleteRecursively(dir);
    }

    /* ---------------------------------------------------------------------- */
    /* slashify                                                                 */
    /* ---------------------------------------------------------------------- */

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

    /* ---------------------------------------------------------------------- */
    /* removeEmptyParentDirectories                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRemoveEmptyParentDirectories_RemovesUpToThreeLevels() throws IOException {
        // Build a 3‑level hierarchy: base/level1/level2/level3/file.txt
        File base = createTempDirectory("base");
        File level1 = new File(base, "level1");
        File level2 = new File(level1, "level2");
        File level3 = new File(level2, "level3");
        assertTrue(level1.mkdir());
        assertTrue(level2.mkdir());
        assertTrue(level3.mkdir());

        File file = new File(level3, "file.txt");
        assertTrue(file.createNewFile());

        // Delete the file so the leaf directory becomes empty
        assertTrue(file.delete());

        // Invoke removal starting from the leaf directory
        FileFilterUtil.removeEmptyParentDirectories(level3, 0);

        // level3, level2, and level1 should be gone, but base should remain
        assertFalse(level3.exists());
        assertFalse(level2.exists());
        assertFalse(level1.exists());
        assertTrue(base.isDirectory());

        deleteRecursively(base);
    }

    @Test
    public void testRemoveEmptyParentDirectories_DoesNotExceedRecursionLimit() throws IOException {
        // Build a 5‑level hierarchy to test the recursion cap at 3
        File root = createTempDirectory("root");
        File l1 = new File(root, "l1");
        File l2 = new File(l1, "l2");
        File l3 = new File(l2, "l3");
        File l4 = new File(l3, "l4");
        File l5 = new File(l4, "l5");
        assertTrue(l1.mkdir());
        assertTrue(l2.mkdir());
        assertTrue(l3.mkdir());
        assertTrue(l4.mkdir());
        assertTrue(l5.mkdir());

        File file = new File(l5, "temp.txt");
        assertTrue(file.createNewFile());

        // Delete the file so the deepest directory becomes empty
        assertTrue(file.delete());

        // Call removal on the deepest directory
        FileFilterUtil.removeEmptyParentDirectories(l5, 0);

        // l5, l4, l3 should be removed (three levels)
        assertFalse(l5.exists());
        assertFalse(l4.exists());
        assertFalse(l3.exists());

        // l2 and l1 must remain because the recursion limit prevented further deletion
        assertTrue(l2.isDirectory());
        assertTrue(l1.isDirectory());

        deleteRecursively(root);
    }

    /* ---------------------------------------------------------------------- */
    /* Helper methods                                                          */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a temporary directory that will be deleted on JVM exit.
     */
    private static File createTempDirectory(String prefix) throws IOException {
        File temp = File.createTempFile(prefix, Long.toString(System.nanoTime()));
        if (!temp.delete()) {
            throw new IOException("Could not delete temp file: " + temp.getAbsolutePath());
        }
        if (!temp.mkdir()) {
            throw new IOException("Could not create temp directory: " + temp.getAbsolutePath());
        }
        temp.deleteOnExit();
        return temp;
    }

    /**
     * Recursively deletes a file or directory tree.
     */
    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        f.delete();
    }
}
