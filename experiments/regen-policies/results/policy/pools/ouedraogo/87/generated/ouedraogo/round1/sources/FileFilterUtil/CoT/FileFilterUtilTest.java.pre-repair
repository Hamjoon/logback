package ch.qos.logback.core.rolling.helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.PatternSyntaxException;

public class FileFilterUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper fields for temporary directories used in several tests          */
    /* --------------------------------------------------------------------- */
    private Path tempRoot;

    @Before
    public void setUp() throws IOException {
        tempRoot = Files.createTempDirectory("FileFilterUtilTest");
    }

    @After
    public void tearDown() throws IOException {
        // Recursively delete the temporary directory tree
        deleteRecursively(tempRoot.toFile());
    }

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

    /* --------------------------------------------------------------------- */
    /* 1. sortFileArrayByName & reverseSortFileArrayByName                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSortFileArrayByName_basic() {
        File f1 = new File("b.txt");
        File f2 = new File("a.txt");
        File f3 = new File("c.txt");
        File[] array = new File[]{f1, f2, f3};

        FileFilterUtil.sortFileArrayByName(array);

        assertEquals("a.txt", array[0].getName());
        assertEquals("b.txt", array[1].getName());
        assertEquals("c.txt", array[2].getName());
    }

    @Test
    public void testReverseSortFileArrayByName_basic() {
        File f1 = new File("a.txt");
        File f2 = new File("b.txt");
        File f3 = new File("c.txt");
        File[] array = new File[]{f1, f2, f3};

        FileFilterUtil.reverseSortFileArrayByName(array);

        assertEquals("c.txt", array[0].getName());
        assertEquals("b.txt", array[1].getName());
        assertEquals("a.txt", array[2].getName());
    }

    @Test(expected = NullPointerException.class)
    public void testSortFileArrayByName_nullArray() {
        FileFilterUtil.sortFileArrayByName(null);
    }

    @Test
    public void testSortFileArrayByName_emptyArray() {
        File[] empty = new File[0];
        FileFilterUtil.sortFileArrayByName(empty);
        assertEquals(0, empty.length);
    }

    @Test
    public void testReverseSortFileArrayByName_emptyArray() {
        File[] empty = new File[0];
        FileFilterUtil.reverseSortFileArrayByName(empty);
        assertEquals(0, empty.length);
    }

    /* --------------------------------------------------------------------- */
    /* 2. afterLastSlash                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAfterLastSlash_noSlash() {
        assertEquals("filename", FileFilterUtil.afterLastSlash("filename"));
    }

    @Test
    public void testAfterLastSlash_singleSlash() {
        assertEquals("file.txt", FileFilterUtil.afterLastSlash("/path/to/file.txt"));
    }

    @Test
    public void testAfterLastSlash_trailingSlash() {
        assertEquals("", FileFilterUtil.afterLastSlash("/path/to/"));
    }

    @Test
    public void testAfterLastSlash_multipleSlashes() {
        assertEquals("last", FileFilterUtil.afterLastSlash("a/b/c/last"));
    }

    /* --------------------------------------------------------------------- */
    /* 3. isEmptyDirectory                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsEmptyDirectory_true() throws IOException {
        File emptyDir = Files.createDirectory(tempRoot.resolve("empty")).toFile();
        assertTrue(FileFilterUtil.isEmptyDirectory(emptyDir));
    }

    @Test
    public void testIsEmptyDirectory_false() throws IOException {
        File nonEmpty = Files.createDirectory(tempRoot.resolve("nonEmpty")).toFile();
        Files.createFile(tempRoot.resolve("nonEmpty/file.txt"));
        assertFalse(FileFilterUtil.isEmptyDirectory(nonEmpty));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_notADirectory() throws IOException {
        File regularFile = Files.createFile(tempRoot.resolve("regular.txt")).toFile();
        FileFilterUtil.isEmptyDirectory(regularFile);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyDirectory_nonExistingPath() {
        File nonExisting = new File(tempRoot.toFile(), "doesNotExist");
        FileFilterUtil.isEmptyDirectory(nonExisting);
    }

    /* --------------------------------------------------------------------- */
    /* 4. filesInFolderMatchingStemRegex                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFilesInFolderMatchingStemRegex_nullFile() {
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_notDirectory() throws IOException {
        File regularFile = Files.createFile(tempRoot.resolve("regular.txt")).toFile();
        File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_matching() throws IOException {
        File dir = Files.createDirectory(tempRoot.resolve("logs")).toFile();
        Files.createFile(dir.toPath().resolve("app-2021.log"));
        Files.createFile(dir.toPath().resolve("app-2022.log"));
        Files.createFile(dir.toPath().resolve("readme.txt"));

        // regex that matches files ending with ".log"
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "app-\\d{4}\\.log");
        assertThat(matches.length, is(2));
        assertThat(matches[0].getName(), anyOf(is("app-2021.log"), is("app-2022.log")));
        assertThat(matches[1].getName(), anyOf(is("app-2021.log"), is("app-2022.log")));
    }

    @Test
    public void testFilesInFolderMatchingStemRegex_noMatch() throws IOException {
        File dir = Files.createDirectory(tempRoot.resolve("emptyMatch")).toFile();
        Files.createFile(dir.toPath().resolve("a.txt"));
        File[] matches = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "nonexistent.*");
        assertEquals(0, matches.length);
    }

    @Test(expected = PatternSyntaxException.class)
    public void testFilesInFolderMatchingStemRegex_invalidRegex() throws IOException {
        File dir = Files.createDirectory(tempRoot.resolve("invalidRegex")).toFile();
        FileFilterUtil.filesInFolderMatchingStemRegex(dir, "*invalid[");
    }

    /* --------------------------------------------------------------------- */
    /* 5. extractCounter & findHighestCounter                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testExtractCounter_valid() throws IOException {
        File file = Files.createFile(tempRoot.resolve("log-001.txt")).toFile();
        int counter = FileFilterUtil.extractCounter(file, "log-(\\d{3})\\.txt");
        assertEquals(1, counter);
    }

    @Test(expected = IllegalStateException.class)
    public void testExtractCounter_noMatch() throws IOException {
        File file = Files.createFile(tempRoot.resolve("log.txt")).toFile();
        FileFilterUtil.extractCounter(file, "log-(\\d+)\\.txt");
    }

    @Test(expected = NumberFormatException.class)
    public void testExtractCounter_nonNumeric() throws IOException {
        File file = Files.createFile(tempRoot.resolve("log-ABC.txt")).toFile();
        FileFilterUtil.extractCounter(file, "log-([A-Z]+)\\.txt");
    }

    @Test
    public void testFindHighestCounter_multipleFiles() throws IOException {
        File dir = Files.createDirectory(tempRoot.resolve("counters")).toFile();
        Files.createFile(dir.toPath().resolve("file-5.log"));
        Files.createFile(dir.toPath().resolve("file-12.log"));
        Files.createFile(dir.toPath().resolve("file-3.log"));

        File[] files = dir.listFiles((d, name) -> name.matches("file-\\d+\\.log"));
        int highest = FileFilterUtil.findHighestCounter(files, "file-(\\d+)\\.log");
        assertEquals(12, highest);
    }

    @Test
    public void testFindHighestCounter_emptyArray() {
        File[] empty = new File[0];
        int highest = FileFilterUtil.findHighestCounter(empty, ".*");
        assertEquals(Integer.MIN_VALUE, highest);
    }

    /* --------------------------------------------------------------------- */
    /* 6. slashify                                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSlashify_simple() {
        assertEquals("a/b/c", FileFilterUtil.slashify("a\\b\\c"));
    }

    @Test
    public void testSlashify_mixedSeparators() {
        assertEquals("a/b/c/d", FileFilterUtil.slashify("a\\b/c\\d"));
    }

    @Test
    public void testSlashify_noBackslashes() {
        assertEquals("already/forward", FileFilterUtil.slashify("already/forward"));
    }

    @Test
    public void testSlashify_emptyString() {
        assertEquals("", FileFilterUtil.slashify(""));
    }

    /* --------------------------------------------------------------------- */
    /* 7. removeEmptyParentDirectories                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemoveEmptyParentDirectories_deletesEmptyParents() throws IOException {
        // Build a three‑level directory tree: root/tmp/level1/level2/level3
        Path level1 = Files.createDirectory(tempRoot.resolve("level1"));
        Path level2 = Files.createDirectory(level1.resolve("level2"));
        Path level3 = Files.createDirectory(level2.resolve("level3"));
        File targetFile = Files.createFile(level3.resolve("file.txt")).toFile();

        // Ensure all parent directories are empty before deletion
        assertTrue(level3.toFile().isDirectory());
        assertTrue(level2.toFile().isDirectory());
        assertTrue(level1.toFile().isDirectory());

        // Invoke removal starting from the file itself
        FileFilterUtil.removeEmptyParentDirectories(targetFile, 0);

        // level3 now contains a file, so it should NOT be deleted
        assertTrue(level3.toFile().exists());

        // level2 and level1 are empty after level3's file remains, they should be deleted
        assertFalse(level2.toFile().exists());
        assertFalse(level1.toFile().exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_respectsRecursivityLimit() throws IOException {
        // Create four nested empty directories
        Path d1 = Files.createDirectory(tempRoot.resolve("d1"));
        Path d2 = Files.createDirectory(d1.resolve("d2"));
        Path d3 = Files.createDirectory(d2.resolve("d3"));
        Path d4 = Files.createDirectory(d3.resolve("d4"));
        File dummy = Files.createFile(d4.resolve("dummy.txt")).toFile();

        // Start removal from d4's file with recursivityCount = 3 (limit reached)
        FileFilterUtil.removeEmptyParentDirectories(dummy, 3);

        // No directory should have been removed because the limit stopped the recursion
        assertTrue(d4.toFile().exists());
        assertTrue(d3.toFile().exists());
        assertTrue(d2.toFile().exists());
        assertTrue(d1.toFile().exists());
    }

    @Test
    public void testRemoveEmptyParentDirectories_nonEmptyParentNotDeleted() throws IOException {
        // Create a parent with a file inside, then a child directory
        Path parent = Files.createDirectory(tempRoot.resolve("parent"));
        Files.createFile(parent.resolve("keep.txt"));
        Path child = Files.createDirectory(parent.resolve("child"));
        File target = Files.createFile(child.resolve("target.txt")).toFile();

        // Attempt removal; parent is not empty, so it must stay
        FileFilterUtil.removeEmptyParentDirectories(target, 0);

        assertTrue(parent.toFile().exists());
        assertTrue(child.toFile().exists());
    }

    /* --------------------------------------------------------------------- */
    /* Helper method to create a temporary file with a given name inside a    */
    /* directory (used in counter related tests)                             */
    /* --------------------------------------------------------------------- */
    private File createTempFile(Path dir, String name) throws IOException {
        return Files.createFile(dir.resolve(name)).toFile();
    }
}
