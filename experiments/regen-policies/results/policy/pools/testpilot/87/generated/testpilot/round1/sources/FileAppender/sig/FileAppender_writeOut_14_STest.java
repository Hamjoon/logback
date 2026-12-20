package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.util.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class FileAppender_writeOut_14_STest {

    /**
     * Verify that {@link FileAppender#writeOut(Object)} correctly delegates to the
     * configured {@link Encoder} and writes the resulting bytes to the underlying file.
     */
    @Test
    public void testWriteOut() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // temporary file that the appender will write to
        Path tempPath = Files.createTempFile("logback-test-", ".log");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // a dummy event – the concrete type is irrelevant because we mock the encoder
        Object dummyEvent = new Object();

        // mock encoder that returns a known byte array for the dummy event
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        byte[] expectedBytes = "logback-test-message".getBytes("UTF-8");
        Mockito.when(mockEncoder.encode(dummyEvent)).thenReturn(expectedBytes);

        // a concrete subclass that exposes the protected writeOut method
        class TestableFileAppender<E> extends FileAppender<E> {
            void callWriteOut(E e) throws java.io.IOException {
                super.writeOut(e);
            }
        }

        TestableFileAppender<Object> appender = new TestableFileAppender<>();
        appender.setContext(new ContextBase());
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);
        appender.setEncoder(mockEncoder);
        appender.start(); // opens the file for writing

        // ----- act -------------------------------------------------------------
        appender.callWriteOut(dummyEvent);
        appender.stop(); // flushes and closes the file

        // ----- assert ----------------------------------------------------------
        byte[] actualFileContent = Files.readAllBytes(tempPath);
        assertArrayEquals("File content should match the bytes produced by the encoder",
                expectedBytes, actualFileContent);
    }
}
