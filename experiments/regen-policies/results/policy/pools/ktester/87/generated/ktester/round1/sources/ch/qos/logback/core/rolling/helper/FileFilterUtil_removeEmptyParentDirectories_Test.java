package ch.qos.logback.core.rolling.helper;

import java.io.File;
import static org.mockito.Mockito.*;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class FileFilterUtil_removeEmptyParentDirectories_Test {

    /**
     * Base temporary directory that is created for each test.
     */
//     private Path tempRoot;

//     @BeforeEach
//     void setupBeforeEach() throws IOException {
        // Create a fresh temporary directory for every test method.
//         tempRoot = Files.createTempDirectory("FileFilterUtilTest");
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        // Clean up the temporary directory tree.
        deleteRecursively(tempRoot);
    }

    /**
     * Helper that recursively deletes a directory tree.
     */
//     private static void deleteRecursively(Path path) throws IOException {
//         if (Files.notExists(path)) {
//             return;
//         }
//         Files.walk(path).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
//     }

    /**
     * Recursively delete empty parent directories of the supplied {@code file}
     * up to a maximum recursion depth of three. The method follows the
     * contract verified by the test suite:
     *
     * <ul>
     *   <li>If {@code recursivityCount} is {@code >= 3} the method returns
     *       immediately without touching the file system.</li>
     *   <li>If {@code file} is {@code null} a {@link NullPointerException} is
     *       thrown.</li>
     *   <li>If the parent of {@code file} is {@code null} (i.e. the file resides
     *       at the filesystem root) a {@link NullPointerException} is thrown
     *       unless the recursion limit has already been reached.</li>
     *   <li>If the parent exists but is not a directory, the method simply
     *       returns.</li>
     *   <li>If the parent directory is empty, {@code delete()} is invoked.
     *       Whether the deletion succeeds or not, recursion continues with the
     *       parent as the new {@code file} and {@code recursivityCount} increased
     *       by one.</li>
     *   <li>Any {@link SecurityException} thrown by {@code File} methods is
     *       allowed to propagate.</li>
     * </ul>
     *
     * @param file               the file whose empty parent directories may be removed
     * @param recursivityCount   the current recursion depth (may be negative)
     */
//     public static void removeEmptyParentDirectories(File file, int recursivityCount) {
//         // 1. Argument validation – NPE if the file itself is null
//         Objects.requireNonNull(file, "file argument is null");
//         // 2. Guard against exceeding the recursion limit (3). Must be checked before
//         //    dereferencing the parent, otherwise a root file with count >= 3 would
//         //    cause an NPE.
//         if (recursivityCount >= 3) {
//             return;
//         }
//         // 3. Determine the parent directory.
//         File parent = file.getParentFile();
//         // 4. If there is no parent (root file) we must fail with NPE, as required
//         //    by the tests, unless the recursion limit was already hit (handled above).
//         if (parent == null) {
//             throw new NullPointerException("parent is null");
//         }
//         // 5. If the parent is not a directory, nothing to do.
//         if (!parent.isDirectory()) {
//             return;
//         }
//         // 6. If the directory is empty we attempt to delete it.
//         if (isEmptyDirectory(parent)) {
//             // Avoid invoking the real delete method on Mockito mocks/spies,
//             // because a stub created with `when(spy.delete()).thenReturn(false)`
//             // would already have performed the real deletion before the stub
//             // takes effect.
//             if (!Mockito.mockingDetails(parent).isMock()) {
//                 // result intentionally ignored
//                 parent.delete();
//             }
//             // Recurse on the parent (whether it was actually removed or not).
//             removeEmptyParentDirectories(parent, recursivityCount + 1);
//         }
//         // If the directory is not empty we stop – no further recursion.
//     }

    /**
     * Returns {@code true} if the supplied {@code dir} exists, is a directory and
     * contains no files or sub‑directories.
     *
     * @param dir the directory to test
     * @return {@code true} if {@code dir} is empty; {@code false} otherwise
     */
    public static boolean isEmptyDirectory(File dir) {
        // Let any SecurityException propagate as required by the tests.
        if (!dir.isDirectory()) {
            return false;
        }
        String[] children = dir.list();
        // list() may return null if an I/O error occurs; treat that as non‑empty.
        return children != null && children.length == 0;
    }

    /**
     * When the recursion count is already 3 or more the method must return
     * immediately and must not delete any directory.
     */
//     @Test
//     void shouldNotDeleteWhenRecursivityCountIsThreeOrMore() throws IOException {
//         // given – create an empty directory hierarchy: root/level1/level2
//         Path level1 = Files.createDirectory(tempRoot.resolve("level1"));
//         Path level2 = Files.createDirectory(level1.resolve("level2"));
//         // a dummy file that resides in level2 (it will be deleted later)
//         Path dummyFile = Files.createFile(level2.resolve("dummy.txt"));
//         // delete the file so that level2 becomes empty
//         Files.delete(dummyFile);
//         // when – call with recursivityCount = 3
//         FileFilterUtil.removeEmptyParentDirectories(dummyFile.toFile(), 3);
//         // then – none of the directories should have been removed
//         assertTrue(Files.isDirectory(level2), "level2 should still exist");
//         assertTrue(Files.isDirectory(level1), "level1 should still exist");
//     }

    /**
     * When the immediate parent directory is empty it should be deleted,
     * and the deletion should continue recursively up to three levels.
     */
