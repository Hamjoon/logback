package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.spi.ContextBase;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_STest {

    @Test
    public void testSetPrudent() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file for the appender to write to
        Path tempPath = Files.createTempFile("logback-test", ".log");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // instantiate the appender and give it a minimal context
        FileAppender<?> appender = new FileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());

        // ----- act -----------------------------------------------------------
        // enable prudent mode
        appender.setPrudent(true);
        // start the appender so that the output stream is created
        appender.start();

        // ----- assert --------------------------------------------------------
        // 1. The prudent flag forces append=true, bufferedIO=false, immediateFlush=true
        assertTrue("Appender should be in append mode when prudent is true", appender.isAppend());
        // bufferedIO is a protected field in OutputStreamAppender; use reflection to read it
        Field bufferedIOField = FileAppender.class.getSuperclass().getDeclaredField("bufferedIO");
        bufferedIOField.setAccessible(true);
        boolean bufferedIO = (boolean) bufferedIOField.get(appender);
        assertFalse("Appender should disable bufferedIO when prudent is true", bufferedIO);
        assertTrue("Appender should enable immediateFlush when prudent is true", appender.isImmediateFlush());

        // 2. The underlying output stream must be a ResilientFileOutputStream
        // The field 'outputStream' is declared in OutputStreamAppender (the direct superclass)
        Field outputStreamField = FileAppender.class.getSuperclass().getDeclaredField("outputStream");
        outputStreamField.setAccessible(true);
        Object outputStream = outputStreamField.get(appender);
        assertNotNull("OutputStream should have been created", outputStream);
        assertTrue("OutputStream should be a ResilientFileOutputStream when prudent is true",
                outputStream instanceof ResilientFileOutputStream);

        // clean up
        appender.stop();
        Files.deleteIfExists(tempPath);
    }
}
