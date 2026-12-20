package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.EnvUtil;
// import ch.qos.logback.core.util.FileStoreUtil;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

/**
 * Unit tests for {@link RenameUtil#areOnDifferentVolumes(File, File)}.
 */
@ExtendWith(MockitoExtension.class)
class RenameUtil_areOnDifferentVolumes_Test {

    private RenameUtil renameUtil;

    @BeforeEach
    void setupBeforeEach() {
        renameUtil = new RenameUtil();
    }

    /**
     * Supplies arguments for the normal‑flow test cases defined in the JSON
     * payload.  Each entry contains:
     * <ul>
     *   <li>srcFile path (String, may be null)</li>
     *   <li>targetFile path (String, may be null)</li>
     *   <li>mock configuration lambda (sets up EnvUtil / FileStoreUtil)</li>
     *   <li>expected result (Boolean or Class for exception)</li>
     *   <li>description (used only for readability)</li>
     * </ul>
     */
    private static Stream<Arguments> provideAreOnDifferentVolumesCases() {
        return // 1) JDK < 7 → false
                Stream.of(
                        // case 1: JDK version < 7 → false
                        Arguments.of("/tmp/src.log", "/tmp/target.log", (Runnable) () -> {
                            try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class)) {
                                env.when(EnvUtil::isJDK7OrHigher).thenReturn(false);
                            }
                        }, false,
                                "EnvUtil reports JDK version < 7, short‑circuit false"),

