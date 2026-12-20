package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RenameUtil_createMissingTargetDirsIfNecessary_Test {

    private RenameUtil renameUtil;

    @BeforeEach
    void setupBeforeEach() {
        // class under test
        renameUtil = new RenameUtil();
    }

    private static Stream<Arguments> successfulScenariosProvider() {
        File existing = mock(File.class);
        when(existing.getAbsolutePath()).thenReturn("/tmp/existing/target.log");
        File root = mock(File.class);
        when(root.getAbsolutePath()).thenReturn("/target.log");
        File relative = mock(File.class);
        when(relative.getAbsolutePath()).thenReturn("target.log");
        File symlink = mock(File.class);
        when(symlink.getAbsolutePath()).thenReturn("/tmp/symlinkDir/target.log");
        return Stream.of(Arguments.of("Existing directory hierarchy", existing, true), Arguments.of("Root directory parent", root, true), Arguments.of("Relative path without parent", relative, true), Arguments.of("Symbolic‑link path", symlink, true));
    }

    @Test
    void createMissingTargetDirsIfNecessary_successful() throws Exception {
        // given
        File targetFile = mock(File.class);
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
            // when / then
            assertDoesNotThrow(() -> renameUtil.createMissingTargetDirsIfNecessary(targetFile));
            // verify that the static helper was called exactly once
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(targetFile), times(1));
        }
    }

    @Test
    void createMissingTargetDirsIfNecessary_failureThrowsRolloverFailure() throws Exception {
        // given
        File targetFile = mock(File.class);
        when(targetFile.getAbsolutePath()).thenReturn("/tmp/does/not/exist/target.log");
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(false);
            // when / then
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.createMissingTargetDirsIfNecessary(targetFile));
            assertTrue(ex.getMessage().contains("/tmp/does/not/exist/target.log"), "Exception message should contain the target file absolute path");
            // verify static call
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(targetFile), times(1));
        }
    }

    @Test
    void createMissingTargetDirsIfNecessary_nullFile_throwsNullPointerException() {
        // The method dereferences the argument (toFile) inside the failure message,
        // therefore a null argument must cause a NPE before any static call.
        assertThrows(NullPointerException.class, () -> renameUtil.createMissingTargetDirsIfNecessary(null));
    }

    @Test
    void createMissingTargetDirsIfNecessary_rootDirectory_success() throws Exception {
        // File whose parent is the filesystem root (e.g. "/target.log").
        File rootFile = mock(File.class);
        // No need to stub getAbsolutePath() – it is not used by the method under test.
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(rootFile)).thenReturn(true);
            assertDoesNotThrow(() -> renameUtil.createMissingTargetDirsIfNecessary(rootFile));
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(rootFile), times(1));
        }
    }

    @Test
    void createMissingTargetDirsIfNecessary_relativePathWithoutParent_success() throws Exception {
        // Relative file with no directory component (e.g. "target.log").
        File relativeFile = mock(File.class);
        // No need to stub getAbsolutePath().
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(relativeFile)).thenReturn(true);
            assertDoesNotThrow(() -> renameUtil.createMissingTargetDirsIfNecessary(relativeFile));
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(relativeFile), times(1));
        }
    }

    @Test
    void createMissingTargetDirsIfNecessary_FileUtilThrowsUncheckedException_propagates() {
        // Simulate a SecurityException (or any RuntimeException) coming from the helper.
        File problematicFile = mock(File.class);
        // No need to stub getAbsolutePath().
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(problematicFile)).thenThrow(new SecurityException("Access denied"));
            SecurityException ex = assertThrows(SecurityException.class, () -> renameUtil.createMissingTargetDirsIfNecessary(problematicFile));
            assertEquals("Access denied", ex.getMessage());
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(problematicFile), times(1));
        }
    }

    @Test
    void createMissingTargetDirsIfNecessary_parentIsExistingFile_failure() throws Exception {
        // The parent component exists but is a regular file, causing the helper to return false.
        File fileWithFileParent = mock(File.class);
        when(fileWithFileParent.getAbsolutePath()).thenReturn("/tmp/existingFileAsParent/target.log");
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(fileWithFileParent)).thenReturn(false);
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.createMissingTargetDirsIfNecessary(fileWithFileParent));
            assertTrue(ex.getMessage().contains("/tmp/existingFileAsParent/target.log"));
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(fileWithFileParent), times(1));
        }
    }

    @Test
    void createMissingTargetDirsIfNecessary_symbolicLinkPath_success() throws Exception {
        // Symbolic link that ultimately resolves to an existing directory – helper returns true.
        File symlinkFile = mock(File.class);
        // No need to stub getAbsolutePath().
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(symlinkFile)).thenReturn(true);
            assertDoesNotThrow(() -> renameUtil.createMissingTargetDirsIfNecessary(symlinkFile));
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(symlinkFile), times(1));
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulScenariosProvider")
    void createMissingTargetDirsIfNecessary_successfulScenarios(String description, File file, boolean utilResult) throws Exception {
        // All successful scenarios should complete without throwing.
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(file)).thenReturn(utilResult);
            assertDoesNotThrow(() -> renameUtil.createMissingTargetDirsIfNecessary(file));
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(file), times(1));
        }
    }
}
