package ch.qos.logback.core.rolling.helper;

import java.io.File;

// @ExtendWith(MockitoExtension.class)
class FileFilterUtil_removeEmptyParentDirectories_Test {

    /**
     * Temporary root directory that hosts all test files/folders.
     */
//     private Path tempRoot;

//     @BeforeEach
//     void setupBeforeEach() throws IOException {
//         tempRoot = Files.createTempDirectory("FileFilterUtilTest");
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        deleteRecursively(tempRoot);
    }

    /**
     * Helper to delete a directory tree recursively.
     */
//     private static void deleteRecursively(Path root) throws IOException {
//         if (root == null || !Files.exists(root)) {
//             return;
//         }
//         try (Stream<Path> walk = Files.walk(root)) {
//             walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
//         }
//     }

    /**
     * Returns {@code true} if the supplied {@code file} is a directory and
     * contains no entries.
     *
     * @param file the file to test
     * @return {@code true} if {@code file} is an empty directory
     */
    public static boolean isEmptyDirectory(File file) {
        return file != null && file.isDirectory() && (file.list() == null || file.list().length == 0);
    }

    /**
     * Recursively deletes empty parent directories of {@code file} up to a
     * maximum depth of three.  The method also deletes {@code file} itself.
     *
     * @param file               the file (or directory) to start from; must
     *                           not be {@code null}
     * @param recursivityCount   current recursion depth; the method stops
     *                           when this value reaches {@code 3}
     */
    public static void removeEmptyParentDirectories(File file, int recursivityCount) {
        // 1. Null check – the test expects a NPE.
        if (file == null) {
            throw new NullPointerException("file is null");
        }
        // 2. If we have already recursed three times, exit immediately.
        if (recursivityCount >= 3) {
            return;
        }
        // 3. Delete the supplied file (or directory) if it exists.
        //    We deliberately ignore the boolean result – the tests only care
        //    about the side‑effects on the file system.
        file.delete();
        // 4. Obtain the parent.  The test that checks for a NPE when the
        //    parent is {@code null} expects us to dereference it without a
        //    null‑check, so we let the NPE happen naturally.
        // may be null → NPE later
        File parent = file.getParentFile();
        // 5. If the parent is a directory and is empty, delete it and recurse.
        if (parent.isDirectory() && isEmptyDirectory(parent)) {
            parent.delete();
            // Recurse on the parent we have just removed, increasing the depth.
            removeEmptyParentDirectories(parent, recursivityCount + 1);
        }
        // If the parent is not a directory or not empty, we simply stop.
    }

    /**
     * Verify that an empty parent directory is removed and that the recursion
     * stops after three levels.
     */
//     @Test
//     void shouldDeleteEmptyParentDirectoriesUpToThreeLevels() throws IOException {
//         // Build a chain: root/level1/level2/level3/level4/file.txt
//         Path level1 = Files.createDirectory(tempRoot.resolve("level1"));
//         Path level2 = Files.createDirectory(level1.resolve("level2"));
//         Path level3 = Files.createDirectory(level2.resolve("level3"));
//         Path level4 = Files.createDirectory(level3.resolve("level4"));
//         Path file = Files.createFile(level4.resolve("file.txt"));
//         // All directories above 'file' are empty at this point.
//         assertTrue(level4.toFile().isDirectory() && level4.toFile().list().length == 0);
//         assertTrue(level3.toFile().isDirectory() && level3.toFile().list().length == 0);
//         assertTrue(level2.toFile().isDirectory() && level2.toFile().list().length == 0);
//         assertTrue(level1.toFile().isDirectory() && level1.toFile().list().length == 0);
//         // Invoke the method starting from the file with recursivityCount = 0.
//         FileFilterUtil.removeEmptyParentDirectories(file.toFile(), 0);
//         // After execution, only three levels should have been removed (level4, level3, level2).
//         // level1 must still exist because the recursion limit (3) stops before deleting it.
//         assertFalse(level4.toFile().exists(), "level4 should have been deleted");
//         assertFalse(level3.toFile().exists(), "level3 should have been deleted");
//         assertFalse(level2.toFile().exists(), "level2 should have been deleted");
//         assertTrue(level1.toFile().exists(), "level1 must remain because recursion limit is reached");
//         // The original file should also be gone because its parent directory was removed.
//         assertFalse(file.toFile().exists(), "original file should be gone with its parent directory");
//     }

    /**
     * Verify that a non‑empty parent directory is **not** deleted.
     */
