package ch.qos.logback.core.testUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link TeeOutputStream#write(int)} and related behaviour.
 */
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
        return Stream.of(
                Arguments.of(65, 65),          // normal positive byte
                Arguments.of(257, 1),          // 256 wraps to 0, low order is 1
                Arguments.of(-1, 255),         // -1 -> 0xFF
                Arguments.of(0, 0),            // zero
                Arguments.of(256, 0),          // 256 -> 0
                Arguments.of(Integer.MAX_VALUE, 255),
                Arguments.of(Integer.MIN_VALUE, 0)
        );
    }

    private static Stream<Arguments> nonNullTargetWriteProvider() {
        return Stream.of(
                Arguments.of(66, 66),          // normal positive byte
                Arguments.of(511, 255),        // 511 -> low order 0xFF
                Arguments.of(-128, 128),       // -128 -> 0x80 (128)
                Arguments.of(0, 0),            // zero
                Arguments.of(256, 0),          // 256 -> 0
                Arguments.of(Integer.MAX_VALUE, 255),
                Arguments.of(Integer.MIN_VALUE, 0)
        );
    }

    @Test
    void write_AppendsByteToInternalBuffer_andForwardsToTarget_whenTargetIsNotNull() throws IOException {
        int byteToWrite = 'X';
        teeWithTarget.write(byteToWrite);

        byte[] internal = teeWithTarget.baos.toByteArray();
        assertEquals(1, internal.length, "internal buffer should contain exactly one byte");
        assertEquals(byteToWrite, internal[0] & 0xFF, "internal buffer should contain the written byte");

        verify(mockTarget, times(1)).write(byteToWrite);
    }

    @Test
    void write_AppendsByteToInternalBuffer_andDoesNotForward_whenTargetIsNull() throws IOException {
        int byteToWrite = 'Y';
        teeWithoutTarget.write(byteToWrite);

        byte[] internal = teeWithoutTarget.baos.toByteArray();
        assertEquals(1, internal.length, "internal buffer should contain exactly one byte");
        assertEquals(byteToWrite, internal[0] & 0xFF, "internal buffer should contain the written byte");
        // No target, so nothing to verify on a mock.
    }

    @Test
    void write_MultipleCalls_AccumulatesAllBytes() throws IOException {
        String text = "Hello, Tee!";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        for (byte b : bytes) {
            teeWithTarget.write(b);
        }

        assertArrayEquals(bytes, teeWithTarget.baos.toByteArray(),
                "all written bytes must be accumulated in the internal buffer");

        for (byte b : bytes) {
            verify(mockTarget, times(1)).write(b & 0xFF);
        }
    }

    @Test
    void toString_ReturnsCollectedDataAsString() throws IOException {
        String expected = "logback";
        byte[] bytes = expected.getBytes(StandardCharsets.UTF_8);
        for (byte b : bytes) {
            teeWithTarget.write(b);
        }

        String actual = teeWithTarget.toString();
        assertEquals(expected, actual, "toString() should return the concatenated characters written");
    }

    @ParameterizedTest(name = "[{index}] write({0}) → baos[{1}] (null target)")
    @MethodSource("nullTargetWriteProvider")
    void write_NullTarget_AppendsLowOrderByte(int input, int expectedByte) throws IOException {
        teeWithoutTarget.write(input);

        byte[] internal = teeWithoutTarget.baos.toByteArray();
        assertEquals(1, internal.length, "internal buffer should contain exactly one byte");
        assertEquals(expectedByte & 0xFF, internal[0] & 0xFF,
                () -> "expected low‑order byte " + (expectedByte & 0xFF));

        verifyNoInteractions(mockTarget);
    }

    @ParameterizedTest(name = "[{index}] write({0}) → baos[{1}] & target[{1}]")
    @MethodSource("nonNullTargetWriteProvider")
    void write_NonNullTarget_AppendsAndForwards(int input, int expectedByte) throws IOException {
        teeWithTarget.write(input);

        byte[] internal = teeWithTarget.baos.toByteArray();
        assertEquals(1, internal.length, "internal buffer should contain exactly one byte");
        assertEquals(expectedByte & 0xFF, internal[0] & 0xFF,
                () -> "expected low‑order byte " + (expectedByte & 0xFF));

        verify(mockTarget, times(1)).write(expectedByte & 0xFF);
    }

    @Test
    void write_SequentialMixedValues_NonNullTarget() throws IOException {
        int[] inputs = {255, 0, 127, -1};
        byte[] expected = {(byte) 255, 0, 127, (byte) 255};

        for (int b : inputs) {
            teeWithTarget.write(b);
        }

        assertArrayEquals(expected, teeWithTarget.baos.toByteArray(),
                "internal buffer should contain the sequence of low‑order bytes");

        for (int exp : expected) {
            verify(mockTarget, times(1)).write(exp & 0xFF);
        }
        verifyNoMoreInteractions(mockTarget);
    }

    @Test
    void write_SequentialMixedValues_NullTarget() throws IOException {
        int[] inputs = {255, 0, 127, -1};
        byte[] expected = {(byte) 255, 0, 127, (byte) 255};

        for (int b : inputs) {
            teeWithoutTarget.write(b);
        }

        assertArrayEquals(expected, teeWithoutTarget.baos.toByteArray(),
                "internal buffer should contain the sequence of low‑order bytes");
        verifyNoInteractions(mockTarget);
    }

    @Test
    void write_AfterClosingTargetPrintStream_ByteRecordedInternally() throws IOException {
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        PrintStream realPs = new PrintStream(realOut);
        realPs.close();

        TeeOutputStream tee = new TeeOutputStream(realPs);
        tee.write(100);

        byte[] internal = tee.baos.toByteArray();
        assertEquals(1, internal.length);
        assertEquals(100, internal[0] & 0xFF);
        // No exception is expected.
    }

    @Test
    void write_WhenTargetPrintStreamThrowsIOException_PropagatesException() {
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
        IOException ex = assertThrows(IOException.class,
                () -> tee.write(123),
                "write should propagate IOException from the target PrintStream");
        assertEquals("forced exception for testing", ex.getMessage());
    }
}