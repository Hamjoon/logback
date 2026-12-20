package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class TeeOutputStream_write_Test {

    // -------------------------------------------------------------------------
    @Mock
    PrintStream // mocked target PrintStream
    mockPrintStream;

    // instance under test
    TeeOutputStream tee;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new TeeOutputStream for each test, supplying the mocked
        // PrintStream. The constructor allows a null argument, but here we
        // want to verify the forwarding behaviour.
        tee = new TeeOutputStream(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockPrintStream);
    }

    @Test
    void write_singleByte_forwardsToTargetAndBuffersIt() throws IOException {
        // GIVEN
        // 65
        int byteValue = 'A';
        // WHEN
        tee.write(byteValue);
        // THEN
        // Verify that the byte was written to the target PrintStream.
        verify(mockPrintStream, times(1)).write(byteValue);
        // Verify that the internal buffer contains exactly the written byte.
        assertEquals(1, tee.baos.size(), "Internal buffer should contain one byte");
        assertEquals((byte) byteValue, tee.baos.toByteArray()[0], "Buffered byte should match the written value");
    }

    @Test
    void write_singleByte_whenTargetIsNull_buffersOnly() throws IOException {
        // GIVEN
        TeeOutputStream teeWithNullTarget = new TeeOutputStream(null);
        // 90
        int byteValue = 'Z';
        // WHEN
        teeWithNullTarget.write(byteValue);
        // THEN
        // No interaction with a PrintStream because the target is null.
        // (No mock to verify – just ensure no exception is thrown.)
        assertEquals(1, teeWithNullTarget.baos.size(), "Internal buffer should contain one byte even when target is null");
        assertEquals((byte) byteValue, teeWithNullTarget.baos.toByteArray()[0], "Buffered byte should match the written value");
    }

    @ParameterizedTest(name = "[{index}] null target, write({0})")
    @CsvSource({ // normal positive byte
    "65, 65", // negative int should become 0xFF (255)
    "-1, 255", // zero
    "0, 0" })
    void write_nullTargetBuffersOnly(int input, int expectedByte) throws IOException {
        // GIVEN a TeeOutputStream with a null target
        TeeOutputStream teeWithNullTarget = new TeeOutputStream(null);
        // WHEN we write the supplied int value
        teeWithNullTarget.write(input);
        // THEN the internal ByteArrayOutputStream must contain exactly one byte
        assertEquals(1, teeWithNullTarget.baos.size(), "Internal buffer should contain exactly one byte");
        assertEquals((byte) expectedByte, teeWithNullTarget.baos.toByteArray()[0], "Buffered byte must match the expected masked value");
        // AND no interaction with a PrintStream should have happened (nothing to verify)
    }

    @ParameterizedTest(name = "[{index}] non‑null target, write({0})")
    @CsvSource({ "65, 65", "-1, 255", "0, 0" })
    void write_nonNullTargetForwardsAndBuffers(int input, int expectedByte) throws IOException {
        // GIVEN the default tee instance (created in @BeforeEach) which forwards to mockPrintStream
        // WHEN we write the supplied int value
        tee.write(input);
        // THEN the mock PrintStream must have been invoked exactly once with the original int
        verify(mockPrintStream, times(1)).write(input);
        // AND the internal buffer must contain the low‑order byte of the int
        assertEquals(1, tee.baos.size(), "Internal buffer should contain exactly one byte");
        assertEquals((byte) expectedByte, tee.baos.toByteArray()[0], "Buffered byte must match the expected masked value");
    }

    @Test
    void write_propagatesIOExceptionFromTarget() throws IOException {
        // GIVEN a mock PrintStream that throws IOException on write
        doThrow(new IOException("simulated failure")).when(mockPrintStream).write(anyInt());
        // WHEN we invoke write, THEN the IOException must be propagated
        IOException thrown = assertThrows(IOException.class, () -> tee.write(65), "Expected write(int) to propagate IOException from target PrintStream");
        assertEquals("simulated failure", thrown.getMessage(), "Exception message should be preserved");
    }
}