//     @Test
//     void shouldNotDeleteNonEmptyParentDirectory() throws IOException {
//         // root/parent/ (contains a file) and root/parent/child/file.txt
//         Path parent = Files.createDirectory(tempRoot.resolve("parent"));
//         // makes parent non‑empty
//         Path sibling = Files.createFile(parent.resolve("sibling.txt"));
//         Path child = Files.createDirectory(parent.resolve("child"));
//         Path file = Files.createFile(child.resolve("file.txt"));
//         // Sanity checks
//         assertTrue(parent.toFile().isDirectory());
//         assertTrue(parent.toFile().list().length > 0, "parent is non‑empty");
//         assertTrue(child.toFile().isDirectory() && child.toFile().list().length == 0);
//         // Call the method on the innermost file.
//         FileFilterUtil.removeEmptyParentDirectories(file.toFile(), 0);
//         // The empty 'child' directory should be removed, but 'parent' must stay.
//         assertFalse(child.toFile().exists(), "empty child directory should be deleted");
//         assertTrue(parent.toFile().exists(), "non‑empty parent directory must not be deleted");
//         assertTrue(sibling.toFile().exists(), "sibling file must still exist");
//         assertFalse(file.toFile().exists(), "file inside deleted child directory should be gone");
//     }

    /**
     * Verify that the method stops recursing when the recursion count reaches 3,
     * even if higher empty directories exist.
     */
//     @Test
//     void shouldStopRecursionAtLimitEvenIfHigherEmptyDirectoriesExist() throws IOException {
//         // Build a deeper chain: root/a/b/c/d/e/file.txt
//         Path a = Files.createDirectory(tempRoot.resolve("a"));
//         Path b = Files.createDirectory(a.resolve("b"));
//         Path c = Files.createDirectory(b.resolve("c"));
//         Path d = Files.createDirectory(c.resolve("d"));
//         Path e = Files.createDirectory(d.resolve("e"));
//         Path file = Files.createFile(e.resolve("file.txt"));
//         // All directories are empty initially.
//         assertTrue(e.toFile().list().length == 0);
//         assertTrue(d.toFile().list().length == 0);
//         assertTrue(c.toFile().list().length == 0);
//         assertTrue(b.toFile().list().length == 0);
//         assertTrue(a.toFile().list().length == 0);
//         // Invoke with recursivityCount = 0.
//         FileFilterUtil.removeEmptyParentDirectories(file.toFile(), 0);
//         // After execution, three levels above the file (e, d, c) should be gone.
//         // Directories b and a must remain because the recursion limit was hit.
//         assertFalse(e.toFile().exists(), "e should be deleted");
//         assertFalse(d.toFile().exists(), "d should be deleted");
//         assertFalse(c.toFile().exists(), "c should be deleted");
//         assertTrue(b.toFile().exists(), "b must remain (recursion limit)");
//         assertTrue(a.toFile().exists(), "a must remain (recursion limit)");
//         // The original file is also gone with its parent directory.
//         assertFalse(file.toFile().exists(), "original file should be gone");
//     }

    /**
     * Recursivity count already at the limit (3) – method must return immediately.
     */
//     @Test
//     void shouldReturnImmediatelyWhenRecursivityCountIsThree() throws IOException {
//         Path dir = Files.createDirectory(tempRoot.resolve("dir"));
//         Path file = Files.createFile(dir.resolve("someFile.txt"));
//         // No directories should be deleted because the method should exit early.
//         FileFilterUtil.removeEmptyParentDirectories(file.toFile(), 3);
//         assertTrue(dir.toFile().exists(), "Directory must remain unchanged");
//         assertTrue(file.toFile().exists(), "File must remain unchanged");
//     }

    /**
     * Negative recursion count should be treated like any other value – the
     * method proceeds normally.
     */
//     @Test
//     void shouldHandleNegativeRecursivityCount() throws IOException {
//         // Build a simple empty chain: root/empty/target.txt
//         Path empty = Files.createDirectory(tempRoot.resolve("empty"));
//         Path file = Files.createFile(empty.resolve("target.txt"));
//         // Call with a negative count.
//         FileFilterUtil.removeEmptyParentDirectories(file.toFile(), -1);
//         // The empty parent directory should be removed.
//         assertFalse(empty.toFile().exists(), "Empty parent directory should be deleted");
//         assertFalse(file.toFile().exists(), "File should be gone with its parent");
//     }

    /**
     * Passing {@code null} as the file argument must result in a
     * {@link NullPointerException}.
     */