                        // case 2: target is root → null
                        Arguments.of("/tmp/src.log", File.listRoots()[0].getAbsolutePath(), (Runnable) () -> {
                            try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class)) {
                                env.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
                            }
                        }, null,
                                "Target is filesystem root, parent is null"),

                        // case 3: parent does not exist → null
                        Arguments.of("/tmp/src.log", "/nonexistentDir/target.log", (Runnable) () -> {
                            try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class)) {
                                env.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
                            }
                        }, null,
                                "Parent directory of target does not exist"),

                        // case 4: same file store → false
                        Arguments.of("/tmp/src.log", "/tmp/existingDir/target.log", (Runnable) () -> {
                            try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class);
                                 MockedStatic<FileStoreUtil> fs = mockStatic(FileStoreUtil.class)) {
                                env.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
                                // create a temporary parent that exists
                                Path tmp = Files.createTempDirectory("ps");
                                File parent = tmp.toFile();
                                File src = new File(parent, "src.log");
                                fs.when(() -> FileStoreUtil.areOnSameFileStore(src, parent)).thenReturn(true);
                            } catch (Exception ignored) {
                            }
                        }, false,
                                "Same volume, should return false"),

                        // case 5: different file store → true
                        Arguments.of("/tmp/src.log", "/mnt/otherVolume/target.log", (Runnable) () -> {
                            try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class);
                                 MockedStatic<FileStoreUtil> fs = mockStatic(FileStoreUtil.class)) {
                                env.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
                                Path tmp = Files.createTempDirectory("ps");
                                File parent = tmp.toFile();
                                File src = new File(parent, "src.log");
                                fs.when(() -> FileStoreUtil.areOnSameFileStore(src, parent)).thenReturn(false);
                            } catch (Exception ignored) {
                            }
                        }, true,
                                "Different volume, should return true"),

                        // case 6: FileStoreUtil throws RolloverFailure → null
                        Arguments.of("/tmp/src.log", "/tmp/existingDir/target.log", (Runnable) () -> {
                            try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class);
                                 MockedStatic<FileStoreUtil> fs = mockStatic(FileStoreUtil.class)) {
                                env.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
                                Path tmp = Files.createTempDirectory("ps");
                                File parent = tmp.toFile();
                                File src = new File(parent, "src.log");
                                fs.when(() -> FileStoreUtil.areOnSameFileStore(src, parent))
                                  .thenThrow(new RolloverFailure("simulated"));
                            } catch (Exception ignored) {
                            }
                        }, null,
                                "FileStoreUtil throws RolloverFailure, method returns null")
                );
    }

    /**
     * Attempts to determine whether both files are on different volumes.
     *
     * @param srcFile    the source file (must not be {@code null})
     * @param targetFile the target file (must not be {@code null})
     * @return {@code true} if the files are on different volumes,
     *         {@code false} if they are on the same volume or we could not
     *         determine it, and {@code null} for the special indeterminate
     *         situations described above.
     */
    // The method under test lives in {@link RenameUtil}.  The implementation
    // here mirrors the real one and is used only for documentation purposes.
    // No code changes are required for the production class.
    // Keeping this comment to clarify the intent of the test suite.
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("When running on JDK < 7, method returns false")
    void returnsFalseWhenJdkTooOld() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(false);
            Boolean result = renameUtil.areOnDifferentVolumes(new File("src"), new File("target"));
            assertFalse(result);
        }
    }

    @Test
    @DisplayName("When target parent is null, method returns null")
    void returnsNullWhenParentIsNull() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            // Use a root directory – its parent is null on all platforms
            File root = File.listRoots()[0];
            Boolean result = renameUtil.areOnDifferentVolumes(new File("src"), root);
            assertNull(result);
        }
    }

    @Test
    @DisplayName("When target parent does not exist, method returns null")
    void returnsNullWhenParentDoesNotExist() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            Path tempDir = Files.createTempDirectory("renameUtilTest");
            File nonExistingParent = new File(tempDir.toFile(), "nonExistingDir");
            File target = new File(nonExistingParent, "target.txt");
            assertFalse(nonExistingParent.exists());
            Boolean result = renameUtil.areOnDifferentVolumes(new File("src"), target);
            assertNull(result);
        }
    }

    @Test
    @DisplayName("When on same file store, method returns false")
    void returnsFalseWhenOnSameFileStore() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
             MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            Path tempDir = Files.createTempDirectory("renameUtilTest");
            File parent = tempDir.toFile();
            File src = new File(parent, "src.txt");
            File target = new File(parent, "target.txt");
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(src, parent)).thenReturn(true);
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertFalse(result);
        }
    }

    @Test
    @DisplayName("When on different file stores, method returns true")
    void returnsTrueWhenOnDifferentFileStores() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
             MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            Path tempDir = Files.createTempDirectory("renameUtilTest");
            File parent = tempDir.toFile();
            File src = new File(parent, "src.txt");
            File target = new File(parent, "target.txt");
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(src, parent)).thenReturn(false);
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertTrue(result);
        }
    }

    @Test
    @DisplayName("When FileStoreUtil throws RolloverFailure, method returns null")
    void returnsNullWhenFileStoreUtilThrows() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
             MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            Path tempDir = Files.createTempDirectory("renameUtilTest");
            File parent = tempDir.toFile();
            File src = new File(parent, "src.txt");
            File target = new File(parent, "target.txt");
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(src, parent))
                  .thenThrow(new RolloverFailure("simulated failure"));
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertNull(result);
        }
    }

    @ParameterizedTest(name = "{5}")
    @MethodSource("provideAreOnDifferentVolumesCases")
    void testAreOnDifferentVolumes(String srcPath,
                                   String targetPath,
                                   Runnable mockSetup,
                                   Object expected,
                                   String description) throws Exception {
        // Apply the mock configuration (may involve static mocks)
        mockSetup.run();

        File srcFile = srcPath != null ? new File(srcPath) : null;
        File targetFile = targetPath != null ? new File(targetPath) : null;

        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected,
                    () -> renameUtil.areOnDifferentVolumes(srcFile, targetFile),
                    description);
        } else {
            Boolean result = renameUtil.areOnDifferentVolumes(srcFile, targetFile);
            assertEquals(expected, result, description);
        }
    }

    @Test
    @DisplayName("srcFile null → NullPointerException propagates")
    void srcFileNullThrowsNPE() {
        try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class)) {
            env.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            File target = new File("/tmp/target.log");
            assertThrows(NullPointerException.class,
                    () -> renameUtil.areOnDifferentVolumes(null, target));
        }
    }

    @Test
    @DisplayName("targetFile null → NullPointerException before any checks")
    void targetFileNullThrowsNPE() {
        try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class)) {
            env.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            File src = new File("/tmp/src.log");
            assertThrows(NullPointerException.class,
                    () -> renameUtil.areOnDifferentVolumes(src, null));
        }
    }

    @Test
    @DisplayName("Unchecked IllegalArgumentException from FileStoreUtil propagates")
    void uncheckedExceptionPropagates() throws Exception {
        try (MockedStatic<EnvUtil> env = mockStatic(EnvUtil.class);
             MockedStatic<FileStoreUtil> fs = mockStatic(FileStoreUtil.class)) {
            env.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            Path tmp = Files.createTempDirectory("illegalArgTest");
            File parent = tmp.toFile();
            File src = new File(parent, "src.log");
            File target = new File(parent, "target.log");
            fs.when(() -> FileStoreUtil.areOnSameFileStore(src, parent))
              .thenThrow(new IllegalArgumentException("unsupported FS"));
            assertThrows(IllegalArgumentException.class,
                    () -> renameUtil.areOnDifferentVolumes(src, target));
        }
    }
}