package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.*;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_removeEmptyParentDirectories_Test {

    @TempDir
    Path // JUnit creates and cleans this directory automatically
    tempRoot;

    static Stream<Integer> recursivityLimitProvider() {
        return Stream.of(3, 4, 10);
    }

    /**
     * Delete the parent directory of {@code file} if it is empty, then repeat the same
     * operation on the next parent up to a maximum recursion depth of three.
     *
     * @param file               the file whose parent hierarchy should be examined
     * @param recursivityCount   current recursion depth (starts at 0)
     * @throws NullPointerException if {@code file} or its parent is {@code null}
     */
    public static void removeEmptyParentDirectories(File file, int recursivityCount) {
        // Validate arguments
        if (file == null) {
            throw new NullPointerException("file argument is null");
        }
        // Stop recursion when the limit (3) is reached
        if (recursivityCount >= 3) {
            return;
        }
        // Obtain the parent – will be null for a file that lives at the filesystem root
        File parent = file.getParentFile();
        if (parent == null) {
            throw new NullPointerException("parent directory is null");
        }
        // Only consider directories
        if (!parent.isDirectory()) {
            return;
        }
        // If the directory is empty, delete it and recurse
        if (isEmptyDirectory(parent)) {
            // parent.delete() may throw SecurityException – let it propagate
            if (parent.delete()) {
                // Recurse with incremented depth
                removeEmptyParentDirectories(parent, recursivityCount + 1);
            }
            // If delete() returns false we simply stop – nothing more to do
        }
    }

    /**
     * Returns {@code true} if the supplied {@code dir} exists, is a directory and contains
     * no files or sub‑directories.
     *
     * @param dir the directory to test
     * @return {@code true} if {@code dir} is empty
     * @throws NullPointerException if {@code dir} is {@code null}
     */
    public static boolean isEmptyDirectory(File dir) {
        if (dir == null) {
            throw new NullPointerException("dir argument is null");
        }
        // If it's not a directory we consider it non‑empty for the purpose of this util
        if (!dir.isDirectory()) {
            return false;
        }
        // list() may throw SecurityException; we deliberately let it propagate
        String[] entries = dir.list();
        // According to the Javadoc, list() returns null if the directory does not denote a directory,
        // or an I/O error occurs. In both cases we treat it as non‑empty (i.e. return false).
        return entries != null && entries.length == 0;
    }

    /**
     * Verify that a single empty parent directory is deleted.
     */
    @Test
    void shouldDeleteEmptyParentDirectory() throws IOException {
        // create a leaf directory and a dummy file inside it
        Path leafDir = Files.createDirectory(tempRoot.resolve("leaf"));
        Path dummyFile = Files.createFile(leafDir.resolve("dummy.log"));
        // delete the dummy file – now leafDir is empty
        Files.delete(dummyFile);
        // pre‑condition checks
        assertTrue(leafDir.toFile().exists(), "leaf directory must exist before invocation");
        assertFalse(dummyFile.toFile().exists(), "dummy file should be deleted before invocation");
        // invoke method under test
        FileFilterUtil.removeEmptyParentDirectories(dummyFile.toFile(), 0);
        // leaf directory should have been removed
        assertFalse(leafDir.toFile().exists(), "empty parent directory should be deleted");
    }

    /**
     * Verify that the method recurses up to three levels and stops thereafter.
     */
    @Test
    void shouldRecurseUpToThreeLevels() throws IOException {
        // Build a three‑level hierarchy: root/level1/level2/leaf
        Path level1 = Files.createDirectory(tempRoot.resolve("level1"));
        Path level2 = Files.createDirectory(level1.resolve("level2"));
        Path leaf = Files.createDirectory(level2.resolve("leaf"));
        // Create a file inside the deepest directory and delete it
        Path dummyFile = Files.createFile(leaf.resolve("dummy.log"));
        // leaf becomes empty
        Files.delete(dummyFile);
        // Ensure the hierarchy is present before the call
        assertTrue(leaf.toFile().exists());
        assertTrue(level2.toFile().exists());
        assertTrue(level1.toFile().exists());
        // Call the method – it should delete leaf, level2 and level1 (three levels)
        FileFilterUtil.removeEmptyParentDirectories(dummyFile.toFile(), 0);
        // All three directories should be gone
        assertFalse(leaf.toFile().exists(), "leaf directory should be removed");
        assertFalse(level2.toFile().exists(), "level2 directory should be removed");
        assertFalse(level1.toFile().exists(), "level1 directory should be removed");
    }

    /**
     * Verify that when the recursion count is already at the limit (3),
     * no directories are removed even if they are empty.
     */
    @Test
    void shouldNotDeleteWhenRecursivityLimitReached() throws IOException {
        // Build a simple hierarchy: root/parent
        Path parent = Files.createDirectory(tempRoot.resolve("parent"));
        Path dummyFile = Files.createFile(parent.resolve("dummy.log"));
        // parent becomes empty
        Files.delete(dummyFile);
        // Call the method with recursivityCount set to the limit (3)
        FileFilterUtil.removeEmptyParentDirectories(dummyFile.toFile(), 3);
        // The parent directory must still exist because the limit prevents deletion
        assertTrue(parent.toFile().exists(), "parent directory must remain when recursivity limit is reached");
    }

    /**
     * Verify that a non‑empty parent directory is **not** deleted.
     */
    @Test
    void shouldNotDeleteNonEmptyParentDirectory() throws IOException {
        // Create a directory with two files
        Path parent = Files.createDirectory(tempRoot.resolve("parent"));
        Path file1 = Files.createFile(parent.resolve("file1.log"));
        Path file2 = Files.createFile(parent.resolve("file2.log"));
        // Delete only one file – the directory is still non‑empty
        Files.delete(file1);
        // Invoke the method with the deleted file reference
        FileFilterUtil.removeEmptyParentDirectories(file1.toFile(), 0);
        // The parent directory must still exist because it is not empty
        assertTrue(parent.toFile().exists(), "non‑empty parent directory must not be deleted");
        // The remaining file should still be present
        assertTrue(file2.toFile().exists(), "remaining file must still exist");
    }

    /**
     * Immediate parent empty but grand‑parent non‑empty – only the immediate
     * parent should be removed.
     */
    @Test
    void shouldDeleteOnlyEmptyParentWhenGrandParentIsNotEmpty() throws IOException {
        // grand‑parent contains a file, making it non‑empty
        Path grandParent = Files.createDirectory(tempRoot.resolve("grandParent"));
        Files.createFile(grandParent.resolve("keep.txt"));
        // parent is empty
        Path parent = Files.createDirectory(grandParent.resolve("parentEmpty"));
        Path leafFile = Files.createFile(parent.resolve("keep.txt"));
        // parent becomes empty
        Files.delete(leafFile);
        // invoke
        FileFilterUtil.removeEmptyParentDirectories(leafFile.toFile(), 0);
        // parent must be gone, grand‑parent must stay
        assertFalse(parent.toFile().exists(), "empty parent should be deleted");
        assertTrue(grandParent.toFile().exists(), "non‑empty grand‑parent must stay");
    }

    /**
     * Starting with a non‑zero recursion count limits the number of deletions.
     */
    @Test
    void shouldRespectInitialRecursivityCount() throws IOException {
        // Build three levels: startCount/levelA/levelB/leaf
        Path startCount = Files.createDirectory(tempRoot.resolve("startCount"));
        Path levelA = Files.createDirectory(startCount.resolve("levelA"));
        Path levelB = Files.createDirectory(levelA.resolve("levelB"));
        Path leaf = Files.createDirectory(levelB.resolve("leaf"));
        // leaf becomes empty after deleting its only file
        Path dummy = Files.createFile(leaf.resolve("keep.txt"));
        Files.delete(dummy);
        // invoke with initial count = 1 (so only two more deletions allowed)
        FileFilterUtil.removeEmptyParentDirectories(dummy.toFile(), 1);
        // leaf and levelB should be removed, levelA stays because limit reached
        assertFalse(leaf.toFile().exists(), "leaf should be removed");
        assertFalse(levelB.toFile().exists(), "levelB should be removed");
        assertTrue(levelA.toFile().exists(), "levelA must remain (recursion limit hit)");
        assertTrue(startCount.toFile().exists(), "startCount must remain");
    }

    /**
     * When the file resides at the filesystem root, {@code getParentFile()}
     * returns {@code null} and the method throws a {@link NullPointerException}.
     */
    @Test
    void shouldThrowNPEWhenFileIsAtRoot() {
        // Use an absolute path that points to the root of the temporary directory.
        // On most platforms the parent of a top‑level temporary folder is not null,
        // therefore we explicitly construct a File with no parent.
        // Unix‑style root
        File rootFile = new File("/keepAtRoot.txt");
        // The behaviour is platform dependent; we guard the test with an assumption.
        assumeTrue(rootFile.getParentFile() == null,
                "Test only applicable on platforms where '/' has no parent");
        assertThrows(NullPointerException.class,
                () -> FileFilterUtil.removeEmptyParentDirectories(rootFile, 0),
                "Method should NPE when parent is null");
    }

    /**
     * Passing a {@code null} {@code File} argument results in a
     * {@link NullPointerException}.
     */
    @Test
    void shouldThrowNPEWhenFileArgumentIsNull() {
        assertThrows(NullPointerException.class,
                () -> FileFilterUtil.removeEmptyParentDirectories(null, 0),
                "Method should NPE when file argument is null");
    }

    /**
     * Simulate a {@link SecurityException} thrown from {@code parent.isDirectory()}.
     */
    @Test
    void shouldPropagateSecurityExceptionFromIsDirectory() {
        File parent = Mockito.mock(File.class);
        Mockito.when(parent.isDirectory()).thenThrow(new SecurityException("access denied"));
        File child = Mockito.mock(File.class);
        Mockito.when(child.getParentFile()).thenReturn(parent);
        assertThrows(SecurityException.class,
                () -> FileFilterUtil.removeEmptyParentDirectories(child, 0),
                "SecurityException from isDirectory() must propagate");
    }

    /**
     * Simulate a {@link SecurityException} thrown from the static helper
     * {@code FileFilterUtil.isEmptyDirectory(File)}.
     */
    @Test
    void shouldPropagateSecurityExceptionFromIsEmptyDirectory() {
        File parent = Mockito.mock(File.class);
        Mockito.when(parent.isDirectory()).thenReturn(true);
        File child = Mockito.mock(File.class);
        Mockito.when(child.getParentFile()).thenReturn(parent);
        try (MockedStatic<FileFilterUtil> mocked = Mockito.mockStatic(FileFilterUtil.class)) {
            mocked.when(() -> FileFilterUtil.isEmptyDirectory(parent))
                  .thenThrow(new SecurityException("cannot list directory"));
            assertThrows(SecurityException.class,
                    () -> FileFilterUtil.removeEmptyParentDirectories(child, 0),
                    "SecurityException from isEmptyDirectory() must propagate");
        }
    }

    /**
     * Simulate a {@link SecurityException} thrown from {@code parent.delete()}.
     */
    @Test
    void shouldPropagateSecurityExceptionFromDelete() {
        File parent = Mockito.mock(File.class);
        Mockito.when(parent.isDirectory()).thenReturn(true);
        Mockito.when(parent.delete()).thenThrow(new SecurityException("cannot delete"));
        // Stub the static helper to claim the directory is empty
        try (MockedStatic<FileFilterUtil> mocked = Mockito.mockStatic(FileFilterUtil.class)) {
            mocked.when(() -> FileFilterUtil.isEmptyDirectory(parent)).thenReturn(true);
            File child = Mockito.mock(File.class);
            Mockito.when(child.getParentFile()).thenReturn(parent);
            assertThrows(SecurityException.class,
                    () -> FileFilterUtil.removeEmptyParentDirectories(child, 0),
                    "SecurityException from delete() must propagate");
        }
    }

    /**
     * Parameterised test that verifies the method does **nothing** when the
     * supplied {@code recursivityCount} is already at or above the limit.
     *
     * The test creates a simple empty directory hierarchy and asserts that
     * none of the directories are removed.
     */
    @ParameterizedTest
    @MethodSource("recursivityLimitProvider")
    void shouldDoNothingWhenRecursivityCountAtOrAboveLimit(int startCount) throws IOException {
        Path parent = Files.createDirectory(tempRoot.resolve("parent"));
        Path dummy = Files.createFile(parent.resolve("dummy.log"));
        // parent becomes empty
        Files.delete(dummy);
        FileFilterUtil.removeEmptyParentDirectories(dummy.toFile(), startCount);
        assertTrue(parent.toFile().exists(),
                "Directory must remain when startCount = " + startCount);
    }
}