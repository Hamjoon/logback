package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TeeOutputStream_write_Test {

    /**
     * The instance under test when a real {@link PrintStream} is supplied.
     */
    private TeeOutputStream teeWithTarget;

    /**
     * The instance under test when the target {@link PrintStream} is {@code null}.
     */
    private TeeOutputStream teeWithoutTarget;

    /**
     * Mocked {@link PrintStream} that receives the bytes written by the stream.
     */
    @Mock
    private PrintStream mockTarget;

    @BeforeEach
    void setupBeforeEach() {
        // Create two instances: one with a mocked target and one with a null target.
        teeWithTarget = new TeeOutputStream(mockTarget);
        teeWithoutTarget = new TeeOutputStream(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockTarget);
    }

    private static Stream<Arguments> nullTargetWriteProvider() {
        return Stream.of(// normal positive byte
        // larger than one byte – low order is 1
        Arguments.of(65, 65), // negative – low order is 0xFF (255)
        Arguments.of(257, 1), // zero
        Arguments.of(-1, 255), // 256 wraps to 0
        Arguments.of(0, 0), // Integer.MAX_VALUE → 0xFF
        Arguments.of(256, 0), // Integer.MIN_VALUE → 0x00
        Arguments.of(Integer.MAX_VALUE, 255), Arguments.of(Integer.MIN_VALUE, 0));
    }

    private static Stream<Arguments> nonNullTargetWriteProvider() {
        return Stream.of(// normal positive byte
        // 511 → low order 0xFF (255)
        Arguments.of(66, 66), // negative value –0x80 → 0x80 (128)
        Arguments.of(511, 255), // zero
        Arguments.of(-128, 128), // 256 → 0
        Arguments.of(0, 0), // Integer.MAX_VALUE → 0xFF
        Arguments.of(256, 0), // Integer.MIN_VALUE → 0x00
        Arguments.of(Integer.MAX_VALUE, 255), Arguments.of(Integer.MIN_VALUE, 0));
    }

    @Test
    void write_AppendsByteToInternalBuffer_andForwardsToTarget_whenTargetIsNotNull() throws IOException {
        // given
        int byteToWrite = 'X';
        // when
        teeWithTarget.write(byteToWrite);
        // then
        // the internal ByteArrayOutputStream must contain the written byte
        byte[] internal = teeWithTarget.baos.toByteArray();
        assertEquals(1, internal.length, "internal buffer should contain exactly one byte");
        assertEquals(byteToWrite, internal[0] & 0xFF, "internal buffer should contain the written byte");
        // the mocked PrintStream must receive the same byte
        verify(mockTarget, times(1)).write(byteToWrite);
    }

    @Test
    void write_AppendsByteToInternalBuffer_andDoesNotForward_whenTargetIsNull() throws IOException {
        // given
        int byteToWrite = 'Y';
        // when
        teeWithoutTarget.write(byteToWrite);
        // then
        byte[] internal = teeWithoutTarget.baos.toByteArray();
        assertEquals(1, internal.length, "internal buffer should contain exactly one byte");
        assertEquals(byteToWrite, internal[0] & 0xFF, "internal buffer should contain the written byte");
        // No target, so nothing to verify on a mock.
    }

    @Test
    void write_MultipleCalls_AccumulatesAllBytes() throws IOException {
        // given
        String text = "Hello, Tee!";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        // when
        for (byte b : bytes) {
            teeWithTarget.write(b);
        }
        // then
        assertArrayEquals(bytes, teeWithTarget.baos.toByteArray(), "all written bytes must be accumulated in the internal buffer");
        // Verify that each byte was forwarded to the target PrintStream.
        for (byte b : bytes) {
            verify(mockTarget, times(1)).write(b & 0xFF);
        }
    }

    @Test
    void toString_ReturnsCollectedDataAsString() throws IOException {
        // given
        String expected = "logback";
        byte[] bytes = expected.getBytes(StandardCharsets.UTF_8);
        for (byte b : bytes) {
            teeWithTarget.write(b);
        }
        // when
        String actual = teeWithTarget.toString();
        // then
        assertEquals(expected, actual, "toString() should return the concatenated characters written");
    }

    /**
     * Verifies that when the target {@link PrintStream} is {@code null},
     * the low‑order byte of the supplied {@code int} is stored in the internal
     * {@link ByteArrayOutputStream} and no interaction with a {@link PrintStream}
     * occurs.
     */
    @ParameterizedTest(name = "[{index}] write({0}) → baos[{1}] (null target)")
    @MethodSource("nullTargetWriteProvider")
    void write_NullTarget_AppendsLowOrderByte(int input, int expectedByte) throws IOException {
        // when
        teeWithoutTarget.write(input);
        // then – internal buffer contains exactly the expected low‑order byte
        byte[] internal = teeWithoutTarget.baos.toByteArray();
        assertEquals(1, internal.length, "internal buffer should contain exactly one byte");
        assertEquals(expectedByte & 0xFF, internal[0] & 0xFF, () -> "expected low‑order byte " + (expectedByte & 0xFF));
        // and – no write on a PrintStream (nothing to verify on a mock)
        verifyNoInteractions(mockTarget);
    }

    /**
     * When a non‑null {@link PrintStream} is supplied, the method must write
     * the low‑order byte to both the internal buffer and the target.
     */
    @ParameterizedTest(name = "[{index}] write({0}) → baos[{1}] & target[{1}]")
    @MethodSource("nonNullTargetWriteProvider")
    void write_NonNullTarget_AppendsAndForwards(int input, int expectedByte) throws IOException {
        // when
        teeWithTarget.write(input);
        // then – internal buffer
        byte[] internal = teeWithTarget.baos.toByteArray();
        assertEquals(1, internal.length, "internal buffer should contain exactly one byte");
        assertEquals(expectedByte & 0xFF, internal[0] & 0xFF, () -> "expected low‑order byte " + (expectedByte & 0xFF));
        // and – the mocked PrintStream received the same low‑order byte
        verify(mockTarget, times(1)).write(expectedByte & 0xFF);
    }

    @Test
    void write_SequentialMixedValues_NonNullTarget() throws IOException {
        // given – a sequence of ints covering various edge cases
        int[] inputs = { 255, 0, 127, -1 };
        byte[] expected = { (byte) 255, 0, 127, (byte) 255 };
        // when – write them one by one
        for (int b : inputs) {
            teeWithTarget.write(b);
        }
        // then – internal buffer must contain the low‑order bytes in order
        assertArrayEquals(expected, teeWithTarget.baos.toByteArray(), "internal buffer should contain the sequence of low‑order bytes");
        // and – the mocked PrintStream must have received each byte exactly once
        for (int exp : expected) {
            verify(mockTarget, times(1)).write(exp & 0xFF);
        }
        // no extra interactions
        verifyNoMoreInteractions(mockTarget);
    }

    @Test
    void write_SequentialMixedValues_NullTarget() throws IOException {
        int[] inputs = { 255, 0, 127, -1 };
        byte[] expected = { (byte) 255, 0, 127, (byte) 255 };
        for (int b : inputs) {
            teeWithoutTarget.write(b);
        }
        assertArrayEquals(expected, teeWithoutTarget.baos.toByteArray(), "internal buffer should contain the sequence of low‑order bytes");
        verifyNoInteractions(mockTarget);
    }

    @Test
    void write_AfterClosingTargetPrintStream_ByteRecordedInternally() throws IOException {
        // Create a real PrintStream that we can close.
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        PrintStream realPs = new PrintStream(realOut);
        // Close it before using it.
        realPs.close();
        // Construct TeeOutputStream with the closed PrintStream.
        TeeOutputStream tee = new TeeOutputStream(realPs);
        // when – write a byte; the closed PrintStream should silently ignore it.
        tee.write(100);
        // then – internal buffer still receives the byte.
        byte[] internal = tee.baos.toByteArray();
        assertEquals(1, internal.length);
        assertEquals(100, internal[0] & 0xFF);
        // The closed PrintStream does not throw, and we cannot verify interaction
        // because it is a real object, not a mock. The test passes if no exception.
    }

    @Test
    void write_WhenTargetPrintStreamThrowsIOException_PropagatesException() {
        // Custom PrintStream that throws IOException for the value 123.
        PrintStream throwingPs = new PrintStream(new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                if (b == 123) {
                    throw new IOException("forced exception for testing");
                }
                // otherwise ignore
            }
        });
        TeeOutputStream tee = new TeeOutputStream(throwingPs);
        // when/then – IOException must be propagated.
        IOException ex = assertThrows(IOException.class, () -> tee.write(123), "write should propagate IOException from the target PrintStream");
        assertEquals("forced exception for testing", ex.getMessage());
    }
}
