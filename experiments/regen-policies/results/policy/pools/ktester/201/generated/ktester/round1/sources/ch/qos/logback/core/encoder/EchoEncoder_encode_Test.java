package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EchoEncoder_encode_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private EchoEncoder<Object> encoder;

    /**
     * Simple custom class whose {@code toString()} returns a constant string.
     */
    private static final class MyObj {

        @Override
        public String toString() {
            return "MyObj";
        }
    }

    /**
     * Wrapper that throws a supplied {@link Throwable} when {@code toString()}
     * is invoked. Used to verify exception propagation.
     */
    private static final class ThrowingToString {

        private final Throwable toThrow;

        ThrowingToString(Throwable toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public String toString() {
            // The cast is safe because we only use this in tests that expect the
            // exact same throwable type to be thrown.
            if (toThrow instanceof RuntimeException) {
                throw (RuntimeException) toThrow;
            } else if (toThrow instanceof Error) {
                throw (Error) toThrow;
            } else {
                // Wrap checked exceptions in a RuntimeException to satisfy the signature.
                throw new RuntimeException(toThrow);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // EchoEncoder has a no‑arg constructor (inherited from EncoderBase),
        // so we can instantiate it directly.
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        encoder = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// normal non‑empty String
        Arguments.of("test", "test"), // empty String (only line separator should be present)
        Arguments.of("", ""), // null reference – concatenation yields the literal "null"
        Arguments.of(null, "null"), // Integer – toString() yields "123"
        Arguments.of(123, "123"), // String already containing line‑break characters
        Arguments.of("line1\r\nline2", "line1\r\nline2"));
    }

    private static Stream<Arguments> nonStringObjectsProvider() {
        return Stream.of(// Boolean true
        Arguments.of(Boolean.TRUE, "true"), // Double 0.0
        Arguments.of(0.0d, "0.0"), // Custom object with overridden toString()
        Arguments.of(new MyObj(), "MyObj"), // List<Integer>
        Arguments.of(Arrays.asList(1, 2, 3), "[1, 2, 3]"));
    }

    private static Stream<Arguments> unicodeAndSpecialProvider() {
        return Stream.of(// Emoji
        Arguments.of("😀", "😀"), // Accented characters
        Arguments.of("café", "café"), // Control characters (NULL and Unit Separator)
        Arguments.of("\u0000\u001F", "\u0000\u001F"));
    }

    /**
     * Generates a very large string (10 000 characters) consisting of repeated
     * 'a' characters. The exact size is not critical – the goal is to ensure that
     * the encoder can handle large payloads without throwing.
     */
    private static String generateLargeString() {
        char[] chars = new char[10_000];
        Arrays.fill(chars, 'a');
        return new String(chars);
    }

    private static Stream<Arguments> exceptionScenariosProvider() {
        return Stream.of(Arguments.of(new ThrowingToString(new NullPointerException("toString NPE")), NullPointerException.class), Arguments.of(new ThrowingToString(new IllegalArgumentException("invalid")), IllegalArgumentException.class), Arguments.of(new ThrowingToString(new RuntimeException("runtime")), RuntimeException.class), Arguments.of(new ThrowingToString(new AssertionError("error")), // using AssertionError as a generic Error example
        AssertionError.class));
    }

    @Test
    void encode_givenStringEvent_returnsBytesWithLineSeparator() {
        // given
        String event = "sample message";
        // when
        byte[] result = encoder.encode(event);
        // then
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Encoded bytes should match the event string followed by a line separator");
    }

    @Test
    void encode_givenIntegerEvent_returnsBytesWithLineSeparator() {
        // given
        // Integer.toString() yields "42"
        Integer event = 42;
        // when
        byte[] result = encoder.encode(event);
        // then
        String expected = event.toString() + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Encoded bytes should reflect the integer's string representation plus line separator");
    }

    @Test
    void encode_givenNullEvent_encodesStringNull() {
        // given
        // "null" string will be produced by concatenation
        Object event = null;
        // when
        byte[] result = encoder.encode(event);
        // then
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Null event should be encoded as the literal \"null\" followed by a line separator");
    }

    @ParameterizedTest(name = "[basic] event={0}")
    @MethodSource("basicFunctionalityProvider")
    void encode_basicFunctionality(Object event, String expectedContent) {
        // when
        byte[] result = encoder.encode(event);
        // then
        String expected = expectedContent + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, () -> "Encoded bytes for event [" + event + "] did not match expectation");
    }

    @ParameterizedTest(name = "[non‑String] event={0}")
    @MethodSource("nonStringObjectsProvider")
    void encode_nonStringObjects(Object event, String expectedContent) {
        // when
        byte[] result = encoder.encode(event);
        // then
        String expected = expectedContent + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, () -> "Encoded bytes for non‑String event [" + event + "] did not match expectation");
    }

    @ParameterizedTest(name = "[unicode] event={0}")
    @MethodSource("unicodeAndSpecialProvider")
    void encode_unicodeAndSpecialCharacters(String event, String expectedContent) {
        // when
        byte[] result = encoder.encode(event);
        // then
        String expected = expectedContent + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, () -> "Encoded bytes for Unicode/special event did not match expectation");
    }

    @Test
    void encode_largeInput_doesNotThrowAndProducesCorrectBytes() {
        // given
        String largeEvent = generateLargeString();
        // when
        byte[] result = encoder.encode(largeEvent);
        // then
        String expected = largeEvent + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Encoded bytes for a large input should match the input plus a line separator");
    }

    @ParameterizedTest(name = "[exception] expects {1}")
    @MethodSource("exceptionScenariosProvider")
    void encode_exceptionPropagation(Object event, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> encoder.encode(event), () -> "Expected encode() to propagate " + expectedException.getSimpleName());
    }
}