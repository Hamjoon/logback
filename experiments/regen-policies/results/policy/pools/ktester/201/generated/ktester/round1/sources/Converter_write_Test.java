package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_write_Test {

    private TestConverter converter;

    private DefaultTestConverter defaultConverter;

    /**
     * Simple concrete subclass used only for testing.
     */
    private static class TestConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return (event == null) ? "null-event" : event.toString();
        }
    }

    /**
     * Default test converter: returns {@code event.toString()} or a constant for {@code null}.
     */
    private static class DefaultTestConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return (event == null) ? "null-event" : event.toString();
        }
    }

    /**
     * Converter that returns the literal string "null" when the event is {@code null}.
     */
    private static class NullLiteralConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return (event == null) ? "null" : event.toString();
        }
    }

    /**
     * Converter that deliberately throws an exception for a specific event value.
     */
    private static class ThrowingConverter extends Converter<Object> {

        private final Class<? extends RuntimeException> exceptionClass;

        private final String triggerValue;

        ThrowingConverter(Class<? extends RuntimeException> exceptionClass, String triggerValue) {
            this.exceptionClass = exceptionClass;
            this.triggerValue = triggerValue;
        }

        @Override
        public String convert(Object event) {
            if (event != null && triggerValue.equals(event.toString())) {
                try {
                    // Throw the configured exception.
                    throw exceptionClass.getDeclaredConstructor(String.class).newInstance("Triggered for event: " + triggerValue);
                } catch (ReflectiveOperationException e) {
                    // Wrap reflection problems in a RuntimeException – they are not part of the test scenario.
                    throw new RuntimeException(e);
                }
            }
            return event == null ? "null-event" : event.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to avoid state leakage.
        converter = new TestConverter();
        defaultConverter = new DefaultTestConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Supplies arguments for {@link #testWriteNormalConversion}.
     */
    static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// A simple concrete Converter returns the event string unchanged.
        Arguments.of("Simple event conversion", "", "event1", "event1", new DefaultTestConverter()), // Append to existing buffer.
        Arguments.of("Append to existing buffer", "prefix-", "suffix", "prefix-suffix", new DefaultTestConverter()), // When the event is null, the converter returns the literal "null".
        Arguments.of("Null event returns literal \"null\"", "", null, "null", new NullLiteralConverter()), // Empty string conversion should leave the buffer unchanged.
        Arguments.of("Empty string conversion", "", "", "", new DefaultTestConverter()));
    }

    @Test
    @DisplayName("write appends the converted value to the StringBuilder")
    void testWriteAppendsConvertedValue() {
        // given
        StringBuilder sb = new StringBuilder();
        Object event = "sample-event";
        // when
        defaultConverter.write(sb, event);
        // then
        assertEquals("sample-event", sb.toString(), "The StringBuilder should contain exactly the string returned by convert()");
    }

    @Test
    @DisplayName("write correctly handles a null event")
    void testWriteWithNullEvent() {
        // given
        StringBuilder sb = new StringBuilder();
        Object event = null;
        // when
        defaultConverter.write(sb, event);
        // then
        assertEquals("null-event", sb.toString(), "When the event is null, the converter should append the constant \"null-event\"");
    }

    @Test
    @DisplayName("write does not modify existing content of the StringBuilder")
    void testWritePreservesExistingContent() {
        // given
        StringBuilder sb = new StringBuilder("prefix-");
        // Integer will be converted via toString()
        Object event = 12345;
        // when
        defaultConverter.write(sb, event);
        // then
        assertEquals("prefix-12345", sb.toString(), "Existing content should remain and the converted value should be appended");
    }

    /**
     * Verifies that {@code write} correctly appends the result of {@code convert}
     * to the supplied {@link StringBuilder} under normal circumstances.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalConversionProvider")
    void testWriteNormalConversion(String description, String initialContent, Object event, String expectedContent, Converter<Object> converter) {
        // given
        StringBuilder sb = new StringBuilder(initialContent);
        // when
        converter.write(sb, event);
        // then
        assertEquals(expectedContent, sb.toString(), "Buffer content does not match the expected result for case: " + description);
    }

    /**
     * Ensures that a {@code NullPointerException} is thrown when the supplied
     * {@link StringBuilder} is {@code null}.
     */
    @Test
    @DisplayName("write throws NullPointerException when buffer is null")
    void testWriteNullBuffer() {
        // given
        StringBuilder sb = null;
        Object event = "any";
        // when / then
        assertThrows(NullPointerException.class, () -> defaultConverter.write(sb, event), "Expected NullPointerException when buffer argument is null");
    }

    /**
     * Verifies that an {@link IllegalStateException} thrown by {@code convert}
     * propagates unchanged through {@code write}.
     */
    @Test
    @DisplayName("write propagates IllegalStateException from convert")
    void testWritePropagatesIllegalStateException() {
        // given
        Converter<Object> converter = new ThrowingConverter(IllegalStateException.class, "trigger");
        StringBuilder sb = new StringBuilder();
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.write(sb, "trigger"), "IllegalStateException should propagate out of write()");
        assertTrue(ex.getMessage().contains("trigger"), "Exception message should contain the trigger value");
    }

    /**
     * Verifies that an {@link IllegalArgumentException} thrown by {@code convert}
     * propagates unchanged through {@code write}.
     */
    @Test
    @DisplayName("write propagates IllegalArgumentException from convert")
    void testWritePropagatesIllegalArgumentException() {
        // given
        Converter<Object> converter = new ThrowingConverter(IllegalArgumentException.class, "trigger-iae");
        StringBuilder sb = new StringBuilder();
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.write(sb, "trigger-iae"), "IllegalArgumentException should propagate out of write()");
        assertTrue(ex.getMessage().contains("trigger-iae"), "Exception message should contain the trigger value");
    }
}
