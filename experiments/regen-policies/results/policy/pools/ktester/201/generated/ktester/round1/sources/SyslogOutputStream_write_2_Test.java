package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_write_2_Test {

    private static final String HOST = "127.0.0.1";

    private static final int PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Create a fresh instance for each test.
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to release the underlying socket.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /**
     * Supplies the three test cases defined in the JSON document.
     */
    private static Stream<Arguments> provideWriteSingleByteCases() {
        return Stream.of(// 'A'
        Arguments.of(65, new byte[] { 65 }), Arguments.of(0, new byte[] { 0 }), Arguments.of(255, new byte[] { (byte) 255 }));
    }

    @Test
    void writeSingleByteDoesNotThrow() {
        // 'A'
        assertDoesNotThrow(() -> syslogOutputStream.write(0x41));
    }

    @Test
    void writeMultipleBytesSequentiallyDoesNotThrow() {
        assertAll(() -> syslogOutputStream.write(0x00), () -> syslogOutputStream.write(0x7F), // low‑order 8 bits are written
        () -> syslogOutputStream.write(0x80), () -> syslogOutputStream.write(0xFF));
    }

    @Test
    void writeAfterCloseThrowsIOException() throws IOException {
        syslogOutputStream.close();
        assertThrows(IOException.class, () -> syslogOutputStream.write(0x55));
    }

    @Test
    void getPortReturnsConfiguredPort() {
        assertEquals(PORT, syslogOutputStream.getPort(), "The port reported by the stream should match the one supplied to the constructor");
    }

    /**
     * Verifies that a single call to {@code write(int)} stores exactly the
     * low‑order byte in the internal buffer.
     *
     * Test cases are derived from the supplied JSON:
     *   - 65  → [65]   (typical ASCII character 'A')
     *   - 0   → [0]    (minimum value)
     *   - 255 → [255]  (maximum unsigned byte value)
     */
    @ParameterizedTest(name = "write({0}) → expected buffer {1}")
    @MethodSource("provideWriteSingleByteCases")
    void writeSingleByteShouldStoreCorrectByte(int b, byte[] expected) throws Exception {
        // Act
        syslogOutputStream.write(b);
        // Use reflection to obtain the private ByteArrayOutputStream
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(syslogOutputStream);
        // Assert
        assertArrayEquals(expected, baos.toByteArray(), () -> "Buffer content after write(" + b + ") does not match expected");
    }
}
