package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_write_2_Test {

    private static final String LOCALHOST = "127.0.0.1";

    // standard syslog port (arbitrary for the test)
    private static final int TEST_PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Initialise the class under test with a reachable host and an arbitrary port.
        syslogOutputStream = new SyslogOutputStream(LOCALHOST, TEST_PORT);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to release the underlying DatagramSocket.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /**
     * Supplies test data for {@link #writeBasicFunctionality(int[], byte[], String)}.
     *
     * Each argument consists of:
     *   – an int[] with the values passed to {@code write(int)},
     *   – a byte[] representing the expected content of the internal buffer,
     *   – a human‑readable description.
     */
    static Stream<Arguments> basicWriteProvider() {
        return Stream.of(// Write ASCII 'A' (65)
        Arguments.of(new int[] { 65 }, new byte[] { 0x41 }, "Write the ASCII character 'A' (value 65)"), // Write the characters of the string "Hello"
        Arguments.of(new int[] { 72, 101, 108, 108, 111 }, new byte[] { 72, 101, 108, 108, 111 }, "Write the string \"Hello\" one byte at a time"), // Negative value –1 should become 0xFF
        Arguments.of(new int[] { -1 }, new byte[] { (byte) 0xFF }, "Negative -1 becomes byte 0xFF"), // Value larger than a byte (300) – only low 8 bits are kept (44 / 0x2C)
        Arguments.of(new int[] { 300 }, new byte[] { (byte) (300 & 0xFF) }, "Value 300 masked to low 8 bits (0x2C)"), // Edge values 0, 255, 128
        Arguments.of(new int[] { 0, 255, 128 }, new byte[] { 0, (byte) 0xFF, (byte) 0x80 }, "Edge values 0, 255, and 128"));
    }

    @Test
    void writeSingleByteDoesNotThrow() {
        // write ASCII 'A'
        assertDoesNotThrow(() -> syslogOutputStream.write(0x41));
    }

    @Test
    void writeMultipleBytesDoesNotThrow() {
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 256; i++) {
                syslogOutputStream.write(i);
            }
        });
    }

    @Test
    void writeNegativeValueIsMaskedAndDoesNotThrow() {
        // According to OutputStream contract, the low eight bits are written.
        assertDoesNotThrow(() -> syslogOutputStream.write(-1));
    }

    @Test
    void writeAfterCloseThrowsIOException() throws IOException {
        syslogOutputStream.close();
        Assertions.assertThrows(IOException.class, () -> syslogOutputStream.write(0x55), "Writing after close should throw IOException");
    }

    /**
     * Parameterised test that writes one or more integers via {@code write(int)}
     * and then checks the private {@code ByteArrayOutputStream} contains the
     * expected byte sequence.
     *
     * The low‑order eight bits of the supplied integer are written, matching the
     * contract of {@link java.io.OutputStream#write(int)}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicWriteProvider")
    void writeBasicFunctionality(int[] inputs, byte[] expected, String description) throws Exception {
        // Act: write each supplied integer value.
        for (int b : inputs) {
            syslogOutputStream.write(b);
        }
        // Use reflection to obtain the private ByteArrayOutputStream.
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(syslogOutputStream);
        // Assert: the internal buffer matches the expected byte array.
        assertArrayEquals(expected, baos.toByteArray(), () -> "Failed for case: " + description);
    }

    /**
     * Verifies that invoking {@code write(int)} on a {@code null} reference
     * throws a {@link NullPointerException}.
     */
    @Test
    void writeOnNullReferenceThrowsNPE() {
        SyslogOutputStream nullStream = null;
        assertThrows(NullPointerException.class, () -> nullStream.write(0), "Calling write on a null SyslogOutputStream should throw NPE");
    }
}
