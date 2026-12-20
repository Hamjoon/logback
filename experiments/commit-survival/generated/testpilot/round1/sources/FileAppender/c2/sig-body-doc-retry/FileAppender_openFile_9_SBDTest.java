package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

/**
 * Tests the {@link FileAppender#openFile(String)} method.
 */
public class FileAppender_openFile_9_SBDTest {

    @Test
    public void testOpenFile() throws IOException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary directory that will be automatically deleted on JVM exit.
        Path tempRoot = Files.createTempDirectory("logback-test-");
        // Build a path to a *non‑existent* sub‑directory and file.
        Path missingParent = tempRoot.resolve("subdir1/subdir2");
        Path targetFile = missingParent.resolve("test.log");

        // Ensure the parent directories really do not exist before the call.
        assertFalse("Parent directory must not exist before test", Files.exists(missingParent));

        // Create a FileAppender instance (generic type is irrelevant for this test).
        FileAppender<Object> appender = new FileAppender<>();
        // Provide a mock Context – the real context is not needed for openFile().
        appender.setContext(Mockito.mock(Context.class));
        // Use the default settings (append = false, bufferSize = 8192) – they are fine.

        // ----- Act -----------------------------------------------------------
        // Call the method under test.
        appender.openFile(targetFile.toString());

        // ----- Assert --------------------------------------------------------
        // 1. The missing parent directories must have been created.
        assertTrue("Parent directories should be created", Files.isDirectory(missingParent));

        // 2. The output stream set on the appender must be a ResilientFileOutputStream.
        assertNotNull("OutputStream must be set", appender.getOutputStream());
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);

        // 3. The ResilientFileOutputStream must point to the file we asked for.
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) appender.getOutputStream();
        File actualFile = rfos.getFile();
        assertEquals("ResilientFileOutputStream should reference the target file",
                targetFile.toFile().getAbsolutePath(),
                actualFile.getAbsolutePath());

        // 4. The file itself should now exist (it is created lazily by the stream,
        //    but the constructor of ResilientFileOutputStream creates the file).
        assertTrue("Target log file should exist after openFile()", actualFile.isFile());

        // Clean up – close the stream and delete the temporary hierarchy.
        appender.stop(); // stops the appender and closes the stream
        deleteRecursive(tempRoot);
    }

    /**
     * Recursively deletes a directory tree using {@link Files#walkFileTree}.
     *
     * @param root the root path to delete
     * @throws IOException if an I/O error occurs
     */
    private static void deleteRecursive(Path root) throws IOException {
        if (Files.notExists(root)) {
            return;
        }
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    throws IOException {
                Files.deleteIfExists(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc)
                    throws IOException {
                Files.deleteIfExists(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