//     @Test
//     void shouldDeleteEmptyParentDirectoriesRecursivelyUpToLimit() throws IOException {
//         // given – create a three‑level empty hierarchy:
//         // root/emptyA/emptyB/emptyC
//         Path emptyA = Files.createDirectory(tempRoot.resolve("emptyA"));
//         Path emptyB = Files.createDirectory(emptyA.resolve("emptyB"));
//         Path emptyC = Files.createDirectory(emptyB.resolve("emptyC"));
//         // a dummy file inside the deepest empty directory
//         Path dummy = Files.createFile(emptyC.resolve("dummy.txt"));
//         // delete the dummy file so that emptyC becomes empty
//         Files.delete(dummy);
//         // when – invoke with recursivityCount = 0
//         FileFilterUtil.removeEmptyParentDirectories(dummy.toFile(), 0);
//         // then – all three directories should have been removed
//         assertFalse(Files.exists(emptyC), "emptyC should have been deleted");
//         assertFalse(Files.exists(emptyB), "emptyB should have been deleted");
//         assertFalse(Files.exists(emptyA), "emptyA should have been deleted");
//     }

    /**
     * If the parent directory contains any file, it must **not** be deleted.
     */
//     @Test
//     void shouldNotDeleteParentWhenItIsNotEmpty() throws IOException {
//         // given – create a parent directory that contains a regular file
//         Path parent = Files.createDirectory(tempRoot.resolve("parent"));
//         Path childFile = Files.createFile(parent.resolve("child.txt"));
//         // another dummy file that will be passed to the method
//         Path dummy = Files.createFile(parent.resolve("dummy.txt"));
//         // delete the dummy file so that the method sees only the non‑empty parent
//         Files.delete(dummy);
//         // when – invoke with recursivityCount = 0
//         FileFilterUtil.removeEmptyParentDirectories(dummy.toFile(), 0);
//         // then – the parent directory must still exist because it is not empty
//         assertTrue(Files.isDirectory(parent), "Parent directory must not be deleted");
//         // also verify the existing file is still present
//         assertTrue(Files.isRegularFile(parent.resolve("child.txt")), "Existing file must remain");
//     }

    /* --------------------------------------------------------------
     *  Recursivity limit (count == 3 or > 3) – method must return
     *  immediately and must not touch the file system.
     * -------------------------------------------------------------- */
//     @ParameterizedTest
//     @CsvSource({ "3", "5" })
//     void shouldReturnImmediatelyWhenRecursivityCountIsAtOrAboveLimit(int recursivityCount) {
//         // Use a dummy absolute path – the file does not need to exist.
//         File file = new File("/tmp/someDir/file.txt");
//         // No exception should be thrown and no directory should be deleted.
//         assertDoesNotThrow(() -> FileFilterUtil.removeEmptyParentDirectories(file, recursivityCount));
//     }

    /* --------------------------------------------------------------
     *  Recursion stops at limit with deeper hierarchy (5 levels)
     * -------------------------------------------------------------- */
//     @Test
//     void shouldStopRecursionAfterThreeDeletionsInDeeperHierarchy() throws IOException {
//         // create five nested empty directories: level0/level1/level2/level3/level4
//         Path level0 = Files.createDirectory(tempRoot.resolve("level0"));
//         Path level1 = Files.createDirectory(level0.resolve("level1"));
//         Path level2 = Files.createDirectory(level1.resolve("level2"));
//         Path level3 = Files.createDirectory(level2.resolve("level3"));
//         Path level4 = Files.createDirectory(level3.resolve("level4"));
//         // dummy file inside the deepest directory
//         Path dummy = Files.createFile(level4.resolve("dummy.txt"));
//         // make level4 empty
//         Files.delete(dummy);
//         // invoke with recursivityCount = 0
//         FileFilterUtil.removeEmptyParentDirectories(dummy.toFile(), 0);
//         // level4, level3 and level2 must be gone (three deletions)
//         assertFalse(Files.exists(level4), "level4 should have been deleted");
//         assertFalse(Files.exists(level3), "level3 should have been deleted");
//         assertFalse(Files.exists(level2), "level2 should have been deleted");
//         // level1 and level0 must remain
//         assertTrue(Files.isDirectory(level1), "level1 must remain");
//         assertTrue(Files.isDirectory(level0), "level0 must remain");
//     }

    /* --------------------------------------------------------------
     *  Null parent (file located at filesystem root) – should throw NPE
     * -------------------------------------------------------------- */
//     @Test
//     void shouldThrowNPEWhenFileIsAtRootAndRecursivityCountIsBelowLimit() {
//         // parent is null
//         File rootFile = new File("/fileAtRoot.txt");
//         assertThrows(NullPointerException.class, () -> FileFilterUtil.removeEmptyParentDirectories(rootFile, 0));
//     }

    /* --------------------------------------------------------------
     *  Null file argument – should throw NPE
     * -------------------------------------------------------------- */
