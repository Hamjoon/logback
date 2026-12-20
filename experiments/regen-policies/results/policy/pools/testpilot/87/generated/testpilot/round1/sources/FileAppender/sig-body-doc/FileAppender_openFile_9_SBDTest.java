package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.util.ContextBase;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;

import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.junit.Assert.*;

public class FileAppender_openFile_9_SBDTest {

    @Test
    public void testOpenFile() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will be automatically cleaned up
        Path tempRoot = Files.createTempDirectory("logback-test");
        File parentDir = new File(tempRoot.toFile(), "subdir");
        File logFile = new File(parentDir, "test.log");

        // sanity check – the parent directory must not exist before the call
        assertFalse("Parent directory must not exist before openFile()", parentDir.exists());

        // configure a minimal FileAppender instance
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());          // required context
        appender.setAppend(false);                      // simple non‑append mode
        appender.setBufferSize(new FileSize(1024));     // default buffer size

        // ----- act -----------------------------------------------------------
        appender.openFile(logFile.getAbsolutePath());

        // ----- assert --------------------------------------------------------
        // 1. the missing parent directories should have been created
        assertTrue("Parent directory should be created by openFile()", parentDir.isDirectory());

        // 2. the appender must hold a ResilientFileOutputStream as its output stream
        OutputStream os = appender.getOutputStream();
        assertNotNull("OutputStream must not be null after openFile()", os);
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                os instanceof ResilientFileOutputStream);

        // 3. the ResilientFileOutputStream must reference the file we asked for
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) os;
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        File internalFile = (File) fileField.get(rfos);
        assertEquals("ResilientFileOutputStream should wrap the requested file",
                logFile.getAbsolutePath(), internalFile.getAbsolutePath());

        // ----- cleanup --------------------------------------------------------
        // close the stream and delete the temporary files/directories
        appender.stop();
        Files.walk(tempRoot)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
    }
}
