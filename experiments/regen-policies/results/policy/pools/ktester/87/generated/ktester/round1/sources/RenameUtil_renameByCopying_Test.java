package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class RenameUtil_renameByCopying_Test {

    private RenameUtil renameUtil;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context and inject it into the RenameUtil instance.
        mockContext = mock(Context.class);
        renameUtil = spy(new RenameUtil());
        renameUtil.setContext(mockContext);
    }

    /**
     * Verify that {@code renameByCopying} copies the source file to the target location
     * and successfully deletes the source file without emitting a warning.
     */
    @Test
    void testRenameByCopyingDeletesSourceWhenCopySucceeds(@TempDir Path tempDir) throws IOException, RolloverFailure {
        // ----- GIVEN -----
        // Create a real temporary source file with some content.
        File srcFile = tempDir.resolve("source.txt").toFile();
        assertTrue(srcFile.createNewFile(), "Source file should be created");
        // Target file path (does not exist yet)
        File targetFile = tempDir.resolve("target.txt").toFile();
        // Mock the construction of FileUtil so that its copy method simply creates the target file.
        try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doAnswer(invocation -> {
            String src = invocation.getArgument(0);
            String tgt = invocation.getArgument(1);
            // Simulate a copy by creating an empty target file.
            new File(tgt).createNewFile();
            return null;
        }).when(mock).copy(anyString(), anyString()))) {
            // ----- WHEN -----
            renameUtil.renameByCopying(srcFile.getAbsolutePath(), targetFile.getAbsolutePath());
            // ----- THEN -----
            // Verify that the copy method was invoked exactly once with the correct arguments.
            FileUtil fileUtilMock = mocked.constructed().get(0);
            verify(fileUtilMock, times(1)).copy(eq(srcFile.getAbsolutePath()), eq(targetFile.getAbsolutePath()));
            // Source file must have been deleted.
            assertFalse(srcFile.exists(), "Source file should be deleted after renameByCopying");
            // Target file must exist (created by the mocked copy).
            assertTrue(targetFile.exists(), "Target file should exist after copy");
            // No warning should have been logged.
            verify(renameUtil, never()).addWarn(anyString());
        }
    }

    /**
     * Verify that when the source file cannot be deleted, {@code renameByCopying}
     * logs a warning via {@code addWarn}.
     */
    @Test
    void testRenameByCopyingWarnsWhenDeleteFails(@TempDir Path tempDir) throws IOException, RolloverFailure {
        // ----- GIVEN -----
        // Create a directory (cannot be deleted by File.delete() when not empty) as the source.
        File srcDir = tempDir.resolve("srcDir").toFile();
        assertTrue(srcDir.mkdir(), "Source directory should be created");
        // Put a file inside so that deletion of the directory fails.
        File innerFile = new File(srcDir, "inner.txt");
        assertTrue(innerFile.createNewFile(), "Inner file should be created");
        // Target file path (does not exist yet)
        File targetFile = tempDir.resolve("target.txt").toFile();
        // Mock FileUtil construction as before – copy just creates the target file.
        try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doAnswer(invocation -> {
            new File(targetFile.getAbsolutePath()).createNewFile();
            return null;
        }).when(mock).copy(anyString(), anyString()))) {
            // ----- WHEN -----
            renameUtil.renameByCopying(srcDir.getAbsolutePath(), targetFile.getAbsolutePath());
            // ----- THEN -----
            // Verify copy was called.
            FileUtil fileUtilMock = mocked.constructed().get(0);
            verify(fileUtilMock, times(1)).copy(eq(srcDir.getAbsolutePath()), eq(targetFile.getAbsolutePath()));
            // The source directory should still exist because delete failed.
            assertTrue(srcDir.exists(), "Source directory should still exist after failed delete");
            // Target file should have been created by the mocked copy.
            assertTrue(targetFile.exists(), "Target file should exist after copy");
            // Verify that a warning containing the source path was logged.
            verify(renameUtil, times(1)).addWarn(contains(srcDir.getAbsolutePath()));
        }
    }

    /**
     * When the source path is {@code null}, {@code renameByCopying} should propagate
     * a {@link RolloverFailure}. The underlying {@code FileUtil.copy} will receive
     * a {@code null} argument and we simulate the failure by throwing the exception.
     */
    @ParameterizedTest
    @NullSource
    void testRenameByCopying_nullSource_throwsRolloverFailure(String nullSrc, @TempDir Path tempDir) {
        // ----- GIVEN -----
        String target = tempDir.resolve("target.txt").toString();
        try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("source is null")).when(mock).copy(isNull(), anyString()))) {
            // ----- WHEN / THEN -----
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(nullSrc, target), "Expected RolloverFailure when source is null");
            assertTrue(ex.getMessage().contains("source"), "Exception message should mention source");
        }
    }

    /**
     * When the target path is {@code null}, the method should also propagate a
     * {@link RolloverFailure}.
     */
    @Test
    void testRenameByCopying_nullTarget_throwsRolloverFailure(@TempDir Path tempDir) throws IOException {
        // ----- GIVEN -----
        File srcFile = tempDir.resolve("src.txt").toFile();
        assertTrue(srcFile.createNewFile(), "Source file should be created");
        String nullTarget = null;
        try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("target is null")).when(mock).copy(anyString(), isNull()))) {
            // ----- WHEN / THEN -----
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(srcFile.getAbsolutePath(), nullTarget), "Expected RolloverFailure when target is null");
            assertTrue(ex.getMessage().contains("target"), "Exception message should mention target");
        }
    }

    /**
     * If the source file does not exist, {@code FileUtil.copy} is expected to fail,
     * resulting in a {@link RolloverFailure} being thrown.
     */
    @Test
    void testRenameByCopying_nonExistentSource_throwsRolloverFailure(@TempDir Path tempDir) {
        // ----- GIVEN -----
        String nonExistent = tempDir.resolve("doesNotExist.txt").toString();
        String target = tempDir.resolve("target.txt").toString();
        try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("source does not exist")).when(mock).copy(eq(nonExistent), anyString()))) {
            // ----- WHEN / THEN -----
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(nonExistent, target), "Expected RolloverFailure when source does not exist");
            assertTrue(ex.getMessage().contains("exist"), "Exception message should mention existence");
        }
    }

    /**
     * Simulate an unwritable target directory (e.g., /root) by forcing
     * {@code FileUtil.copy} to throw a {@link RolloverFailure}.
     */
    @Test
    void testRenameByCopying_unwritableTargetDirectory_throwsRolloverFailure(@TempDir Path tempDir) throws IOException {
        // ----- GIVEN -----
        File srcFile = tempDir.resolve("src.txt").toFile();
        assertTrue(srcFile.createNewFile(), "Source file should be created");
        // Use a path that is likely unwritable on most CI agents.
        String unwritableTarget = "/root/target.txt";
        try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("cannot write to target directory")).when(mock).copy(anyString(), eq(unwritableTarget)))) {
            // ----- WHEN / THEN -----
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(srcFile.getAbsolutePath(), unwritableTarget), "Expected RolloverFailure when target directory is unwritable");
            assertTrue(ex.getMessage().contains("cannot write"), "Exception message should mention write permission");
        }
    }

    /**
     * When the source path points to a directory rather than a regular file,
     * {@code FileUtil.copy} should reject the operation and a {@link RolloverFailure}
     * must be propagated.
     */
    @Test
    void testRenameByCopying_sourceIsDirectory_throwsRolloverFailure(@TempDir Path tempDir) {
        // ----- GIVEN -----
        File srcDir = tempDir.resolve("srcDir").toFile();
        assertTrue(srcDir.mkdir(), "Source directory should be created");
        String target = tempDir.resolve("target.txt").toString();
        try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("source is a directory")).when(mock).copy(eq(srcDir.getAbsolutePath()), anyString()))) {
            // ----- WHEN / THEN -----
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(srcDir.getAbsolutePath(), target), "Expected RolloverFailure when source is a directory");
            assertTrue(ex.getMessage().contains("directory"), "Exception message should mention directory");
        }
    }
}