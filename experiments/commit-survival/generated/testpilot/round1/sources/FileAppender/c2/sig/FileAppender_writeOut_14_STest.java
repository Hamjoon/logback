package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class FileAppender_writeOut_14_STest {

    /**
     * A thin wrapper that makes the protected {@code writeOut(E)} method visible for testing.
     */
    private static class TestableFileAppender extends FileAppender<String> {
        void publicWriteOut(String event) throws IOException {
            super.writeOut(event);
        }
    }

    @Test
    public void testWriteOut() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file that will be used by the appender
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();

        // a very simple layout that just returns the event string unchanged
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event;
            }
        };

        // configure the appender
        TestableFileAppender appender = new TestableFileAppender();
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);               // start with a clean file
        appender.setImmediateFlush(true);
        appender.setContext(new ContextBase());
        appender.setLayout(layout);
        appender.start();                         // opens the underlying output stream

        // ----- act -----------------------------------------------------------
        String message = "Hello‑Logback‑WriteOut‑Test";
        appender.publicWriteOut(message);
        appender.stop();                          // closes the output stream

        // ----- assert --------------------------------------------------------
        String fileContent = new String(Files.readAllBytes(tempFile.toPath()), StandardCharsets.UTF_8);
        assertEquals("The file should contain exactly the written message", message, fileContent);
    }
}
