package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class EchoEncoder_encode_Test {

    private EchoEncoder<String> encoder;

    /**
     * Simple class with a custom {@code toString()} implementation.
     */
    static class CustomObject {

        @Override
        public String toString() {
            return "CustomObject";
        }
    }

    /**
     * {@code toString()} deliberately returns {@code null} to test Java's
     * string‑concatenation behaviour (null becomes the literal "null").
     */
    static class NullToString {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * {@code toString()} throws a {@link RuntimeException}. The encoder should
     * not catch it; the exception must bubble up.
     */
    static class ExceptionThrowingToString {

        @Override
        public String toString() {
            throw new RuntimeException("toString failure");
        }
    }

    /**
     * {@code toString()} throws an {@link AssertionError} (a subclass of
     * {@link Error}). The encoder must let it propagate unchanged.
     */
    static class ErrorThrowingToString {

        @Override
        public String toString() {
            throw new AssertionError("toString error");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test.
        encoder = new EchoEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        encoder = null;
    }

    private static Stream<Arguments> provideEncodeScenarios() {
        // 1000 'a' characters
        String longString = "a".repeat(1000);
        return Stream.of(// normal String
        arguments("hello", "hello" + CoreConstants.LINE_SEPARATOR), // null event (Java concatenates "null")
        arguments(null, "null" + CoreConstants.LINE_SEPARATOR), // Integer – uses toString()
        arguments(Integer.valueOf(123), "123" + CoreConstants.LINE_SEPARATOR), // Custom object with overridden toString()
        arguments(new CustomObject(), "CustomObject" + CoreConstants.LINE_SEPARATOR), // Empty string – only line separator follows
        arguments("", CoreConstants.LINE_SEPARATOR), // StringBuilder (CharSequence) – toString() is used
        arguments(new StringBuilder("sb"), "sb" + CoreConstants.LINE_SEPARATOR), // Boolean true (autoboxed)
        arguments(Boolean.TRUE, "true" + CoreConstants.LINE_SEPARATOR), // Object whose toString() returns null – concatenation yields "null"
        arguments(new NullToString(), "null" + CoreConstants.LINE_SEPARATOR), // String containing its own newline – should be preserved
        arguments("line1\nline2", "line1\nline2" + CoreConstants.LINE_SEPARATOR), // Very long string (1000 'a's)
        arguments(longString, longString + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    void encode_AppendsLineSeparator_ToStringRepresentation() {
        // given
        String event = "sample event";
        // when
        byte[] result = encoder.encode(event);
        // then
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "Encoded bytes should contain the event string followed by the line separator");
    }

    @Test
    void encode_NullEvent_EncodesStringLiteralNull() {
        // given
        // passing a null reference
        String event = null;
        // when
        byte[] result = encoder.encode(event);
        // then
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), result, "When the event is null, the string \"null\" plus line separator should be encoded");
    }

//     @ParameterizedTest(name = "{index}: encode({0}) → expected \"{1}\"")
//     @MethodSource("provideEncodeScenarios")
//     void encode_VariousInputs_ReturnsExpectedBytes(Object event, String expectedString) {
//         // when
//         byte[] result = encoder.encode(event);
//         // then
//         byte[] expectedBytes = expectedString.getBytes(StandardCharsets.UTF_8);
//         assertArrayEquals(expectedBytes, result, () -> "Encoding of [" + event + "] did not match expected bytes");
//     }

//     @Test
//     void encode_ObjectWithRuntimeExceptionToString_PropagatesRuntimeException() {
//         // given
//         ExceptionThrowingToString event = new ExceptionThrowingToString();
//         // when / then
//         assertThrows(RuntimeException.class, () -> encoder.encode(event), "RuntimeException thrown by toString() should propagate unchanged");
//     }

//     @Test
//     void encode_ObjectWithErrorToString_PropagatesAssertionError() {
//         // given
//         ErrorThrowingToString event = new ErrorThrowingToString();
//         // when / then
//         assertThrows(AssertionError.class, () -> encoder.encode(event), "AssertionError thrown by toString() should propagate unchanged");
//     }
}