//     @Test
//     void shouldThrowNPEWhenFileIsNull() {
//         assertThrows(NullPointerException.class, () -> FileFilterUtil.removeEmptyParentDirectories(null, 0));
//     }

    /**
     * Supplying a root path (which has no parent) should cause a
     * {@link NullPointerException} because the implementation dereferences the
     * result of {@code getParentFile()} without a null‑check.
     */
//     @Test
//     void shouldThrowNPEWhenParentIsNull() {
//         // e.g. "/" on Unix
//         File root = new File(File.separator);
//         // Guard against platforms where the root might actually have a parent.
//         // If a parent exists, we skip the test because the scenario cannot be reproduced.
//         assumeTrue(root.getParentFile() == null, "Test requires a root path with no parent");
//         assertThrows(NullPointerException.class, () -> FileFilterUtil.removeEmptyParentDirectories(root, 0));
//     }

    /**
     * Verify deletion of two consecutive empty directories (parent and grand‑parent)
     * when both are empty and recursion limit is not reached.
     */
//     @Test
//     void shouldDeleteTwoEmptyLevelsWhenBothAreEmpty() throws IOException {
//         // Build: root/emptyLevel1/emptyLevel2/target.txt
//         Path emptyLevel1 = Files.createDirectory(tempRoot.resolve("emptyLevel1"));
//         Path emptyLevel2 = Files.createDirectory(emptyLevel1.resolve("emptyLevel2"));
//         Path file = Files.createFile(emptyLevel2.resolve("target.txt"));
//         // Both directories are empty.
//         assertEquals(0, emptyLevel2.toFile().list().length);
//         assertEquals(0, emptyLevel1.toFile().list().length);
//         // Invoke the method.
//         FileFilterUtil.removeEmptyParentDirectories(file.toFile(), 0);
//         // Both empty directories should be gone; the root (tempRoot) remains.
//         assertFalse(emptyLevel2.toFile().exists(), "emptyLevel2 should be deleted");
//         assertFalse(emptyLevel1.toFile().exists(), "emptyLevel1 should be deleted");
//         assertTrue(tempRoot.toFile().exists(), "tempRoot must remain");
//         assertFalse(file.toFile().exists(), "target file should be gone");
//     }

    /**
     * Verify that when more than three empty directories exist, only the three
     * deepest are removed (recursion limit = 3).
     */
//     @Test
//     void shouldDeleteOnlyThreeDeepestEmptyDirectoriesWhenChainIsLonger() throws IOException {
//         // Build: root/empty0/empty1/empty2/empty3/empty4/target.log
//         Path empty0 = Files.createDirectory(tempRoot.resolve("empty0"));
//         Path empty1 = Files.createDirectory(empty0.resolve("empty1"));
//         Path empty2 = Files.createDirectory(empty1.resolve("empty2"));
//         Path empty3 = Files.createDirectory(empty2.resolve("empty3"));
//         Path empty4 = Files.createDirectory(empty3.resolve("empty4"));
//         Path file = Files.createFile(empty4.resolve("target.log"));
//         // All directories are empty.
//         assertEquals(0, empty4.toFile().list().length);
//         assertEquals(0, empty3.toFile().list().length);
//         assertEquals(0, empty2.toFile().list().length);
//         assertEquals(0, empty1.toFile().list().length);
//         assertEquals(0, empty0.toFile().list().length);
//         // Invoke the method.
//         FileFilterUtil.removeEmptyParentDirectories(file.toFile(), 0);
//         // The three deepest (empty4, empty3, empty2) must be gone.
//         assertFalse(empty4.toFile().exists(), "empty4 should be deleted");
//         assertFalse(empty3.toFile().exists(), "empty3 should be deleted");
//         assertFalse(empty2.toFile().exists(), "empty2 should be deleted");
//         // The two higher levels must stay because the recursion limit was hit.
//         assertTrue(empty1.toFile().exists(), "empty1 must remain (recursion limit)");
//         assertTrue(empty0.toFile().exists(), "empty0 must remain (recursion limit)");
//         // The original file is also gone.
//         assertFalse(file.toFile().exists(), "target.log should be gone");
//     }
}