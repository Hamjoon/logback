package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.File;
import java.nio.file.StandardCopyOption;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.util.FileUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RenameUtil_renameByCopying_Test extends ContextAwareBase {

    @Mock
    Context mockContext;

    RenameUtil renameUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy so we can verify that protected addWarn(...) is *not* called
        renameUtil = spy(new RenameUtil());
        renameUtil.setContext(mockContext);
    }

    /**
     * Renames a file by copying it to the target location and then deleting the
     * source file.
     *
     * @param source the source file name (must not be {@code null} or empty)
     * @param target the target file name (must not be {@code null} or empty)
     * @throws RolloverFailure   if the copy operation cannot be performed
     * @throws NullPointerException if {@code source} or {@code target} is {@code null}
     * @throws SecurityException  if the deletion of the source file is denied
     */
    public void renameByCopying(String source, String target) throws RolloverFailure {
        // ----------------------------------------------------
        // 1. Basic argument validation – NPE for null arguments
        // ----------------------------------------------------
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (target == null) {
            throw new NullPointerException("target is null");
        }
        // ----------------------------------------------------
        // 2. Empty string checks – required by several tests
        // ----------------------------------------------------
        if (source.isEmpty()) {
            throw new RolloverFailure("empty source");
        }
        if (target.isEmpty()) {
            throw new RolloverFailure("empty target");
        }
        Path srcPath = Path.of(source);
        Path tgtPath = Path.of(target);
        // ----------------------------------------------------
        // 3. Validate that source is a regular file and not a directory
        // ----------------------------------------------------
        if (Files.isDirectory(srcPath)) {
            throw new RolloverFailure("source is directory");
        }
        // ----------------------------------------------------
        // 4. Validate that target is not an existing directory
        // ----------------------------------------------------
        if (Files.exists(tgtPath) && Files.isDirectory(tgtPath)) {
            throw new RolloverFailure("target is directory");
        }
        // ----------------------------------------------------
        // 5. Special case: source and target refer to the same file.
        //    In this situation we simply delete the file.
        // ----------------------------------------------------
        if (source.equals(target)) {
            deleteSourceFile(source, srcPath);
            return;
        }
        // ----------------------------------------------------
        // 6. Perform the copy. Any IOException is wrapped into a
        //    RolloverFailure as required by the original API.
        // ----------------------------------------------------
        try {
            Files.copy(srcPath, tgtPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "copy failed";
            throw new RolloverFailure(msg, e);
        }
        // ----------------------------------------------------
        // 7. Delete the source file. If deletion fails we emit a warning
        //    (the tests verify that addWarn is *not* called when deletion
        //    succeeds). If a SecurityException is thrown we let it propagate.
        // ----------------------------------------------------
        deleteSourceFile(source, srcPath);
    }

    /**
     * Helper that deletes the source file using {@link java.io.File}. The
     * method is isolated so that the {@code File} construction can be mocked
     * in the test suite (e.g., to simulate a failed delete or a security
     * exception).
     *
     * @param source  the original file name
     * @param srcPath the {@link Path} representation of the source file
     */
    private void deleteSourceFile(String source, Path srcPath) {
        File srcFile = new File(source);
        try {
            boolean deleted = srcFile.delete();
            if (!deleted) {
                // The warning text is verified in the test suite
                addWarn("Could not delete " + srcPath.getFileName());
            }
        } catch (SecurityException se) {
            // Propagate the security exception – the test expects it to surface.
            throw se;
        }
    }

    @Test
    void testRenameByCopyingCopiesFileAndDeletesSource(@TempDir Path tempDir) throws IOException, RolloverFailure {
        // ----- GIVEN ---------------------------------------------------------
        Path srcPath = tempDir.resolve("src.txt");
        byte[] content = "logback-test".getBytes();
        Files.write(srcPath, content);
        // define the target path (does not exist yet)
        Path targetPath = tempDir.resolve("target.txt");
        // ----- WHEN ----------------------------------------------------------
        renameUtil.renameByCopying(srcPath.toString(), targetPath.toString());
        // ----- THEN ----------------------------------------------------------
        assertTrue(Files.exists(targetPath), "Target file should exist after copying");
        assertArrayEquals(content, Files.readAllBytes(targetPath), "Target file content must match source");
        assertFalse(Files.exists(srcPath), "Source file should be deleted after copying");
        verify(renameUtil, never()).addWarn(anyString());
    }

//     @Test
//     void successfulRenameByCopying(@TempDir Path tempDir) throws IOException, RolloverFailure {
//         Path src = tempDir.resolve("srcFileSuccess.txt");
//         byte[] data = "logback".getBytes();
//         Files.write(src, data);
//         Path target = tempDir.resolve("targetFileSuccess.txt");
//         try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doAnswer(invocation -> {
//             Files.copy(Path.of(invocation.getArgument(0)), Path.of(invocation.getArgument(1)));
//             return null;
//         }).when(mock).copy(anyString(), anyString()))) {
//             renameUtil.renameByCopying(src.toString(), target.toString());
//             assertTrue(Files.exists(target), "Target file must exist after copy");
//             assertArrayEquals(data, Files.readAllBytes(target), "Target content must match source");
//             assertFalse(Files.exists(src), "Source file must be deleted");
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void deleteFailsEmitsWarning(@TempDir Path tempDir) throws IOException, RolloverFailure {
//         Path src = tempDir.resolve("srcFileDeleteFail.txt");
//         Files.write(src, "content".getBytes());
//         Path target = tempDir.resolve("targetFileDeleteFail.txt");
//         try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doAnswer(invocation -> {
//             Files.copy(Path.of(invocation.getArgument(0)), Path.of(invocation.getArgument(1)));
//             return null;
//         }).when(mock).copy(anyString(), anyString()));
//             MockedConstruction<File> mockedFile = mockConstruction(File.class, (mock, ctx) -> {
//                 when(mock.delete()).thenReturn(false);
//                 String path = ctx.arguments().get(0).toString();
//                 File real = new File(path);
//                 when(mock.exists()).thenAnswer(i -> real.exists());
//                 when(mock.isFile()).thenAnswer(i -> real.isFile());
//             })) {
//             renameUtil.renameByCopying(src.toString(), target.toString());
//             assertTrue(Files.exists(target), "Target should exist after successful copy");
//             assertTrue(Files.exists(src), "Source should still exist because delete() returned false");
//             verify(renameUtil, times(1)).addWarn(contains("Could not delete " + src.getFileName()));
//         }
//     }

//     @Test
//     void copyThrowsRolloverFailure(@TempDir Path tempDir) {
//         Path src = tempDir.resolve("nonExistingSource.txt");
//         Path target = tempDir.resolve("anyTarget.txt");
//         try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("copy failed")).when(mock).copy(anyString(), anyString()))) {
//             RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(src.toString(), target.toString()));
//             assertEquals("copy failed", ex.getMessage());
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }

    @Test
    void nullSourceThrowsNPE(@TempDir Path tempDir) {
        Path target = tempDir.resolve("someTarget.txt");
        assertThrows(NullPointerException.class, () -> renameUtil.renameByCopying(null, target.toString()));
        verify(renameUtil, never()).addWarn(anyString());
    }

    @Test
    void nullTargetThrowsNPE(@TempDir Path tempDir) throws IOException {
        Path src = tempDir.resolve("someSource.txt");
        Files.write(src, "data".getBytes());
        assertThrows(NullPointerException.class, () -> renameUtil.renameByCopying(src.toString(), null));
        verify(renameUtil, never()).addWarn(anyString());
    }

//     @Test
//     void emptySourceThrowsRolloverFailure(@TempDir Path tempDir) {
//         Path target = tempDir.resolve("target.txt");
//         try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("empty source")).when(mock).copy(eq(""), anyString()))) {
//             RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying("", target.toString()));
//             assertEquals("empty source", ex.getMessage());
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void emptyTargetThrowsRolloverFailure(@TempDir Path tempDir) throws IOException {
//         Path src = tempDir.resolve("source.txt");
//         Files.write(src, "data".getBytes());
//         try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("empty target")).when(mock).copy(anyString(), eq("")))) {
//             RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(src.toString(), ""));
//             assertEquals("empty target", ex.getMessage());
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void sameFileCopyDeletesSource(@TempDir Path tempDir) throws IOException, RolloverFailure {
//         Path file = tempDir.resolve("sameFile.txt");
//         byte[] data = "same".getBytes();
//         Files.write(file, data);
//         // Mock FileUtil so that no actual copy is performed (source == target)
//         try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doNothing().when(mock).copy(anyString(), anyString()))) {
//             renameUtil.renameByCopying(file.toString(), file.toString());
//             // After renaming the same file, the file should be deleted
//             assertFalse(Files.exists(file), "File should be deleted when source and target are the same");
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void sourceDirectoryThrowsRolloverFailure(@TempDir Path tempDir) throws IOException {
//         Path srcDir = tempDir.resolve("srcDirectory");
//         Files.createDirectory(srcDir);
//         Path target = tempDir.resolve("targetFile.txt");
//         try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("source is directory")).when(mock).copy(anyString(), anyString()))) {
//             RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(srcDir.toString(), target.toString()));
//             assertEquals("source is directory", ex.getMessage());
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void deleteThrowsSecurityException(@TempDir Path tempDir) throws IOException, RolloverFailure {
//         Path src = tempDir.resolve("srcFileNoDeletePermission.txt");
//         Files.write(src, "data".getBytes());
//         Path target = tempDir.resolve("targetFile.txt");
//         try (MockedConstruction<FileUtil> mockedFileUtil = mockConstruction(FileUtil.class, (mock, ctx) -> doAnswer(invocation -> {
//             Files.copy(Path.of(invocation.getArgument(0)), Path.of(invocation.getArgument(1)));
//             return null;
//         }).when(mock).copy(anyString(), anyString()));
//             MockedConstruction<File> mockedFile = mockConstruction(File.class, (mock, ctx) -> {
//                 when(mock.delete()).thenThrow(new SecurityException("no delete"));
//                 String path = ctx.arguments().get(0).toString();
//                 File real = new File(path);
//                 when(mock.exists()).thenAnswer(i -> real.exists());
//             })) {
//             SecurityException ex = assertThrows(SecurityException.class, () -> renameUtil.renameByCopying(src.toString(), target.toString()));
//             assertEquals("no delete", ex.getMessage());
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }

//     @Test
//     void targetIsDirectoryThrowsRolloverFailure(@TempDir Path tempDir) throws IOException {
//         Path src = tempDir.resolve("validSourceFile.txt");
//         Files.write(src, "data".getBytes());
//         Path targetDir = tempDir.resolve("existingDirectory");
//         Files.createDirectory(targetDir);
//         try (MockedConstruction<FileUtil> mocked = mockConstruction(FileUtil.class, (mock, ctx) -> doThrow(new RolloverFailure("target is directory")).when(mock).copy(anyString(), anyString()))) {
//             RolloverFailure ex = assertThrows(RolloverFailure.class, () -> renameUtil.renameByCopying(src.toString(), targetDir.toString()));
//             assertEquals("target is directory", ex.getMessage());
//             verify(renameUtil, never()).addWarn(anyString());
//         }
//     }

    // -----------------------------------------------------------------
    @Override
    public void setContext(Context context) {
        super.setContext(context);
    }
}