package ch.qos.logback.core;

import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class FileAppender_setAppend_12_STest {

    @Test
    public void testSetAppend() throws IOException {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary file with some initial content.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test-", ".log");
        tempFile.deleteOnExit();
        byte[] initialBytes = "initial".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(initialBytes);
        }
        assertEquals("pre‑condition: file must contain the initial data",
                initialBytes.length, tempFile.length());

        // -----------------------------------------------------------------
        // 2. Build a minimal FileAppender (needs a working encoder).
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // Simple encoder that returns a constant byte array – we never actually log,
        // we only need the encoder to satisfy the FileAppender contract.
        EncoderBase<Object> encoder = new EncoderBase<Object>() {
            @Override
            public byte[] encode(Object event) {
                return "msg\n".getBytes(StandardCharsets.UTF_8);
            }
        };
        encoder.setContext(context);
        encoder.start();

        FileAppender<Object> appender = new FileAppender<>();
        appender.setContext(context);
        appender.setFile(tempFile.getAbsolutePath());
        appender.setEncoder(encoder);

        // -----------------------------------------------------------------
        // 3. Case A – append = false (file must be truncated on start).
        // -----------------------------------------------------------------
        appender.setAppend(false);
        appender.start();

        // After start the file should be empty because append was disabled.
        assertEquals("file should be truncated when append is false", 0, tempFile.length());

        appender.stop();

        // -----------------------------------------------------------------
        // 4. Re‑populate the file with the same initial data.
        // -----------------------------------------------------------------
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(initialBytes);
        }
        assertEquals("re‑populate: file must contain the initial data again",
                initialBytes.length, tempFile.length());

        // -----------------------------------------------------------------
        // 5. Case B – append = true (file must retain its existing content).
        // -----------------------------------------------------------------
        appender.setAppend(true);
        appender.start();

        // The file length must be unchanged because the appender opened the file in append mode.
        assertEquals("file must retain its content when append is true",
                initialBytes.length, tempFile.length());

        // Clean‑up
        appender.stop();
        encoder.stop();
        context.stop();
    }
}
