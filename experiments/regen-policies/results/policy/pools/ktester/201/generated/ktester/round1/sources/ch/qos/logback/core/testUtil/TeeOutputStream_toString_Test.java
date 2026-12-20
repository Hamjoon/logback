package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.PrintStream;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TeeOutputStream_toString_Test {

    /**
     * The stream under test.
     */
    private TeeOutputStream teeOutputStream;

    /**
     * Mocked target PrintStream – the constructor argument of {@link TeeOutputStream}.
     */
    @Mock
    private PrintStream mockTargetPrintStream;

    /**
     * Functional interface allowing a lambda that throws {@link IOException}.
     */
    @FunctionalInterface
    private interface ThrowingConsumer<T> {

        void accept(T t) throws IOException;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked PrintStream.
        teeOutputStream = new TeeOutputStream(mockTargetPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock so that interactions from one test do not affect another.
        clearInvocations(mockTargetPrintStream);
    }

    /**
     * Supplies the different write‑scenarios for {@link #toString_variousScenarios}.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>expected string after the write operation</li>
     *   <li>a {@link ThrowingConsumer} that performs the write on the supplied {@link TeeOutputStream}</li>
     *   <li>a description (used as the test name)</li>
     *   <li>a flag indicating whether {@code toString()} should be called twice</li>
     * </ul>
     */
    private static Stream<Arguments> toStringScenarios() {
        return Stream.of(// 1. write byte array "Hello"
        Arguments.of("Hello", (ThrowingConsumer<TeeOutputStream>) s -> s.write("Hello".getBytes()), "write(byte[]) – simple ASCII string", false), // 2. write each character of "World" using write(int)
        Arguments.of("World", (ThrowingConsumer<TeeOutputStream>) s -> {
            for (char c : "World".toCharArray()) {
                s.write((int) c);
            }
        }, "write(int) – characters written individually", false), // 3. write byte array containing newline and tab characters
        Arguments.of("Line1\nLine2\tTabbed", (ThrowingConsumer<TeeOutputStream>) s -> s.write("Line1\nLine2\tTabbed".getBytes()), "write(byte[]) – control characters (\\n, \\t)", false), // 4. call toString() twice after writing "Repeated"
        Arguments.of("Repeated", (ThrowingConsumer<TeeOutputStream>) s -> s.write("Repeated".getBytes()), "toString() called twice – state must remain unchanged", true), // 5. write bytes for 'A', null byte (0), and 'B' using write(int)
        Arguments.of("A\u0000B", (ThrowingConsumer<TeeOutputStream>) s -> {
            s.write((int) 'A');
            s.write(0);
            s.write((int) 'B');
        }, // null byte
        "write(int) – includes a null byte in the middle", false), // 6. large data: 10,000 repetitions of \"LargeData\"
        Arguments.of("LargeData".repeat(10_000), (ThrowingConsumer<TeeOutputStream>) s -> {
            byte[] chunk = "LargeData".getBytes();
            for (int i = 0; i < 10_000; i++) {
                s.write(chunk);
            }
        }, "write(byte[]) – large volume (10,000 repetitions)", false));
    }

    @Test
    void toString_returnsEmptyString_whenNoDataWritten() {
        // GIVEN – a fresh TeeOutputStream (setup in @BeforeEach)
        // WHEN
        String result = teeOutputStream.toString();
        // THEN
        assertEquals("", result, "toString() should return an empty string when nothing has been written");
    }

    @Test
    void toString_returnsWrittenData() throws IOException {
        // GIVEN
        String expected = "Hello, Logback!";
        // Write each character as a byte to the stream.
        for (char c : expected.toCharArray()) {
            teeOutputStream.write((int) c);
        }
        // WHEN
        String actual = teeOutputStream.toString();
        // THEN
        assertEquals(expected, actual, "toString() should return the concatenated characters that were written to the stream");
    }

    @Test
    void toString_collectsDataEvenWhenTargetPrintStreamIsNull() throws IOException {
        // GIVEN – recreate the stream with a null target (allowed by the constructor)
        teeOutputStream = new TeeOutputStream(null);
        String expected = "NullTarget";
        for (char c : expected.toCharArray()) {
            teeOutputStream.write((int) c);
        }
        // WHEN
        String actual = teeOutputStream.toString();
        // THEN
        assertEquals(expected, actual, "toString() must work even if the target PrintStream supplied to the constructor is null");
    }

    @Test
    void write_forwardsDataToTargetPrintStream() throws IOException {
        // GIVEN
        String payload = "Forward";
        // The mock PrintStream should receive the same bytes that are written.
        // We'll verify interaction after the write calls.
        // WHEN
        for (char c : payload.toCharArray()) {
            teeOutputStream.write((int) c);
        }
        // THEN – verify that each byte was printed to the target PrintStream.
        // PrintStream#print(char) is overloaded; the implementation of TeeOutputStream
        // typically calls PrintStream#print(char) or write(int). We verify a generic
        // interaction using anyInt().
        verify(mockTargetPrintStream, atLeastOnce()).write(anyInt());
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("toStringScenarios")
    void toString_variousScenarios(String expected, ThrowingConsumer<TeeOutputStream> writer, String description, boolean callToStringTwice) throws IOException {
        // GIVEN – the writer lambda populates the stream
        writer.accept(teeOutputStream);
        // WHEN – first call to toString()
        String first = teeOutputStream.toString();
        // THEN – verify the content matches the expectation
        assertEquals(expected, first, description + " – first toString()");
        // OPTIONAL – second call to ensure idempotence when required
        if (callToStringTwice) {
            String second = teeOutputStream.toString();
            assertEquals(expected, second, description + " – second toString() (should be identical)");
        }
    }
}
