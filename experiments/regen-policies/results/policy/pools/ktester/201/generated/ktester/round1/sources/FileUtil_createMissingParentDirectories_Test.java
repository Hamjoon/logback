import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class FileUtil_createMissingParentDirectories_Test {

    /**
     * shared random suffix to avoid clashes between test runs
     */
    private static int diff;

    /**
     * list of files / directories that must be deleted after each test
     */
    private List<File> cleanupList;

    /**
     * a dummy context – required only because the original test suite creates a FileUtil instance,
     * but the static method under test does not need it.
     */
    private Context context = new ContextBase();

    /**
     * an instance of FileUtil – not used directly, but kept for parity with the original suite
     */
    private FileUtil fileUtil = new FileUtil(context);

    /**
     * Simple SecurityManager that denies write access to a given path
     */
    static class DenyWriteSecurityManager extends SecurityManager {

        private final Path deniedPath;

        DenyWriteSecurityManager(Path deniedPath) {
            this.deniedPath = deniedPath;
        }

        @Override
        public void checkWrite(String file) {
            if (file != null && Path.of(file).startsWith(deniedPath)) {
                throw new SecurityException("Write access denied to " + file);
            }
        }

        @Override
        public void checkPermission(Permission perm) {
            // allow everything else
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // generate a random suffix once for the whole test class
        diff = new Random().nextInt(10000);
    }

    @BeforeEach
    void setupBeforeEach() {
        cleanupList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // best‑effort cleanup – ignore failures, the OS will clean up temporary files eventually
        for (File f : cleanupList) {
            if (f != null && f.exists()) {
                if (f.isFile()) {
                    f.delete();
                } else {
                    deleteRecursively(f);
                }
            }
        }
    }

    /**
     * Helper that deletes a directory and everything underneath it.
     */
    private void deleteRecursively(File dir) {
        File[] children = dir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.isDirectory()) {
                    deleteRecursively(child);
                } else {
                    child.delete();
                }
            }
        }
        dir.delete();
    }

    /**
     * Parameter provider for the normal (non‑exceptional) scenarios.
     * Each element is an array: { description, File supplier, expectedResult }.
     */
    private static Stream<Arguments> normalCasesProvider() throws IOException {
        Path tempDir = Files.createTempDirectory("normalCases");
        // 1. orphan.txt – no parent component
        File orphan = new File("orphan.txt");
        // 2. existingParent/file.txt – parent already exists
        Path existingParent = Files.createDirectory(tempDir.resolve("existingParent"));
        File existingParentFile = existingParent.resolve("file.txt").toFile();
        // 3. a/b/c/missingParent/file.txt – multi‑level missing parents
        File multiMissing = tempDir.resolve(Paths.get("a", "b", "c", "missingParent", "file.txt")).toFile();
        // 4. readOnlyDir/cannotCreate/sub/file.txt – read‑only immediate parent
        Path readOnlyDir = Files.createDirectory(tempDir.resolve("readOnlyDir"));
        readOnlyDir.toFile().setWritable(false);
        File readOnlyTarget = readOnlyDir.resolve(Paths.get("cannotCreate", "sub", "file.txt")).toFile();
        // 5. fileAsParent – parent path points to an existing regular file
        Path fileAsParentPath = Files.createFile(tempDir.resolve("fileAsParent"));
        File fileAsParent = fileAsParentPath.resolve("child.txt").toFile();

        return Stream.of(
                Arguments.of("File without a parent directory (relative name)", orphan, true),
                Arguments.of("File whose parent already exists", existingParentFile, true),
                Arguments.of("File with multi‑level missing parents", multiMissing, true),
                Arguments.of("Parent cannot be created because immediate parent is read‑only", readOnlyTarget, false),
                Arguments.of("Parent path resolves to an existing regular file", fileAsParent, true)
        );
    }

    @Test
    void createsSingleLevelParentWhenMissing(@TempDir Path tempDir) {
        File file = tempDir.resolve("fu" + diff + "/testing.txt").toFile();
        cleanupList.add(file);
        cleanupList.add(file.getParentFile());
        assertFalse(file.getParentFile().exists(), "pre‑condition: parent directory must not exist");
        assertTrue(FileUtil.createMissingParentDirectories(file),
                "method should report success when it creates the missing parent");
        assertTrue(file.getParentFile().exists(), "parent directory should exist after invocation");
    }

    @Test
    void createsMultiLevelParentWhenMissing(@TempDir Path tempDir) {
        File file = tempDir.resolve("fu" + diff + "/bla/testing.txt").toFile();
        cleanupList.add(file);
        // bla
        cleanupList.add(file.getParentFile());
        // fu<diff>
        cleanupList.add(file.getParentFile().getParentFile());
        assertFalse(file.getParentFile().exists(), "pre‑condition: deepest parent must not exist");
        assertTrue(FileUtil.createMissingParentDirectories(file),
                "method should succeed even for multi‑level missing parents");
        assertTrue(file.getParentFile().exists(), "deepest parent directory should exist after invocation");
        assertTrue(file.getParentFile().getParentFile().exists(),
                "intermediate parent directory should also exist");
    }

    @Test
    void returnsTrueWhenParentAlreadyExists(@TempDir Path tempDir) {
        File file = tempDir.resolve("fu" + diff + "/alreadyExists.txt").toFile();
        cleanupList.add(file);
        assertTrue(file.getParentFile().mkdirs(), "setup: ensure parent hierarchy exists");
        assertTrue(FileUtil.createMissingParentDirectories(file),
                "method should return true when parent directory is already present");
    }

    @Test
    void returnsTrueWhenFileHasNoParent() {
        // relative file without any directory component
        File file = new File("testing.txt");
        assertTrue(FileUtil.createMissingParentDirectories(file),
                "method should treat a file without a parent as a no‑op and return true");
    }

    @Test
    void doesNotThrowWhenParentIsNull() {
        // File constructed with an empty string yields a null parent
        File file = new File("");
        assertTrue(FileUtil.createMissingParentDirectories(file),
                "method should gracefully handle a null parent and return true");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("normalCasesProvider")
    void testNormalScenarios(String description, File file, boolean expected) throws IOException {
        // Register everything that might need cleanup.
        cleanupList.add(file);
        if (file.getParentFile() != null) {
            cleanupList.add(file.getParentFile());
        }
        // For the read‑only case we have to restore writability after the test.
        if (!file.canWrite() && file.getParentFile() != null && !file.getParentFile().canWrite()) {
            file.getParentFile().setWritable(true);
        }
        // The method under test
        boolean result = FileUtil.createMissingParentDirectories(file);
        assertEquals(expected, result, description);
    }

    @Test
    void returnsFalseWhenParentIsReadOnly(@TempDir Path tempDir) throws IOException {
        Path readOnlyDir = Files.createDirectory(tempDir.resolve("readOnlyDir"));
        // make it non‑writable (best‑effort, works on most OSes)
        readOnlyDir.toFile().setWritable(false);
        File target = readOnlyDir.resolve("cannotCreate/sub/file.txt").toFile();
        cleanupList.add(target);
        // cannotCreate/sub
        cleanupList.add(target.getParentFile());
        cleanupList.add(readOnlyDir.toFile());
        boolean result = FileUtil.createMissingParentDirectories(target);
        assertFalse(result, "Expected false when mkdirs fails due to a non‑writable parent");
        // restore write permission so the cleanup can delete the directory
        readOnlyDir.toFile().setWritable(true);
    }

    @Test
    void throwsNullPointerExceptionWhenFileIsNull() {
        assertThrows(NullPointerException.class,
                () -> FileUtil.createMissingParentDirectories(null),
                "Passing a null reference should result in NullPointerException");
    }

    @Test
    void returnsTrueWhenParentPathIsExistingFile(@TempDir Path tempDir) throws IOException {
        Path fileAsParent = Files.createFile(tempDir.resolve("fileAsParent"));
        File child = fileAsParent.resolve("child.txt").toFile();
        cleanupList.add(child);
        cleanupList.add(fileAsParent.toFile());
        assertTrue(fileAsParent.toFile().exists() && fileAsParent.toFile().isFile(),
                "setup: parent path must be an existing regular file");
        boolean result = FileUtil.createMissingParentDirectories(child);
        assertTrue(result, "Method should return true when parent exists as a regular file");
    }

    @Test
    void propagatesSecurityExceptionWhenSecurityManagerDeniesWrite(@TempDir Path tempDir) throws IOException {
        Path protectedDir = Files.createDirectory(tempDir.resolve("protectedDir"));
        File target = protectedDir.resolve("sub/file.txt").toFile();
        cleanupList.add(target);
        cleanupList.add(protectedDir.toFile());
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new DenyWriteSecurityManager(protectedDir));
            assertThrows(SecurityException.class,
                    () -> FileUtil.createMissingParentDirectories(target),
                    "Expected SecurityException when SecurityManager denies write access");
        } finally {
            System.setSecurityManager(original);
        }
    }
}