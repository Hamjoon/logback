package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_write_2_Test {

    /**
     * Instance under test – created before each test method.
     */
    private SyslogOutputStream syslogOutputStream;

    /**
     * Host name used for the {@link SyslogOutputStream} constructor.
     */
    private static final String HOST = "localhost";

    /**
     * Arbitrary port – the actual value is irrelevant for the write‑int test.
     */
    private static final int PORT = 514;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Create a fresh SyslogOutputStream for every test to avoid cross‑test interference.
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to release the underlying DatagramSocket.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /**
     * Verifies that {@code write(int)} can be called without throwing an exception.
     * The test also confirms that the stream remains functional afterwards by
     * writing a second byte and flushing the stream.
     */
    @Test
    void testWriteIntDoesNotThrowAndStreamRemainsUsable() {
        // given
        // ASCII 'A'
        int firstByte = 0x41;
        // when / then – first write must not throw
        assertDoesNotThrow(() -> syslogOutputStream.write(firstByte), "write(int) should not throw an IOException");
        // The stream should still be usable; write another byte and flush.
        // ASCII 'B'
        int secondByte = 0x42;
        assertDoesNotThrow(() -> {
            syslogOutputStream.write(secondByte);
            // flush is part of the public API
            syslogOutputStream.flush();
        }, "Stream should remain usable after a successful write(int)");
    }

    /**
     * {@code writeSingleByte} group – writes a single ASCII character ('A')
     * and checks that the internal {@code ByteArrayOutputStream} contains exactly
     * that byte.
     */
    @Test
    void testWriteSingleByte_BufferContainsExactlyWrittenByte() throws Exception {
        // given
        // ASCII 'A'
        int byteToWrite = 0x41;
        // when
        syslogOutputStream.write(byteToWrite);
        // then – use reflection to obtain the private 'baos' field
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        java.io.ByteArrayOutputStream baos = (java.io.ByteArrayOutputStream) baosField.get(syslogOutputStream);
        byte[] actual = baos.toByteArray();
        // Expected byte array
        byte[] expected = new byte[] { (byte) byteToWrite };
        assertArrayEquals(expected, actual, () -> "Internal ByteArrayOutputStream should contain exactly the written byte. Expected: " + Arrays.toString(expected) + ", but was: " + Arrays.toString(actual));
    }
}
