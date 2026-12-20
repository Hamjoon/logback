package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_write_Test {

    private SyslogOutputStream syslogOutputStream;

    /**
     * Create a SyslogOutputStream that points to a dummy host/port.
     * The constructor may throw {@link UnknownHostException} or {@link SocketException},
     * so we let JUnit handle the exception.
     */
    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // "localhost" is always resolvable; port number is arbitrary for the test.
        syslogOutputStream = new SyslogOutputStream("localhost", 514);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to release the underlying socket.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /**
     * Parameter provider for the "Normal operation" group.
     *
     * Each {@link Arguments} contains:
     *   1. the source byte array,
     *   2. offset,
     *   3. length,
     *   4. the expected content of the internal buffer after the call.
     */
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// Write the whole array ("Hello")
        Arguments.of(new byte[] { 72, 101, 108, 108, 111 }, 0, 5, new byte[] { 72, 101, 108, 108, 111 }), // Write a sub‑range (bytes 2‑4 => "CDE")
        Arguments.of(new byte[] { 65, 66, 67, 68, 69, 70 }, 2, 3, new byte[] { 67, 68, 69 }), // Empty array, zero length – no‑op, buffer stays empty
        Arguments.of(new byte[] {}, 0, 0, new byte[] {}), // Offset points to the end of the array, length = 0 – still a no‑op
        Arguments.of(new byte[] { 1, 2, 3, 4, 5 }, 5, 0, new byte[] {}));
    }

    /**
     * Parameter provider for the "Invalid arguments" group.
     *
     * Each {@link Arguments} contains:
     *   1. the source byte array (may be {@code null}),
     *   2. offset,
     *   3. length,
     *   4. the expected exception class.
     */
    private static Stream<Arguments> invalidArgumentsProvider() {
        return Stream.of(// Null array → NullPointerException
        Arguments.of(null, 0, 1, NullPointerException.class), // Negative offset → IndexOutOfBoundsException
        Arguments.of(new byte[] { 10, 20, 30 }, -1, 2, IndexOutOfBoundsException.class), // Negative length → IndexOutOfBoundsException
        Arguments.of(new byte[] { 10, 20, 30 }, 1, -2, IndexOutOfBoundsException.class), // offset + len exceeds array length → IndexOutOfBoundsException
        Arguments.of(new byte[] { 1, 2, 3, 4 }, 2, 3, IndexOutOfBoundsException.class));
    }

    @Test
    void write_validByteArray_doesNotThrow() {
        byte[] data = "Test message".getBytes();
        assertDoesNotThrow(() -> syslogOutputStream.write(data, 0, data.length));
    }

    @Test
    void write_zeroLength_doesNotThrow() {
        byte[] data = "Anything".getBytes();
        assertDoesNotThrow(() -> syslogOutputStream.write(data, 0, 0));
    }

    @Test
    void write_negativeOffset_throwsIndexOutOfBoundsException() {
        byte[] data = "Sample".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> syslogOutputStream.write(data, -1, data.length));
    }

    @Test
    void write_offsetBeyondArray_throwsIndexOutOfBoundsException() {
        byte[] data = "Sample".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> syslogOutputStream.write(data, data.length + 1, 1));
    }

    @Test
    void write_lengthExceedsArray_throwsIndexOutOfBoundsException() {
        byte[] data = "Sample".getBytes();
        // offset is valid but length goes past the end of the array
        assertThrows(IndexOutOfBoundsException.class, () -> syslogOutputStream.write(data, 2, data.length));
    }

    @ParameterizedTest(name = "[{index}] Normal operation: {0}, offset={1}, len={2}")
    @MethodSource("normalOperationProvider")
    void write_normalOperation(byte[] byteArray, int offset, int len, byte[] expectedBufferContent) throws Exception {
        // Act: invoke the method under test
        syslogOutputStream.write(byteArray, offset, len);
        // Retrieve the private ByteArrayOutputStream field via reflection
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(syslogOutputStream);
        // Assert: the internal buffer contains exactly the expected bytes
        assertArrayEquals(expectedBufferContent, baos.toByteArray(), () -> "Internal buffer does not match expected content");
    }

    @ParameterizedTest(name = "[{index}] Invalid arguments: offset={1}, len={2}")
    @MethodSource("invalidArgumentsProvider")
    void write_invalidArguments(byte[] byteArray, int offset, int len, Class<? extends Throwable> expectedException) {
        // Act & Assert: the method must throw the expected exception type
        assertThrows(expectedException, () -> syslogOutputStream.write(byteArray, offset, len), () -> "Expected " + expectedException.getSimpleName() + " but none was thrown");
    }
}
