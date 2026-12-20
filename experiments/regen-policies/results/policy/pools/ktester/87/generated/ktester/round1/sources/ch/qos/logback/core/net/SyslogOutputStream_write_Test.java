package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_write_Test {

    private SyslogOutputStream syslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // The constructor that takes host/port creates a DatagramSocket internally.
        // The socket is never used in the write‑byte[] tests, so a harmless host/port is fine.
        syslogOutputStream = new SyslogOutputStream("localhost", 514);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to release the
        // underlying DatagramSocket.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /**
     * Returns a copy of the internal {@code baos} buffer.
     *
     * @return the bytes currently stored in the private ByteArrayOutputStream
     */
    private byte[] getInternalBuffer() {
        try {
            Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
            baosField.setAccessible(true);
            ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(syslogOutputStream);
            return baos.toByteArray();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access internal buffer", e);
        }
    }

    /**
     * Supplies the valid single‑write test cases.
     */
    private static Stream<Arguments> provideValidWriteCases() {
        return Stream.of(// Simple valid write: offset 1, len 3 → [20,30,40]
        Arguments.of(new byte[] { 10, 20, 30, 40, 50 }, 1, 3, new byte[] { 20, 30, 40 }), // Writing with length 0 must not modify the buffer (empty)
        Arguments.of(new byte[] { 99, 100 }, 0, 0, new byte[] {}), // Whole array write
        Arguments.of(new byte[] { 5, 6, 7, 8 }, 0, 4, new byte[] { 5, 6, 7, 8 }));
    }

    /**
     * Supplies the invalid test cases defined in the JSON specification.
     */
    private static Stream<Arguments> provideInvalidWriteCases() {
        return Stream.of(// Null array
        Arguments.of(null, 0, 1, NullPointerException.class), // Negative offset
        Arguments.of(new byte[] { 1, 2, 3 }, -1, 2, IndexOutOfBoundsException.class), // Negative length
        Arguments.of(new byte[] { 1, 2, 3 }, 0, -2, IndexOutOfBoundsException.class), // offset + len exceeds array length
        Arguments.of(new byte[] { 10, 20, 30 }, 2, 2, IndexOutOfBoundsException.class), // Offset greater than array length (even with len 0)
        Arguments.of(new byte[] { 1, 2, 3 }, 4, 0, IndexOutOfBoundsException.class));
    }

    @Test
    void write_ValidData_DoesNotThrow() {
        byte[] data = "Test message".getBytes();
        assertDoesNotThrow(() -> syslogOutputStream.write(data, 0, data.length));
    }

    @Test
    void write_NullArray_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> syslogOutputStream.write(null, 0, 1));
    }

    @Test
    void write_NegativeOffset_ThrowsIndexOutOfBoundsException() {
        byte[] data = "abc".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> syslogOutputStream.write(data, -1, 2));
    }

    @Test
    void write_NegativeLength_ThrowsIndexOutOfBoundsException() {
        byte[] data = "abc".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> syslogOutputStream.write(data, 0, -2));
    }

    @Test
    void write_OffsetPlusLengthExceedsArray_ThrowsIndexOutOfBoundsException() {
        byte[] data = "abc".getBytes();
        // offset 1 + len 3 = 4 > array length 3
        assertThrows(IndexOutOfBoundsException.class, () -> syslogOutputStream.write(data, 1, 3));
    }

    /**
     * Parameterized test that verifies normal behaviour of {@code write(byte[],int,int)}.
     * The internal buffer is inspected via reflection.
     */
    @ParameterizedTest(name = "[{index}] offset={1}, len={2}")
    @MethodSource("provideValidWriteCases")
    void write_ValidData_SingleWrite_UpdatesInternalBuffer(byte[] input, int offset, int len, byte[] expected) throws IOException {
        // Act
        syslogOutputStream.write(input, offset, len);
        // Assert
        assertArrayEquals(expected, getInternalBuffer(), () -> "Internal buffer does not match expected after write");
    }

    @Test
    void write_TwoConsecutiveWrites_AccumulatesData() throws IOException {
        // First write: copy first two bytes → [1,2]
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        syslogOutputStream.write(data, 0, 2);
        // Second write: copy remaining three bytes → [3,4,5]
        syslogOutputStream.write(data, 2, 3);
        // Expected accumulation → [1,2,3,4,5]
        assertArrayEquals(new byte[] { 1, 2, 3, 4, 5 }, getInternalBuffer(), "Internal buffer should contain the concatenation of both writes");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideInvalidWriteCases")
    void write_InvalidArguments_ThrowsException(byte[] input, int offset, int len, Class<? extends Throwable> expectedException) {
        // Act & Assert
        assertThrows(expectedException, () -> syslogOutputStream.write(input, offset, len));
    }
}
