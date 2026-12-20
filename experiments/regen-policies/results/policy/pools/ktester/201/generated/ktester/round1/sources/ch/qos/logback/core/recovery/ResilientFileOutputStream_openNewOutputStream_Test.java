package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_openNewOutputStream_Test{

    private Path tempFilePath;
    private ResilientFileOutputStream resilientFileOutputStream;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file for each test
        tempFilePath = Files.createTempFile("resilient-test-", ".log");
        // Initialise the class under test. The constructor opens its own stream,
        // but we are interested in the behaviour of openNewOutputStream().
        resilientFileOutputStream = new ResilientFileOutputStream(
                tempFilePath.toFile(),
                false,            // append flag – the method under test should ignore this
                1024L             // buffer size
        );
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close any streams that might still be open and delete the temp file
        if (resilientFileOutputStream != null) {
            try {
                resilientFileOutputStream.close();
            } catch (Exception ignored) {
                // ignore – the stream may already be closed
            }
        }
        Files.deleteIfExists(tempFilePath);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up
    }

    @Test
    void testOpenNewOutputStreamReturnsBufferedOutputStream() throws IOException {
        // WHEN
        OutputStream os = resilientFileOutputStream.openNewOutputStream();

        // THEN
        assertNotNull(os, "The opened OutputStream should not be null");
        assertTrue(os instanceof BufferedOutputStream,
                "The opened OutputStream should be a BufferedOutputStream");
        // Clean up the stream created by the method under test
        os.close();
    }

    @Test
    void testOpenNewOutputStreamAppendsToFile() throws IOException {
        // GIVEN – write an initial payload to the file
        String first = "first";
        Files.writeString(tempFilePath, first, StandardOpenOption.WRITE);

        // WHEN – obtain a new OutputStream via the method under test and write more data
        OutputStream os = resilientFileOutputStream.openNewOutputStream();
        String second = "second";
        os.write(second.getBytes());
        os.flush();
        os.close();

        // THEN – the file should contain the original data followed by the new data
        String actual = Files.readString(tempFilePath);
        assertEquals(first + second, actual,
                "openNewOutputStream should open the file in append mode, preserving existing content");
    }
}