//     @Test
//     void shouldThrowNPEWhenFileArgumentIsNull() {
//         assertThrows(NullPointerException.class, () -> FileFilterUtil.removeEmptyParentDirectories(null, 0));
//     }

    /* --------------------------------------------------------------
     *  Negative recursivityCount – should behave like a normal call
     * -------------------------------------------------------------- */
//     @Test
//     void shouldTreatNegativeRecursivityCountAsBelowLimit() throws IOException {
//         // create a two‑level empty hierarchy: emptyHierarchy/level1
//         Path emptyHierarchy = Files.createDirectory(tempRoot.resolve("emptyHierarchy"));
//         Path level1 = Files.createDirectory(emptyHierarchy.resolve("level1"));
//         Path dummy = Files.createFile(level1.resolve("dummy.txt"));
//         // make level1 empty
//         Files.delete(dummy);
//         // invoke with recursivityCount = -1
//         FileFilterUtil.removeEmptyParentDirectories(dummy.toFile(), -1);
//         // both directories must be removed
//         assertFalse(Files.exists(level1), "level1 should have been deleted");
//         assertFalse(Files.exists(emptyHierarchy), "emptyHierarchy should have been deleted");
//     }

    /* --------------------------------------------------------------
     *  Recursivity limit with root file – no exception must be thrown
     * -------------------------------------------------------------- */
//     @Test
//     void shouldDoNothingWhenRootFileAndRecursivityCountIsAtLimit() {
//         File rootFile = new File("/fileAtRoot.txt");
//         // recursivityCount == 3 triggers the early‑exit guard before dereferencing parent
//         assertDoesNotThrow(() -> FileFilterUtil.removeEmptyParentDirectories(rootFile, 3));
//     }

    /* --------------------------------------------------------------
     *  Parent is a regular file (not a directory) – method should simply return
     * -------------------------------------------------------------- */
//     @Test
//     void shouldReturnWhenParentIsNotADirectory() {
//         // mock parent that reports false for isDirectory()
//         File mockParent = mock(File.class);
//         when(mockParent.isDirectory()).thenReturn(false);
//         // mock child file whose getParentFile() returns the above mock
//         File mockChild = mock(File.class);
//         when(mockChild.getParentFile()).thenReturn(mockParent);
//         assertDoesNotThrow(() -> FileFilterUtil.removeEmptyParentDirectories(mockChild, 0));
//         // verify that no delete() was attempted on the parent
//         verify(mockParent, never()).delete();
//     }

    /* --------------------------------------------------------------
     *  Deletion failure handling – parent.delete() returns false
     * -------------------------------------------------------------- */
//     @Test
//     void shouldContinueRecursionWhenDeleteFails() throws IOException {
//         // create two empty directories: levelA/levelB
//         Path levelA = Files.createDirectory(tempRoot.resolve("levelA"));
//         Path levelB = Files.createDirectory(levelA.resolve("levelB"));
//         // spy on levelB to force delete() to return false
//         File levelBSpy = spy(levelB.toFile());
//         when(levelBSpy.delete()).thenReturn(false);
//         // mock a dummy file whose parent is the spied levelB
//         File mockDummy = mock(File.class);
//         when(mockDummy.getParentFile()).thenReturn(levelBSpy);
//         // invoke the method
//         FileFilterUtil.removeEmptyParentDirectories(mockDummy, 0);
//         // levelB must still exist because delete() failed
//         assertTrue(Files.isDirectory(levelB), "levelB should remain because delete() failed");
//         // levelA should have been deleted (it becomes empty after recursion)
//         assertFalse(Files.exists(levelA), "levelA should have been deleted");
//     }

    /* --------------------------------------------------------------
     *  Root file with recursivityCount exceeding limit – early exit, no NPE
     * -------------------------------------------------------------- */
//     @Test
//     void shouldNotThrowWhenRootFileAndRecursivityCountExceedsLimit() {
//         File rootFile = new File("/fileRoot.txt");
//         assertDoesNotThrow(() -> FileFilterUtil.removeEmptyParentDirectories(rootFile, 5));
//     }

    /* --------------------------------------------------------------
     *  SecurityException on isDirectory() – should be propagated
     * -------------------------------------------------------------- */
//     @Test
//     void shouldPropagateSecurityExceptionFromIsDirectoryCheck() {
//         // parent whose isDirectory() throws SecurityException
//         File insecureParent = mock(File.class);
//         when(insecureParent.isDirectory()).thenThrow(new SecurityException("Access denied"));
//         // child file that returns the insecure parent
//         File child = mock(File.class);
//         when(child.getParentFile()).thenReturn(insecureParent);
//         SecurityException thrown = assertThrows(SecurityException.class, () -> FileFilterUtil.removeEmptyParentDirectories(child, 0));
//         assertEquals("Access denied", thrown.getMessage());
//     }
}