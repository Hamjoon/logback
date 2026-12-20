package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.ContextBase;          // <-- corrected import
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import java.io.File;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.Assert.*;

public class FileAppender_openFile_9_SBTest {

    @Test
    public void testOpenFile() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will be automatically removed on JVM exit
        Path tempRoot = Files.createTempDirectory("logback-test");
        // a nested directory that does NOT exist yet
        Path nestedDir = tempRoot.resolve("a/b/c");
        Path logFile = nestedDir.resolve("test.log");
        // sanity check – the directory must not exist before the call
        assertFalse(Files.exists(nestedDir));

        // instantiate a concrete FileAppender (raw type is sufficient for the test)
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        // use a small buffer size to keep the test fast
        appender.setBufferSize(new FileSize(0));
        appender.setAppend(false);

        // ----- act -----------------------------------------------------------
        // the method under test – it should create the missing parent directories
        // and install a ResilientFileOutputStream as the appender's output stream
        appender.openFile(logFile.toString());

        // ----- assert --------------------------------------------------------
        // 1. the missing parent directories must have been created
        assertTrue("Parent directories should be created", Files.isDirectory(nestedDir));

        // 2. the appender must hold a ResilientFileOutputStream instance
        //    (the field is declared in OutputStreamAppender as a protected member)
        Field osField = FileAppender.class.getSuperclass().getDeclaredField("outputStream");
        osField.setAccessible(true);
        OutputStream os = (OutputStream) osField.get(appender);
        assertNotNull("outputStream should not be null", os);
        assertTrue("outputStream should be a ResilientFileOutputStream",
                os instanceof ResilientFileOutputStream);

        // 3. the underlying file should exist (ResilientFileOutputStream creates it eagerly)
        File createdFile = logFile.toFile();
        assertTrue("Log file should exist after openFile()", createdFile.exists());

        // cleanup – close the appender and delete the temporary files
        appender.stop();
        Files.deleteIfExists(logFile);
        Files.deleteIfExists(nestedDir);
        // delete the whole temporary tree
        Files.walk(tempRoot)
                .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (Exception ignored) {
                    }
                });
    }
}
