package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class FileFilterUtilTest {

    /* ---------------------------------------------------------------------- */
    /* sortFileArrayByName & reverseSortFileArrayByName                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSortFileArrayByName() throws IOException {
        Path dir = Files.createTempDirectory("sortTest");
        try {
            File fB = new File(dir.toFile(), "b.txt");
            File fA = new File(dir.toFile(), "a.txt");
            File fC = new File(dir.toFile(), "c.txt");
            assertTrue(fA.createNewFile());
            assertTrue(fB.createNewFile());
            assertTrue(fC.createNewFile());

            File[] array = new File[]{fC, fA, fB};
            FileFilterUtil.sortFileArrayByName(array);
            assertArrayEquals(new File[]{fA, fB, fC}, array);
        } finally {
            deleteRecursively(dir.toFile());
        }
    }

    @Test
    public void testReverseSortFileArrayByName() throws IOException {
        Path dir = Files.createTempDirectory("reverseSortTest");
        try {
            File f1 = new File(dir.toFile(), "1.log");
            File f2 = new File(dir.toFile(), "2.log");
            File f3 = new File(dir.toFile(), "3.log");
            assertTrue(f1.createNewFile());
            assertTrue(f2.createNewFile());
            assertTrue(f3.createNewFile());

            File[] array = new File[]{f1, f3, f2};
            FileFilterUtil.reverseSortFileArrayByName(array);
            assertArrayEquals(new File[]{f3, f2, f1}, array);
        } finally {
            deleteRecursively(dir.toFile());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* afterLastSlash                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAfterLastSlash_WithSlash() {
        String input = "/var/log/app.log";
        String expected = "app.log";
        assertEquals(expected, FileFilterUtil.afterLastSlash(input));
    }

    @Test
    public void testAfterLastSlash_NoSlash() {
        String input = "plainfilename.txt";
        assertEquals(input, FileFilterUtil.afterLastSlash(input));
    }

    /* ---------------------------------------------------------------------- */
    /* isEmptyDirectory                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmptyDirectory_True() throws IOException {
        Path emptyDir = Files.createTempDirectory("emptyDir");
        try {
            assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir.toFile()));
        } finally {
            deleteRecursively(emptyDir.toFile());
        }
    }

    @Test
    public void testIsEmptyDirectory_False() throws IOException {
        Path dir = Files.createTempDirectory("nonEmptyDir");
        try {
            File fileInside = new File(dir.toFile(), "inside.txt");
            assertTrue(fileInside.createNewFile());
            assertFalse(FileFilterUtil.isEmptyDirectory(dir.toFile()));
        } finally {
            deleteRecursively(dir.toFile());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_NotADirectory() throws IOException {
        Path file = Files.createTempFile("notADir", ".tmp");
        try {
            FileFilterUtil.isEmptyDirectory(file.toFile());
        } finally {
            Files.deleteIfExists(file);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* filesInFolderMatchingStemRegex                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFilesInFolderMatchingStemRegex_NullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_NotDirectory() throws IOException {
        Path tempFile = Files.createTempFile("someFile", ".txt");
        try {
            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(tempFile.toFile(), ".*");
            assertNotNull(result);
            assertEquals(0, result.length);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_Matching() throws IOException {
        Path dir = Files.createTempDirectory("matchTest");
        try {
            File f1 = new File(dir.toFile(), "log-1.txt");
            File f2 = new File(dir.toFile(), "log-2.txt");
            File f3 = new File(dir.toFile(), "readme.md");
            assertTrue(f1.createNewFile());
            assertTrue(f2.createNewFile());
            assertTrue(f3.createNewFile());

            String regex = "log-(\\d+)\\.txt";
            File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir.toFile(), regex);
            assertEquals(2, matches.length);
            // order is not guaranteed, sort for deterministic assertion
            Arrays.sort(matches, (a, b) -> a.getName().compareTo(b.getName()));
            assertEquals("log-1.txt", matches[0].getName());
            assertEquals("log-2.txt", matches[1].getName());
        } finally {
            deleteRecursively(dir.toFile());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* findHighestCounter & extractCounter                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testExtractCounter_Valid() throws IOException {
        File file = File.createTempFile("log-", ".txt");
        // rename to match pattern "log-(\\d+)\\.txt"
        File renamed = new File(file.getParentFile(), "log-42.txt");
        assertTrue(file.delete());
        assertTrue(renamed.createNewFile());

        int counter = FileFilterUtil.extractCounter(renamed, "log-(\\d+)\\.txt");
        assertEquals(42, counter);
        renamed.delete();
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_Invalid() throws IOException {
        File file = File.createTempFile("invalid", ".txt");
        try {
            FileFilterUtil.extractCounter(file, "log-(\\d+)\\.txt");
        } finally {
            file.delete();
        }
    }

    @Test
    public void testFindHighestCounter() throws IOException {
        Path dir = Files.createTempDirectory("counterTest");
        try {
            File f1 = new File(dir.toFile(), "log-5.txt");
            File f2 = new File(dir.toFile(), "log-12.txt");
            File f3 = new File(dir.toFile(), "log-3.txt");
            assertTrue(f1.createNewFile());
            assertTrue(f2.createNewFile());
            assertTrue(f3.createNewFile());

            File[] array = new File[]{f1, f2, f3};
            int highest = FileFilterUtil.findHighestCounter(array, "log-(\\d+)\\.txt");
            assertEquals(12, highest);
        } finally {
            deleteRecursively(dir.toFile());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* slashify                                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSlashify() {
        String windowsPath = "C:\\logs\\app\\log.txt";
        String expected = "C:/logs/app/log.txt";
        assertEquals(expected, FileFilterUtil.slashify(windowsPath));
    }

    /* ---------------------------------------------------------------------- */
    /* removeEmptyParentDirectories                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRemoveEmptyParentDirectories_StopsAtThreeLevels() throws IOException {
        // Build a 4‑level deep directory tree: lvl0 / lvl1 / lvl2 / lvl3
        Path lvl0 = Files.createTempDirectory("lvl0");
        File lvl1 = new File(lvl0.toFile(), "lvl1");
        File lvl2 = new File(lvl1, "lvl2");
        File lvl3 = new File(lvl2, "lvl3");
        assertTrue(lvl1.mkdir());
        assertTrue(lvl2.mkdir());
        assertTrue(lvl3.mkdir());

        // Create a file inside the deepest directory
        File leafFile = new File(lvl3, "leaf.txt");
        assertTrue(leafFile.createNewFile());

        // Delete the leaf file – now lvl3 becomes empty
        assertTrue(leafFile.delete());

        // Invoke removal starting from the previously leaf file (now nonexistent)
        FileFilterUtil.removeEmptyParentDirectories(lvl3, 0);

        // lvl3, lvl2, lvl1 should be deleted (three levels), lvl0 stays
        assertFalse(lvl3.exists());
        assertFalse(lvl2.exists());
        assertFalse(lvl1.exists());
        assertTrue(lvl0.toFile().exists());

        // Clean up the top level directory
        deleteRecursively(lvl0.toFile());
    }

    @Test
    public void testRemoveEmptyParentDirectories_RecursionLimit() throws IOException {
        // Build a 5‑level deep tree to verify the limit of 3 levels
        Path root = Files.createTempDirectory("root");
        File d1 = new File(root.toFile(), "d1");
        File d2 = new File(d1, "d2");
        File d3 = new File(d2, "d3");
        File d4 = new File(d3, "d4");
        File d5 = new File(d4, "d5");
        assertTrue(d1.mkdir());
        assertTrue(d2.mkdir());
        assertTrue(d3.mkdir());
        assertTrue(d4.mkdir());
        assertTrue(d5.mkdir());

        // Create a file inside the deepest directory and then delete it
        File deepestFile = new File(d5, "data.txt");
        assertTrue(deepestFile.createNewFile());
        assertTrue(deepestFile.delete());

        // Attempt removal starting from the empty d5 directory
        FileFilterUtil.removeEmptyParentDirectories(d5, 0);

        // d5, d4, d3 should be gone (3 levels). d2 and d1 must still exist.
        assertFalse(d5.exists());
        assertFalse(d4.exists());
        assertFalse(d3.exists());
        assertTrue(d2.exists());
        assertTrue(d1.exists());

        deleteRecursively(root.toFile());
    }

    /* ---------------------------------------------------------------------- */
    /* Utility method for recursive deletion                                  */
    /* ---------------------------------------------------------------------- */

    private void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
