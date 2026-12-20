package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.File;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenameUtil_areOnDifferentVolumes_Test extends ContextAwareBase {

    private RenameUtil renameUtil;

    // used only for verifying warnings
    private ContextAwareBase contextAwareSpy;

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a real RenameUtil and spy on it so we can verify calls to addWarn / addInfo
        renameUtil = spy(new RenameUtil());
        // ContextAwareBase requires a Context; we can provide a simple mock.
        renameUtil.setContext(mock(Context.class));
    }

    /**
     * Attempts to determine whether both files are on different volumes. Returns
     * {@code true} if we could determine that the files are on different volumes.
     * Returns {@code false} otherwise or if an error occurred while doing the check.
     *
     * @param srcFile    the source file
     * @param targetFile the target file
     * @return {@code Boolean.TRUE} if the files are on different volumes,
     * {@code Boolean.FALSE} if they are on the same volume,
     * {@code null} if the check could not be performed.
     */
    public Boolean areOnDifferentVolumes(File srcFile, File targetFile) {
        // 1. JDK version check – the API we need is only available on JDK7+
        if (!EnvUtil.isJDK7OrHigher()) {
            // pre‑JDK7 we cannot reliably determine the volume, so we fall back
            // to the safest answer: “not on different volumes”.
            return Boolean.FALSE;
        }
        // 2. The target must have a parent directory – otherwise we cannot
        //    compare file stores.
        File targetParent = targetFile.getParentFile();
        if (targetParent == null) {
            addWarn("Parent of target file [" + targetFile + "] is null.");
            return null;
        }
        // 3. The parent directory must exist.  If it does not, we cannot perform
        //    the check.
        if (!targetParent.exists()) {
            addWarn("Parent directory [" + targetParent + "] does not exist.");
            return null;
        }
        // 4. Create any missing directories for the source file (mirrors the
        //    behaviour of the original Logback implementation).
        //    The method returns false if the creation fails – in that case we
        //    treat it as “cannot determine”.
        if (!FileUtil.createMissingParentDirectories(srcFile)) {
            addWarn("Failed to create missing parent directories for source file [" + srcFile + "].");
            return null;
        }
        // 5. Ask the static helper whether the two files reside on the same
        //    file store.
        try {
            boolean sameStore = FileStoreUtil.areOnSameFileStore(srcFile, targetParent);
            // Normal case – invert the result because the method asks
            // “are they on different volumes?”
            return Boolean.valueOf(!sameStore);
        } catch (RolloverFailure rf) {
            addWarn("Error while checking file store equality", rf);
            return null;
        }
    }

    private static Stream<Arguments> provideSameStoreScenarios() {
        // sameStore = true  → not on different volumes → false
        // sameStore = false → on different volumes     → true
        return Stream.of(arguments(true, Boolean.FALSE), arguments(false, Boolean.TRUE));
    }

    /**
     * When the JVM version is lower than JDK7 the method must return {@code false}
     * without performing any further checks.
     */
    @Test
    void returnsFalseWhenJdkIsTooOld() {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(false);
            File src = new File("src.txt");
            File target = new File("target.txt");
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertFalse(result);
            // No further interactions should happen
            verify(renameUtil, never()).addWarn(anyString());
        }
    }

    /**
     * If the target file's parent is {@code null} (e.g. root directory) the method
     * must return {@code null} and log a warning.
     */
    @Test
    void returnsNullWhenParentOfTargetIsNull() {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            File src = new File("src.txt");
            // On Unix "/" has no parent; on Windows we use a drive root like "C:\\"
            File target = new File(File.listRoots()[0].getAbsolutePath());
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertNull(result);
            verify(renameUtil).addWarn(contains("Parent of target file"));
        }
    }

    /**
     * When the parent directory of the target file does not exist the method must
     * return {@code null} and log a warning.
     */
    @Test
    void returnsNullWhenParentDoesNotExist() {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            // Create a temporary directory and delete it so it does not exist.
            File nonExistingParent = new File(System.getProperty("java.io.tmpdir"), "nonExistingParent");
            // Ensure the directory really does not exist.
            assertFalse(nonExistingParent.exists());
            File target = new File(nonExistingParent, "someFile.txt");
            File src = new File("src.txt");
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertNull(result);
            verify(renameUtil).addWarn(contains("does not exist"));
        }
    }

    /**
     * When the source file and the target's parent are on the same file store the
     * method must return {@code false}.
     */
    @Test
    void returnsFalseWhenOnSameFileStore() {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            // Simulate that both files are on the same file store.
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(any(File.class), any(File.class))).thenReturn(true);
            File src = new File("src.txt");
            File target = new File("subdir/target.txt");
            // Ensure parent exists for the happy‑path branch.
            assertTrue(target.getAbsoluteFile().getParentFile().mkdirs());
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertFalse(result);
            // No warning should be emitted.
            verify(renameUtil, never()).addWarn(anyString());
        }
    }

    /**
     * When the source file and the target's parent are on different file stores the
     * method must return {@code true}.
     */
    @Test
    void returnsTrueWhenOnDifferentVolumes() {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            // Simulate that the files are on different file stores.
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(any(File.class), any(File.class))).thenReturn(false);
            File src = new File("src.txt");
            File target = new File("subdir/target.txt");
            assertTrue(target.getAbsoluteFile().getParentFile().mkdirs());
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertTrue(result);
            verify(renameUtil, never()).addWarn(anyString());
        }
    }

    /**
     * If {@link FileStoreUtil#areOnSameFileStore(File, File)} throws a
     * {@link RolloverFailure}, the method must return {@code null} and log a warning.
     */
//     @Test
//     void returnsNullWhenFileStoreUtilThrows() {
//         try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
//             MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
//             envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
//             fsMock.when(() -> FileStoreUtil.areOnSameFileStore(any(File.class), any(File.class))).thenThrow(new RolloverFailure("boom"));
//             // Ensure the parent directory exists so we reach the FileStoreUtil call
//             Path parentDir = Files.createTempDirectory("parentDir");
//             File target = new File(parentDir.toFile(), "target.txt");
//             File src = new File("/tmp/src.txt");
//             Boolean result = renameUtil.areOnDifferentVolumes(src, target);
//             assertNull(result);
//             verify(renameUtil).addWarn(eq("Error while checking file store equality"), any(RolloverFailure.class));
//         }
//     }

    /* -------------------------------------------------------------
     *  Parameterised happy‑path tests (parent exists, JDK7+, no errors)
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] sameStore={0} ⇒ expected={1}")
//     @MethodSource("provideSameStoreScenarios")
//     void testAreOnDifferentVolumes_happyPath(boolean sameStore, Boolean expected) {
//         try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
//             MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
//             // JDK7+ → the method proceeds with the remaining checks
//             envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
//             // Mock the static utility that checks the underlying file store
//             fsMock.when(() -> FileStoreUtil.areOnSameFileStore(any(File.class), any(File.class))).thenReturn(sameStore);
//             // Create a temporary directory that will act as the parent of the target file
//             Path parentDir = Files.createTempDirectory("parentDir");
//             File target = new File(parentDir.toFile(), "target.txt");
//             // location does not matter for the mock
//             File src = new File(parentDir.toFile(), "src.txt");
//             // Call the method under test
//             Boolean result = renameUtil.areOnDifferentVolumes(src, target);
//             assertEquals(expected, result, "When sameStore=" + sameStore + " the method should return " + expected);
//             // No warning should be emitted in the happy‑path
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }
}