package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests the {@code openFile(String)} method of {@link FileAppender}.
 */
public class FileAppender_openFile_9_SBTest {

    @Test
    public void testOpenFile() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory and a nested file path that does not exist yet
        Path tempDir = Files.createTempDirectory("logback-test-");
        tempDir.toFile().deleteOnExit();

        Path subDir = tempDir.resolve("subdir");
        Path logFile = subDir.resolve("test.log");
        String fileName = logFile.toAbsolutePath().toString();

        // sanity check – the parent directory must not exist before the call
        assertFalse("Parent directory should not exist before openFile()", subDir.toFile().exists());

        // create a concrete FileAppender instance (generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we are only interested in openFile()
            }
        };
        // set a minimal context required by ResilientFileOutputStream
        appender.setContext(new ContextBase());

        // optional: configure buffer size and append mode to make the test deterministic
        appender.setAppend(false);
        appender.setBufferSize(new FileSize(1024));

        // ----- act -----------------------------------------------------------
        appender.openFile(fileName);

        // ----- assert --------------------------------------------------------
        // 1. parent directories have been created
        assertTrue("Parent directory should be created by openFile()", subDir.toFile().exists());

        // 2. the output stream set on the appender is a ResilientFileOutputStream
        assertNotNull("OutputStream should not be null after openFile()", appender.getOutputStream());
        assertTrue("OutputStream should be a ResilientFileOutputStream",
                appender.getOutputStream() instanceof ResilientFileOutputStream);

        // 3. the ResilientFileOutputStream points to the correct file
        ResilientFileOutputStream rfos = (ResilientFileOutputStream) appender.getOutputStream();
        // ResilientFileOutputStream stores the target file in a private field named "file"
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        File actualFile = (File) fileField.get(rfos);
        assertEquals("ResilientFileOutputStream should reference the file passed to openFile()",
                new File(fileName).getAbsoluteFile(), actualFile.getAbsoluteFile());

        // 4. the internal write lock must be released after the method returns
        Field lockField = FileAppender.class.getSuperclass().getDeclaredField("streamWriteLock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(appender);
        assertFalse("streamWriteLock must be unlocked after openFile()", lock.isLocked());

        // cleanup – close the appender to release the file handle
        appender.stop();
    }
}
