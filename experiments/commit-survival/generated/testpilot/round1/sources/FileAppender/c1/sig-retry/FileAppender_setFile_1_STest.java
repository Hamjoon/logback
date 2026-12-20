package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.OutputStream;

/**
 * Tests for {@link FileAppender#setFile(String)}.
 */
public class FileAppender_setFile_1_STest {

    @Test
    public void testSetFile() throws Exception {
        // ----- prepare a temporary file name -----
        File temp = File.createTempFile("logback-test-", ".log");
        // we only need the name; the file will be deleted at the end of the test
        String tempPath = temp.getAbsolutePath();

        // ----- create the appender -----
        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(new ContextBase());

        // ----- set a valid file name and start the appender -----
        appender.setFile(tempPath);
        appender.start();

        // verify that the file name was stored
        assertEquals("File name should be stored", tempPath, appender.getFile());

        // verify that the output stream is a ResilientFileOutputStream pointing to the same file
        OutputStream os = appender.getOutputStream();
        assertNotNull("OutputStream should be non‑null after start", os);
        assertThat("OutputStream should be a ResilientFileOutputStream", os,
                Matchers.instanceOf(ResilientFileOutputStream.class));

        ResilientFileOutputStream rfos = (ResilientFileOutputStream) os;
        // ResilientFileOutputStream exposes the underlying File via getFile()
        assertEquals("ResilientFileOutputStream should reference the same file",
                tempPath, rfos.getFile().getAbsolutePath());

        // ----- now set the file to null and verify cleanup -----
        appender.setFile(null);

        assertNull("File name should be cleared after setting null", appender.getFile());
        assertNull("OutputStream should be cleared after setting null", appender.getOutputStream());

        // ----- cleanup -----
        // stop the appender to release resources (if any) and delete the temp file
        appender.stop();
        if (temp.exists()) {
            assertTrue("Temporary file should be deletable", temp.delete());
        }
    }
}
