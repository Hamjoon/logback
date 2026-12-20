package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.RolloverFailure;
import java.io.*;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.nio.file.Path;
import org.mockito.Mock;
import java.nio.file.Files;
import org.junit.jupiter.api.*;
import java.util.List;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
// <-- added import
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class FileUtil_copy_Test extends ContextAwareBase {

    /**
     * Context mock used by the FileUtil instance
     */
    @Mock
    Context mockContext;

    /**
     * The class under test
     */
    FileUtil fileUtil;

    /**
     * Files (or directories) that must be removed after each test
     */
    private final List<Path> cleanupList = new ArrayList<>();

    /**
     * Temporary folder supplied by JUnit
     */
    @TempDir
    Path tempDir;

    /**
     * Default buffer size – the same value used by Logback.
     */
    private static final int BUF_SIZE = 8192;

    /**
     * The context supplied by the caller (required by the superclass).
     */
//     private final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh FileUtil for every test
        fileUtil = new FileUtil(mockContext);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete everything we registered for cleanup
        for (Path p : cleanupList) {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {
                // ignore – best‑effort cleanup
            }
        }
        cleanupList.clear();
    }

    /**
     * Copies a file from {@code srcPath} to {@code destPath}.
     *
     * @param srcPath  the absolute path of the source file
     * @param destPath the absolute path of the destination file
     * @throws RolloverFailure if any I/O error occurs while copying
     */
    public void copy(String srcPath, String destPath) throws RolloverFailure {
        File srcFile = new File(srcPath);
        File destFile = new File(destPath);
        FileInputStream fis = null;
        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        try {
            fis = new FileInputStream(srcFile);
            bis = new BufferedInputStream(fis);
            fos = new FileOutputStream(destFile);
            bos = new BufferedOutputStream(fos);
            byte[] buffer = new byte[BUF_SIZE];
            int read;
            while ((read = bis.read(buffer)) != -1) {
                bos.write(buffer, 0, read);
            }
            // ensure everything is flushed to disk
            bos.flush();
        } catch (IOException e) {
            // Log the error via the inherited addError method and wrap it.
            String msg = "Failed to copy [" + srcPath + "] to [" + destPath + "]";
            addError(msg, e);
            throw new RolloverFailure(msg, e);
        } finally {
            // Close streams in reverse order, ignoring any IOException.
            if (bis != null) {
                try {
                    bis.close();
                } catch (IOException ignored) {
                }
            }
            if (bos != null) {
                try {
                    bos.close();
                } catch (IOException ignored) {
                }
            }
            // The underlying streams are already closed by the buffered ones,
            // but we close them defensively in case the buffered wrappers were
            // never created.
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException ignored) {
                }
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    /**
     * Verify that a normal copy copies the exact bytes from source to destination.
     */
    @Test
    void copyCopiesFileSuccessfully() throws Exception {
        // ----- given ---------------------------------------------------------
        // create a source file with known content
        Path src = Files.createFile(tempDir.resolve("source.txt"));
        byte[] content = "Logback test data".getBytes();
        Files.write(src, content);
        // target file (does not exist yet)
        Path target = tempDir.resolve("target.txt");
        // remember both for cleanup
        cleanupList.add(src);
        cleanupList.add(target);
        // ----- when ----------------------------------------------------------
        fileUtil.copy(src.toAbsolutePath().toString(), target.toAbsolutePath().toString());
        // ----- then ----------------------------------------------------------
        assertTrue(Files.exists(target), "Target file should exist after copy");
        byte[] copied = Files.readAllBytes(target);
        assertArrayEquals(content, copied, "Copied content must be identical to source");
    }

    /**
     * When the source file cannot be opened, the method must throw a
     * {@link RolloverFailure} and log the error via {@code addError}.
     */
    @Test
    void copyFailsAndLogsErrorWhenSourceDoesNotExist() throws Exception {
        // ----- given ---------------------------------------------------------
        // a non‑existent source file
        Path nonExistingSrc = tempDir.resolve("doesNotExist.txt");
        // a valid target file location
        Path target = tempDir.resolve("target.txt");
        cleanupList.add(target);
        // Spy on the FileUtil instance so we can verify the protected addError call
        FileUtil spyUtil = spy(new FileUtil(mockContext));
        // ----- when ----------------------------------------------------------
        RolloverFailure thrown = assertThrows(RolloverFailure.class, () -> spyUtil.copy(nonExistingSrc.toAbsolutePath().toString(), target.toAbsolutePath().toString()));
        // ----- then ----------------------------------------------------------
        assertNotNull(thrown.getMessage());
        assertTrue(thrown.getMessage().contains("Failed to copy"), "Exception message should contain the copy‑failure hint");
        // Verify that addError was invoked exactly once with a message containing the src path
        verify(spyUtil, times(1)).addError(contains(nonExistingSrc.toString()), any(IOException.class));
    }

    /**
     * Ensure that the method correctly closes streams even when an exception occurs.
     * This is indirectly verified by invoking the method with a read‑only destination
     * (on platforms where such a condition can be simulated). The test focuses on the
     * fact that no additional exception is thrown from the finally‑block.
     */
    @Test
    void copyClosesStreamsEvenOnFailure() throws Exception {
        // ----- given ---------------------------------------------------------
        Path src = Files.createFile(tempDir.resolve("src.txt"));
        Files.write(src, "data".getBytes());
        cleanupList.add(src);
        // Create a destination file and make it read‑only to provoke an IOException on write
        Path target = tempDir.resolve("readonly.txt");
        Files.createFile(target);
        target.toFile().setWritable(false);
        cleanupList.add(target);
        FileUtil spyUtil = spy(new FileUtil(mockContext));
        // ----- when ----------------------------------------------------------
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> spyUtil.copy(src.toAbsolutePath().toString(), target.toAbsolutePath().toString()));
        // ----- then ----------------------------------------------------------
        assertNotNull(ex);
        // Verify that the error was logged
        verify(spyUtil, times(1)).addError(contains(src.toString()), any(IOException.class));
        // Reset permissions so the temporary folder can be cleaned up by JUnit
        target.toFile().setWritable(true);
    }

    /**
     * IOException thrown by {@code close()} in the finally block must be ignored.
     * The copy operation should succeed and no exception should be propagated.
     */
    @Test
    void copyIgnoresIOExceptionDuringCloseInFinally() throws Exception {
        // ----- given ---------------------------------------------------------
        // Create a dummy source file with some content
        Path src = Files.createFile(tempDir.resolve("src.txt"));
        Files.write(src, "dummy".getBytes());
        Path dest = tempDir.resolve("dest.txt");
        cleanupList.add(src);
        cleanupList.add(dest);
        // Mock the construction of FileInputStream and FileOutputStream so that
        // their close() methods throw IOException.
        try (MockedConstruction<FileInputStream> mockedIn = mockConstruction(FileInputStream.class, (mock, ctx) -> {
            // normal read behaviour – return EOF immediately
            when(mock.read(any(byte[].class), anyInt(), anyInt())).thenReturn(-1);
            // throw on close
            doThrow(new IOException("close error")).when(mock).close();
        });
            MockedConstruction<FileOutputStream> mockedOut = mockConstruction(FileOutputStream.class, (mock, ctx) -> {
                // normal write behaviour – do nothing
                doNothing().when(mock).write(any(byte[].class), anyInt(), anyInt());
                // throw on close
                doThrow(new IOException("close error")).when(mock).close();
            })) {
            // ----- when ------------------------------------------------------
            // No exception should escape the method
            assertDoesNotThrow(() -> fileUtil.copy(src.toAbsolutePath().toString(), dest.toAbsolutePath().toString()));
        }
        // ----- then ---------------------------------------------------------
        // Verify that the destination file exists and contains the source data
        assertTrue(Files.exists(dest));
        assertArrayEquals(Files.readAllBytes(src), Files.readAllBytes(dest));
    }

    /**
     * Destination file cannot be created because its parent directory does not exist.
     * The method must wrap the resulting {@link IOException} in a {@link RolloverFailure}.
     */
    @Test
    void copyFailsWhenDestinationCannotBeCreated() throws Exception {
        // ----- given ---------------------------------------------------------
        Path src = Files.createFile(tempDir.resolve("src.txt"));
        Files.write(src, "data".getBytes());
        // parent directory does not exist
        Path nonExistentParent = tempDir.resolve("noDir");
        Path dest = nonExistentParent.resolve("dest.txt");
        // dest will never be created
        cleanupList.add(src);
        FileUtil spyUtil = spy(new FileUtil(mockContext));
        // ----- when ----------------------------------------------------------
        RolloverFailure ex = assertThrows(RolloverFailure.class, () -> spyUtil.copy(src.toAbsolutePath().toString(), dest.toAbsolutePath().toString()));
        // ----- then ----------------------------------------------------------
        assertNotNull(ex);
        verify(spyUtil, times(1)).addError(contains(src.toString()), any(IOException.class));
    }

    /**
     * Simulate an {@link IOException} during the read loop.
     * The method should catch it and re‑throw a {@link RolloverFailure}.
     */
    @Test
    void copyFailsWhenIOExceptionDuringRead() throws Exception {
        // ----- given ---------------------------------------------------------
        Path src = tempDir.resolve("srcBadRead.txt");
        Files.createFile(src);
        Path dest = tempDir.resolve("dest.txt");
        cleanupList.add(src);
        cleanupList.add(dest);
        // Mock FileInputStream so that the first read throws IOException
        try (MockedConstruction<FileInputStream> mockedIn = mockConstruction(FileInputStream.class, (mock, ctx) -> {
            when(mock.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("read error"));
        })) {
            FileUtil spyUtil = spy(new FileUtil(mockContext));
            // ----- when ------------------------------------------------------
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> spyUtil.copy(src.toAbsolutePath().toString(), dest.toAbsolutePath().toString()));
            // ----- then ------------------------------------------------------
            assertNotNull(ex);
            verify(spyUtil, times(1)).addError(contains(src.toString()), any(IOException.class));
        }
    }

    /**
     * Simulate an {@link IOException} during the write operation.
     * The method should catch it and re‑throw a {@link RolloverFailure}.
     */
    @Test
    void copyFailsWhenIOExceptionDuringWrite() throws Exception {
        // ----- given ---------------------------------------------------------
        Path src = Files.createFile(tempDir.resolve("src.txt"));
        Files.write(src, "content".getBytes());
        Path dest = tempDir.resolve("destBadWrite.txt");
        cleanupList.add(src);
        cleanupList.add(dest);
        // Mock FileOutputStream so that write throws IOException
        try (MockedConstruction<FileOutputStream> mockedOut = mockConstruction(FileOutputStream.class, (mock, ctx) -> {
            doThrow(new IOException("write error")).when(mock).write(any(byte[].class), anyInt(), anyInt());
        })) {
            FileUtil spyUtil = spy(new FileUtil(mockContext));
            // ----- when ------------------------------------------------------
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> spyUtil.copy(src.toAbsolutePath().toString(), dest.toAbsolutePath().toString()));
            // ----- then ------------------------------------------------------
            assertNotNull(ex);
            verify(spyUtil, times(1)).addError(contains(src.toString()), any(IOException.class));
        }
    }

    /**
     * IOException thrown by {@code bis.close()} inside the try block
     * must be caught and result in a {@link RolloverFailure}.
     */
    @Test
    void copyFailsWhenIOExceptionDuringInputCloseInTryBlock() throws Exception {
        // ----- given ---------------------------------------------------------
        Path src = Files.createFile(tempDir.resolve("src.txt"));
        Files.write(src, "data".getBytes());
        Path dest = tempDir.resolve("dest.txt");
        cleanupList.add(src);
        cleanupList.add(dest);
        // Mock FileInputStream so that close() throws after a successful read
        try (MockedConstruction<FileInputStream> mockedIn = mockConstruction(FileInputStream.class, (mock, ctx) -> {
            // read returns EOF
            when(mock.read(any(byte[].class), anyInt(), anyInt())).thenReturn(-1);
            // close throws IOException
            doThrow(new IOException("close error")).when(mock).close();
        })) {
            FileUtil spyUtil = spy(new FileUtil(mockContext));
            // ----- when ------------------------------------------------------
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> spyUtil.copy(src.toAbsolutePath().toString(), dest.toAbsolutePath().toString()));
            // ----- then ------------------------------------------------------
            assertNotNull(ex);
            verify(spyUtil, times(1)).addError(contains(src.toString()), any(IOException.class));
        }
    }

    /**
     * IOException thrown by {@code bos.close()} inside the try block
     * must be caught and result in a {@link RolloverFailure}.
     */
    @Test
    void copyFailsWhenIOExceptionDuringOutputCloseInTryBlock() throws Exception {
        // ----- given ---------------------------------------------------------
        Path src = Files.createFile(tempDir.resolve("src.txt"));
        Files.write(src, "data".getBytes());
        Path dest = tempDir.resolve("dest.txt");
        cleanupList.add(src);
        cleanupList.add(dest);
        // Mock FileOutputStream so that close() throws after a successful write
        try (MockedConstruction<FileOutputStream> mockedOut = mockConstruction(FileOutputStream.class, (mock, ctx) -> {
            // write does nothing
            doNothing().when(mock).write(any(byte[].class), anyInt(), anyInt());
            // close throws IOException
            doThrow(new IOException("close error")).when(mock).close();
        })) {
            FileUtil spyUtil = spy(new FileUtil(mockContext));
            // ----- when ------------------------------------------------------
            RolloverFailure ex = assertThrows(RolloverFailure.class, () -> spyUtil.copy(src.toAbsolutePath().toString(), dest.toAbsolutePath().toString()));
            // ----- then ------------------------------------------------------
            assertNotNull(ex);
            verify(spyUtil, times(1)).addError(contains(src.toString()), any(IOException.class));
        }
    }
}