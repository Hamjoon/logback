package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class RenameUtil_areOnDifferentVolumes_Test {

    private RenameUtil renameUtil;

    // used only for verifying warnings
    private ContextAwareBase contextAwareSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real RenameUtil and spy on it so we can verify calls to addWarn / addInfo
        renameUtil = spy(new RenameUtil());
        // ContextAwareBase requires a Context; we can provide a simple mock.
        renameUtil.setContext(mock(Context.class));
    }

    private static Stream<Arguments> provideSameStoreScenarios() {
        // sameStore = true  → not on different volumes → false
        // sameStore = false → on different volumes     → true
        return Stream.of(Arguments.of(true, Boolean.FALSE), Arguments.of(false, Boolean.TRUE));
    }

    /**
     * When the JVM version is lower than JDK7 the method must return {@code false}
     * without performing any further checks.
     */
    @Test
    void returnsFalseWhenJdkIsTooOld() throws Exception {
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
    void returnsNullWhenParentOfTargetIsNull() throws Exception {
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
    void returnsNullWhenParentDoesNotExist() throws Exception {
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
    void returnsFalseWhenOnSameFileStore() throws Exception {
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
    void returnsTrueWhenOnDifferentVolumes() throws Exception {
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
    @Test
    void returnsNullWhenFileStoreUtilThrows() throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(any(File.class), any(File.class))).thenThrow(new RolloverFailure("boom"));
            // Ensure the parent directory exists so we reach the FileStoreUtil call
            Path parentDir = Files.createTempDirectory("parentDir");
            File target = new File(parentDir.toFile(), "target.txt");
            File src = new File("/tmp/src.txt");
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertNull(result);
            verify(renameUtil).addWarn(eq("Error while checking file store equality"), any(RolloverFailure.class));
        }
    }

    /* -------------------------------------------------------------
     *  Parameterised happy‑path tests (parent exists, JDK7+, no errors)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] sameStore={0} ⇒ expected={1}")
    @MethodSource("provideSameStoreScenarios")
    void testAreOnDifferentVolumes_happyPath(boolean sameStore, Boolean expected) throws Exception {
        try (MockedStatic<EnvUtil> envMock = mockStatic(EnvUtil.class);
            MockedStatic<FileStoreUtil> fsMock = mockStatic(FileStoreUtil.class)) {
            // JDK7+ → the method proceeds with the remaining checks
            envMock.when(EnvUtil::isJDK7OrHigher).thenReturn(true);
            // Mock the static utility that checks the underlying file store
            fsMock.when(() -> FileStoreUtil.areOnSameFileStore(any(File.class), any(File.class))).thenReturn(sameStore);
            // Create a temporary directory that will act as the parent of the target file
            Path parentDir = Files.createTempDirectory("parentDir");
            File target = new File(parentDir.toFile(), "target.txt");
            // location does not matter for the mock
            File src = new File(parentDir.toFile(), "src.txt");
            // Call the method under test
            Boolean result = renameUtil.areOnDifferentVolumes(src, target);
            assertEquals(expected, result, "When sameStore=" + sameStore + " the method should return " + expected);
            // No warning should be emitted in the happy‑path
            verify(renameUtil, never()).addWarn(anyString());
        }
    }
}
