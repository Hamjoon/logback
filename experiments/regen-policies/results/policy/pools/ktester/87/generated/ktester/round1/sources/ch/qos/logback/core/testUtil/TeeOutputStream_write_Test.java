package ch.qos.logback.core.testUtil;

import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class TeeOutputStream_write_Test {

    /**
     * Mocked PrintStream used for the “non‑null target” scenario.
     */
    @Mock
    PrintStream mockTarget;

    /**
     * Instance under test – created in {@link #setupBeforeEach()}.
     */
    TeeOutputStream tee;

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected by MockitoExtension; we just need a fresh instance.
        tee = new TeeOutputStream(mockTarget);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockTarget);
    }

    /**
     * Supplies arguments for {@link #write_SingleByte_WithNonNullTarget(int, byte[], byte[])}.
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>the input byte value</li>
     *   <li>the expected content of {@code baos}</li>
     *   <li>the expected content that would have been written to the target stream</li>
     * </ul>
     */
    private static Stream<Arguments> singleByteProvider() {
        return Stream.of(// Write a single ASCII character 'A' (65)
        Arguments.of(65, new byte[] { 65 }, new byte[] { 65 }), // Write the null byte (0)
        Arguments.of(0, new byte[] { 0 }, new byte[] { 0 }), // Write the maximum unsigned byte value (255). The cast to byte yields -1,
        // but the underlying stream works with the raw int value.
        Arguments.of(255, new byte[] { (byte) 255 }, new byte[] { (byte) 255 }));
    }

    @Test
    void write_ShouldForwardByteToTargetAndCollectIt() throws IOException {
        // GIVEN
        // 65
        int byteToWrite = 'A';
        // WHEN
        tee.write(byteToWrite);
        // THEN
        // 1. The internal ByteArrayOutputStream must contain the byte.
        byte[] collected = tee.baos.toByteArray();
        assertArrayEquals(new byte[] { (byte) byteToWrite }, collected, "ByteArrayOutputStream should contain the written byte");
        // 2. The mock PrintStream must have received exactly one write(int) call.
        verify(mockTarget, times(1)).write(byteToWrite);
        verifyNoMoreInteractions(mockTarget);
    }

    @Test
    void write_ShouldCollectByteWhenTargetIsNull() throws IOException {
        // GIVEN – a TeeOutputStream without a target PrintStream
        TeeOutputStream teeWithNullTarget = new TeeOutputStream(null);
        // 'B'
        int byteToWrite = 66;
        // WHEN
        teeWithNullTarget.write(byteToWrite);
        // THEN – internal buffer contains the byte
        assertArrayEquals(new byte[] { (byte) byteToWrite }, teeWithNullTarget.baos.toByteArray(), "ByteArrayOutputStream should contain the written byte even when target is null");
        // No interaction verification needed – the target is null.
    }

    @Test
    void write_ShouldAccumulateMultipleBytes() throws IOException {
        // GIVEN
        // 88, 89, 90
        int[] bytes = { 'X', 'Y', 'Z' };
        // WHEN
        for (int b : bytes) {
            tee.write(b);
        }
        // THEN
        // Build expected byte array directly – the previous stream‑based construction
        // caused a type‑inference problem.
        byte[] expectedBytes = new byte[] { (byte) bytes[0], (byte) bytes[1], (byte) bytes[2] };
        assertArrayEquals(expectedBytes, tee.baos.toByteArray(), "All written bytes must be accumulated in order");
        // Verify each byte was forwarded to the target PrintStream.
        for (int b : bytes) {
            verify(mockTarget, times(1)).write(b);
        }
        verifyNoMoreInteractions(mockTarget);
    }

    /**
     * Verifies that a single byte is written to both the internal buffer
     * and the wrapped {@link PrintStream}. The test is executed for several
     * representative byte values (ASCII, zero, and the maximum unsigned byte).
     */
    @ParameterizedTest(name = "[{index}] write({0}) → baos[{1}], target[{2}]")
    @MethodSource("singleByteProvider")
    void write_SingleByte_WithNonNullTarget(int byteToWrite, byte[] expectedBaos, byte[] expectedTarget) throws IOException {
        // WHEN
        tee.write(byteToWrite);
        // THEN – internal buffer contains the expected byte(s)
        assertArrayEquals(expectedBaos, tee.baos.toByteArray(), "ByteArrayOutputStream should contain the written byte");
        // THEN – mock PrintStream received exactly one write(int) with the same value
        verify(mockTarget, times(1)).write(byteToWrite);
        verifyNoMoreInteractions(mockTarget);
    }

    /**
     * Verifies that a sequence of bytes is accumulated in order in the internal
     * buffer and that each byte is forwarded to the wrapped {@link PrintStream}
     * in the same order.
     */
    @Test
    void write_MultipleBytes_WithNonNullTarget() throws IOException {
        // GIVEN – a series of bytes representing "abc"
        // 'a', 'b', 'c'
        int[] bytes = { 97, 98, 99 };
        // WHEN – write each byte sequentially
        for (int b : bytes) {
            tee.write(b);
        }
        // THEN – internal buffer must contain the exact sequence
        byte[] expectedBaos = new byte[] { (byte) 97, (byte) 98, (byte) 99 };
        assertArrayEquals(expectedBaos, tee.baos.toByteArray(), "ByteArrayOutputStream should accumulate all written bytes in order");
        // THEN – verify the mock PrintStream received the writes in the same order
        InOrder inOrder = inOrder(mockTarget);
        for (int b : bytes) {
            inOrder.verify(mockTarget, times(1)).write(b);
        }
        inOrder.verifyNoMoreInteractions();
    }
}
