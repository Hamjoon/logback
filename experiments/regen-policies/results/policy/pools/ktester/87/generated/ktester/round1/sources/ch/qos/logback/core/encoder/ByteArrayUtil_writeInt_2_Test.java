package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_writeInt_2_Test {

    /**
     * Size of the int in bytes – used for sanity checks.
     */
    private static final int INT_BYTE_SIZE = 4;

    /**
     * Random generator with a fixed seed for reproducible tests.
     */
    private static Random random;

    /**
     * A fresh stream for each test case.
     */
    private ByteArrayOutputStream baos;

    @BeforeAll
    static void setupBeforeAll() {
        // deterministic random values for the “random” test
        random = new Random(18532235);
    }

    @BeforeEach
    void setupBeforeEach() {
        // a new, empty stream for every test method that uses the field
        baos = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing to clean up for ByteArrayOutputStream, but we reset the reference
        baos = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // no global resources to release
        random = null;
    }

    /**
     * Helper that writes an int to a fresh {@link ByteArrayOutputStream},
     * then checks that exactly four bytes were written and that they decode
     * back to the original integer using {@link ByteArrayUtil#readInt(byte[], int)}.
     *
     * @param value the integer to write and later read back
     */
    private void verifyWriteInt(int value) {
        // Use a brand‑new stream for each verification so that previous writes
        // do not affect the length check.
        ByteArrayOutputStream localBaos = new ByteArrayOutputStream();
        // write the int
        ByteArrayUtil.writeInt(localBaos, value);
        // obtain the underlying byte array
        byte[] bytes = localBaos.toByteArray();
        // the method must have written exactly four bytes
        assertEquals(INT_BYTE_SIZE, bytes.length, "ByteArrayOutputStream should contain exactly 4 bytes after writeInt");
        // read the int back using the package‑private readInt helper
        int readBack = ByteArrayUtil.readInt(bytes, 0);
        assertEquals(value, readBack, "The integer read back from the byte array must match the original value");
    }

    /**
     * Supplies the integer/value pairs required by {@link #writeIntProducesExpectedBytes}.
     *
     * The expected byte arrays are expressed in unsigned decimal notation
     * (e.g. 255 for 0xFF) to match the JSON expectations.
     */
    private static Stream<Arguments> provideIntegers() {
        return Stream.of(// basic values
        Arguments.of(0, new byte[] { 0, 0, 0, 0 }), Arguments.of(1, new byte[] { 0, 0, 0, 1 }), // negative one (two's complement)
        Arguments.of(-1, new byte[] { (byte) 255, (byte) 255, (byte) 255, (byte) 255 }), // max / min int
        Arguments.of(Integer.MAX_VALUE, new byte[] { 127, (byte) 255, (byte) 255, (byte) 255 }), Arguments.of(Integer.MIN_VALUE, new byte[] { (byte) 128, 0, 0, 0 }));
    }

    /**
     * Smoke‑test a handful of hand‑picked integer values.
     */
    @Test
    void smoke() {
        verifyWriteInt(0);
        verifyWriteInt(10);
        verifyWriteInt(Integer.MAX_VALUE);
        verifyWriteInt(Integer.MIN_VALUE);
    }

    /**
     * Verify the method against a large set of pseudo‑random integers.
     */
    @Test
    void random() {
        for (int i = 0; i < 100_000; i++) {
            int value = random.nextInt();
            verifyWriteInt(value);
        }
    }

    /**
     * Additional sanity check: writing two integers consecutively should
     * produce eight bytes and each segment must decode correctly.
     */
    @Test
    void consecutiveWrites() {
        int first = 0x11223344;
        int second = 0xAABBCCDD;
        ByteArrayUtil.writeInt(baos, first);
        ByteArrayUtil.writeInt(baos, second);
        byte[] bytes = baos.toByteArray();
        assertEquals(2 * INT_BYTE_SIZE, bytes.length, "Two consecutive writeInt calls should produce eight bytes");
        int readFirst = ByteArrayUtil.readInt(bytes, 0);
        int readSecond = ByteArrayUtil.readInt(bytes, INT_BYTE_SIZE);
        assertEquals(first, readFirst, "First written int must be read back correctly");
        assertEquals(second, readSecond, "Second written int must be read back correctly");
    }

    /**
     * Parameterized test that checks the exact byte representation for a
     * collection of diverse integer values (including edge cases).
     *
     * @param input    the integer to write
     * @param expected the expected 4‑byte big‑endian representation
     */
    @ParameterizedTest(name = "writeInt({0}) → {1}")
    @MethodSource("provideIntegers")
    void writeIntProducesExpectedBytes(int input, byte[] expected) {
        // Act
        ByteArrayUtil.writeInt(baos, input);
        byte[] actual = baos.toByteArray();
        // Assert
        assertArrayEquals(expected, actual, () -> "Byte representation mismatch for input " + input);
    }

    /**
     * Verifies that passing a {@code null} {@link ByteArrayOutputStream}
     * results in a {@link NullPointerException}.
     */
    @Test
    void writeIntNullStreamThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ByteArrayUtil.writeInt(null, 123), "writeInt should throw NPE when the stream argument is null");
    }

    /**
     * Ensures that {@code writeInt} appends to an existing stream without
     * overwriting previously written bytes.
     *
     * <p>The stream is pre‑populated with a single byte {@code 0xAA}. After
     * writing the integer {@code 0}, the resulting byte array must contain
     * the original byte followed by the four zero bytes.</p>
     */
    @Test
    void writeIntAppendsToExistingData() {
        // pre‑populate the stream with one byte (0xAA)
        ByteArrayOutputStream prefilled = new ByteArrayOutputStream();
        // write the initial byte
        prefilled.write(0xAA);
        // Act: write integer zero
        ByteArrayUtil.writeInt(prefilled, 0);
        // Expected: original byte + four zero bytes
        byte[] expected = new byte[] { (byte) 0xAA, 0, 0, 0, 0 };
        assertArrayEquals(expected, prefilled.toByteArray(), "writeInt should append four bytes preserving existing data");
    }
}
