package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenameUtil_createMissingTargetDirsIfNecessary_Test {

    private RenameUtil renameUtil;

    @BeforeEach
    void setupBeforeEach() {
        renameUtil = new RenameUtil();
    }

    /**
     * When {@link FileUtil#createMissingParentDirectories(File)} returns {@code true},
     * {@code createMissingTargetDirsIfNecessary} should complete without throwing.
     */
    @Test
    void createsParentDirectoriesWhenNeeded(@TempDir Path tempDir) {
        // given
        File targetFile = tempDir.resolve("nonexistent/subdir/file.log").toFile();
        // mock the static FileUtil method to return true
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(true);
            // when / then
            assertDoesNotThrow(() -> renameUtil.createMissingTargetDirsIfNecessary(targetFile));
            // verify that the static method was indeed called
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(targetFile), times(1));
        }
    }

    /**
     * When {@link FileUtil#createMissingParentDirectories(File)} returns {@code false},
     * {@code createMissingTargetDirsIfNecessary} must throw a {@link RolloverFailure}
     * containing the absolute path of the target file.
     */
    @Test
    void throwsRolloverFailureIfParentCreationFails(@TempDir Path tempDir) {
        // given
        File targetFile = tempDir.resolve("cannot/create/dir/file.log").toFile();
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenReturn(false);
            // when
            RolloverFailure thrown = assertThrows(RolloverFailure.class, () -> renameUtil.createMissingTargetDirsIfNecessary(targetFile));
            // then
            String expectedMessagePart = "Failed to create parent directories for [" + targetFile.getAbsolutePath() + "]";
            assertTrue(thrown.getMessage().contains(expectedMessagePart), "Exception message should contain the target file absolute path");
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(targetFile), times(1));
        }
    }

    /**
     * If {@code FileUtil.createMissingParentDirectories} throws an unexpected
     * {@link RuntimeException} (e.g., a {@code SecurityException}), the method
     * must not catch it – the exception should propagate unchanged.
     */
    @Test
    void propagatesUnexpectedRuntimeExceptionFromFileUtil(@TempDir Path tempDir) {
        // given
        File targetFile = tempDir.resolve("any/path/file.log").toFile();
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            RuntimeException unexpected = new RuntimeException("unexpected failure");
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(targetFile)).thenThrow(unexpected);
            // when / then
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> renameUtil.createMissingTargetDirsIfNecessary(targetFile));
            assertSame(unexpected, thrown, "The original RuntimeException should be propagated");
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(targetFile), times(1));
        }
    }

    /**
     * Passing {@code null} as the {@code toFile} argument should result in a
     * {@link NullPointerException}. The method does not perform a null‑check
     * before delegating to {@code FileUtil}, so the NPE originates from the
     * static helper.
     */
    @Test
    void nullArgumentLeadsToNullPointerException() {
        // given
        File nullFile = null;
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            // The mock will throw NPE when called with null (real implementation would do the same)
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(nullFile)).thenThrow(new NullPointerException("toFile is null"));
            // when / then
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> renameUtil.createMissingTargetDirsIfNecessary(nullFile));
            assertEquals("toFile is null", thrown.getMessage());
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(nullFile), times(1));
        }
    }

    /**
     * When {@code FileUtil.createMissingParentDirectories} returns {@code false}
     * and {@code File#getAbsolutePath()} throws a {@link SecurityException},
     * the {@code SecurityException} must propagate (the method should not
     * wrap it in a {@link RolloverFailure}).
     */
    @Test
    void securityExceptionFromGetAbsolutePathPropagates() {
        // given: a mocked File whose getAbsolutePath throws SecurityException
        File mockedFile = mock(File.class);
        SecurityException securityExc = new SecurityException("no access to path");
        when(mockedFile.getAbsolutePath()).thenThrow(securityExc);
        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            // Simulate that parent directories could not be created
            fileUtilMock.when(() -> FileUtil.createMissingParentDirectories(mockedFile)).thenReturn(false);
            // when / then
            SecurityException thrown = assertThrows(SecurityException.class, () -> renameUtil.createMissingTargetDirsIfNecessary(mockedFile));
            assertSame(securityExc, thrown, "SecurityException from getAbsolutePath should propagate");
            fileUtilMock.verify(() -> FileUtil.createMissingParentDirectories(mockedFile), times(1));
        }
    }
}
