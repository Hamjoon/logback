package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class EchoEncoder_encode_Test {

    /**
     * Instance under test.
     */
    private EchoEncoder<Object> encoder;

    /**
     * Helper class whose {@code toString()} deliberately throws a {@link RuntimeException}.
     */
    private static class ThrowingToString {

        @Override
        public String toString() {
            throw new RuntimeException("toString failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test to avoid state leakage.
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly necessary but keeps the pattern clear.
        encoder = null;
    }

    private static Stream<Arguments> provideBasicEncodeCases() {
        return Stream.of(// Encode method - basic types
        Arguments.of("Hello World", "Hello World"), // Encode method - empty string
        Arguments.of("", ""), // Encode method - string already containing line separator
        Arguments.of("Line1\nLine2", "Line1\nLine2"), // Encode method - Unicode characters
        Arguments.of("こんにちは世界", "こんにちは世界"), // Encode method - integer event
        Arguments.of(12345, "12345"), // Encode method - large string (10,000 'A's)
        Arguments.of("A".repeat(10_000), "A".repeat(10_000)));
    }

    @Test
    void encode_givenStringEvent_returnsBytesWithLineSeparator() {
        // GIVEN
        String event = "sample event";
        // WHEN
        byte[] result = encoder.encode(event);
        // THEN
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Encoded bytes should match the event string plus line separator");
    }

    @Test
    void encode_givenCustomObject_returnsBytesWithLineSeparator() {
        // GIVEN
        Object event = new Object() {

            @Override
            public String toString() {
                return "customObject";
            }
        };
        // WHEN
        byte[] result = encoder.encode(event);
        // THEN
        String expected = event.toString() + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Encoded bytes should reflect the custom object's toString() plus line separator");
    }

    @Test
    void encode_givenNullEvent_throwsNullPointerException() {
        // GIVEN
        Object event = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.encode(event), "Calling encode with a null event should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] event={0} → expected=\"{1}\"")
    @MethodSource("provideBasicEncodeCases")
    void encode_givenVariousEvents_returnsBytesWithLineSeparator(Object event, String expectedContent) {
        // WHEN
        byte[] result = encoder.encode(event);
        // THEN
        String expected = expectedContent + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, () -> "Encoded bytes should match the expected string plus line separator");
    }

    @Test
    void encode_givenNullEvent_returnsBytesWithLiteralNullAndLineSeparator() {
        // GIVEN
        Object event = null;
        // WHEN
        byte[] result = encoder.encode(event);
        // THEN
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Encoding a null event should produce the string \"null\" followed by the line separator");
    }

    @Test
    void encode_givenObjectWhoseToStringThrows_propagatesRuntimeException() {
        // GIVEN
        Object event = new ThrowingToString();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> encoder.encode(event), "If event.toString() throws, encode should propagate the exception");
        assertEquals("toString failure", thrown.getMessage(), "The propagated exception should retain the original message");
    }
}
