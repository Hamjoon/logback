package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextBase;          // fixed import
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileAppender#openFile(String)}.
 */
public class FileAppender_openFile_9_SBTest {

    @Test
    public void testOpenFile() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will be automatically cleaned up
        Path tempDir = Files.createTempDirectory("logback-test-");
        // a nested directory that does NOT exist yet
        Path nestedDir = tempDir.resolve("subdir");
        Path logFile = nestedDir.resolve("test.log");
        File logFileFile = logFile.toFile();

        // sanity check – the parent directory must not exist before the call
        assertFalse("Parent directory should not exist before openFile()", nestedDir.toFile().exists());

        // create a concrete FileAppender (anonymous subclass) – we only need the
        // openFile logic, so append() can be a no‑op.
        FileAppender<Object> appender = new FileAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }
        };
        appender.setContext(new ContextBase());
        appender.setAppend(false);
        appender.setBufferSize(new FileSize(1024));

        // ----- act -----------------------------------------------------------
        appender.openFile(logFileFile.getAbsolutePath());

        // ----- assert ---------------------------------------------------------
        // 1. the missing parent directories must have been created
        assertTrue("Parent directory should have been created", nestedDir.toFile().exists());

        // 2. the output stream must be a ResilientFileOutputStream
        Field osField = FileAppender.class.getSuperclass().getDeclaredField("outputStream");
        osField.setAccessible(true);
        Object os = osField.get(appender);
        assertNotNull("outputStream should not be null after openFile", os);
        assertTrue("outputStream should be a ResilientFileOutputStream",
                os instanceof ResilientFileOutputStream);
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) os;

        // 3. the underlying file should be the one we asked for and must exist
        // (ResilientFileOutputStream creates the file on construction)
        assertEquals("ResilientFileOutputStream should point to the requested file",
                logFileFile.getAbsolutePath(), rfos.getFile().getAbsolutePath());
        assertTrue("Log file should exist after openFile", logFileFile.exists());

        // clean up
        appender.stop();
        Files.deleteIfExists(logFile);
        Files.deleteIfExists(nestedDir);
        Files.deleteIfExists(tempDir);
    }
}
