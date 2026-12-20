package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_write_Test {

    private static final String HOST = "localhost";

    // standard syslog port (value is not used in these tests)
    private static final int PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Create a fresh instance for each test to avoid cross‑test interference.
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /* --------------------------------------------------------------------- *
     * Helper to read the private ByteArrayOutputStream content via reflection.
     * --------------------------------------------------------------------- */
    private static byte[] getInternalBuffer(SyslogOutputStream stream) throws Exception {
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(stream);
        // ByteArrayOutputStream provides a safe copy.
        return baos.toByteArray();
    }

    private static Stream<Arguments> provideValidWriteCases() {
        return Stream.of(// Normal sub‑range write.
        Arguments.of(new byte[] { 10, 20, 30, 40, 50 }, 1, 3, new byte[] { 20, 30, 40 }, "Normal case: writes a sub‑range (offset 1, length 3)"), // Whole array write.
        Arguments.of(new byte[] { 1, 2, 3 }, 0, 3, new byte[] { 1, 2, 3 }, "Writes the whole array when offset is 0 and length equals array size"), // Zero‑length write – buffer stays empty.
        Arguments.of(new byte[] { 5, 6, 7, 8 }, 2, 0, new byte[] {}, "Zero‑length write should not modify the buffer"), // Empty array, zero length.
        Arguments.of(new byte[] {}, 0, 0, new byte[] {}, "Writing zero bytes from an empty array is a no‑op"), // Offset equal to array length with zero length – legal no‑op.
        Arguments.of(new byte[] { 9, 9, 9 }, 3, 0, new byte[] {}, "Offset equal to array length with zero length results in no data written"));
    }

    private static Stream<Arguments> provideInvalidWriteCases() {
        return Stream.of(// Negative offset.
        Arguments.of(new byte[] { 1, 2, 3 }, -1, 2, IndexOutOfBoundsException.class, "Negative offset should cause IndexOutOfBoundsException"), // Negative length.
        Arguments.of(new byte[] { 1, 2, 3 }, 1, -1, IndexOutOfBoundsException.class, "Negative length should cause IndexOutOfBoundsException"), // Offset + length exceeds array bounds.
        Arguments.of(new byte[] { 1, 2, 3 }, 2, 2, IndexOutOfBoundsException.class, "Offset + length exceeding array bounds should cause IndexOutOfBoundsException"), // Offset greater than array length even with zero length.
        Arguments.of(new byte[] { 1, 2, 3 }, 4, 0, IndexOutOfBoundsException.class, "Offset greater than array length must trigger IndexOutOfBoundsException"), // Null array.
        Arguments.of(null, 0, 1, NullPointerException.class, "Passing a null byte array must result in NullPointerException"));
    }

    @Test
    void write_FullArray_NoException() throws IOException {
        // GIVEN
        byte[] data = "TestMessage".getBytes();
        // WHEN / THEN
        assertDoesNotThrow(() -> syslogOutputStream.write(data, 0, data.length));
    }

    @Test
    void write_SubRange_NoException() throws IOException {
        // GIVEN
        // length = 10
        byte[] data = "ABCDEFGHIJ".getBytes();
        // start at 'C'
        int offset = 2;
        // write "CDEFG"
        int len = 5;
        // WHEN / THEN
        assertDoesNotThrow(() -> syslogOutputStream.write(data, offset, len));
    }

    @Test
    void write_ZeroLength_NoException() throws IOException {
        // GIVEN
        byte[] data = "Anything".getBytes();
        // WHEN / THEN
        assertDoesNotThrow(() -> syslogOutputStream.write(data, 0, 0));
    }

    @Test
    void write_InvalidOffset_ThrowsIndexOutOfBoundsException() {
        // GIVEN
        byte[] data = "12345".getBytes();
        int offset = -1;
        int len = 3;
        // WHEN / THEN
        assertThrows(IndexOutOfBoundsException.class, () -> syslogOutputStream.write(data, offset, len));
    }

    @Test
    void write_InvalidLength_ThrowsIndexOutOfBoundsException() {
        // GIVEN
        byte[] data = "12345".getBytes();
        int offset = 1;
        // exceeds array bounds (1 + 5 > 5)
        int len = data.length;
        // WHEN / THEN
        assertThrows(IndexOutOfBoundsException.class, () -> syslogOutputStream.write(data, offset, len));
    }

    @Test
    void write_NullArray_ThrowsNullPointerException() {
        // GIVEN
        byte[] data = null;
        int offset = 0;
        int len = 0;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> syslogOutputStream.write(data, offset, len));
    }

    /* --------------------------------------------------------------------- *
     * Valid write scenarios – parameterised from the JSON test cases.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideValidWriteCases")
    void write_ValidScenarios(byte[] byteArray, int offset, int len, byte[] expectedBuffer, String description) throws Exception {
        // WHEN
        syslogOutputStream.write(byteArray, offset, len);
        // THEN
        assertArrayEquals(expectedBuffer, getInternalBuffer(syslogOutputStream), () -> "Buffer mismatch: " + description);
    }

    /* --------------------------------------------------------------------- *
     * Sequential writes – ensure data is concatenated.
     * --------------------------------------------------------------------- */
    @Test
    void write_TwoSequentialWrites_ConcatenatesBuffer() throws Exception {
        // GIVEN
        byte[] first = { 100 };
        byte[] second = { 101 };
        // WHEN
        syslogOutputStream.write(first, 0, first.length);
        syslogOutputStream.write(second, 0, second.length);
        // THEN
        assertArrayEquals(new byte[] { 100, 101 }, getInternalBuffer(syslogOutputStream), "Two consecutive writes should concatenate data in the internal buffer");
    }

    /* --------------------------------------------------------------------- *
     * Invalid argument scenarios – parameterised from the JSON test cases.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideInvalidWriteCases")
    void write_InvalidScenarios(byte[] byteArray, int offset, int len, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> syslogOutputStream.write(byteArray, offset, len), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }
}
