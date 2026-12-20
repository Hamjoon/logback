package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileAppender_openFile_9_SDTest {

    @Test
    public void testOpenFile() throws Exception {
        // ----- prepare two temporary file names (they are deleted so that the appender creates them) -----
        File firstTmp = File.createTempFile("logback-test1", ".log");
        File secondTmp = File.createTempFile("logback-test2", ".log");
        // we want the appender to create the files itself
        assertTrue(firstTmp.delete());
        assertTrue(secondTmp.delete());

        // ----- create the appender and give it a minimal context (required by FileAppender) -----
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(ContextUtil.getContextBase());

        // ----- open the first file -----
        appender.openFile(firstTmp.getAbsolutePath());

        // verify that the appender recorded the file name
        assertEquals(firstTmp.getAbsolutePath(), appender.getFile());

        // verify that an output stream was created and that it is a ResilientFileOutputStream
        assertNotNull(appender.getOutputStream());
        assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);

        // the file should now exist on disk
        assertTrue(firstTmp.exists());

        // keep a reference to the first stream so we can check that it gets closed later
        ResilientFileOutputStream firstStream = (ResilientFileOutputStream) appender.getOutputStream();

        // ----- open a second file (this should close the first stream) -----
        appender.openFile(secondTmp.getAbsolutePath());

        // the appender must now point to the second file
        assertEquals(secondTmp.getAbsolutePath(), appender.getFile());
        assertTrue(appender.getOutputStream() instanceof ResilientFileOutputStream);
        assertTrue(secondTmp.exists());

        // the first stream must be closed – any write attempt should throw IOException
        try {
            firstStream.write("trigger".getBytes());
            fail("Expected IOException because the previous stream should be closed after opening a new file");
        } catch (IOException expected) {
            // expected outcome
        }

        // clean‑up
        appender.stop(); // closes the current stream
        assertTrue(firstTmp.delete() || !firstTmp.exists());
        assertTrue(secondTmp.delete() || !secondTmp.exists());
    }
}
