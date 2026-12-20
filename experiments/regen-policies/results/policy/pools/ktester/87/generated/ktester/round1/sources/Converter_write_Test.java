package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Converter_write_Test {

    private TestConverter converter;

    private StringBuilder builder;

    private final String EVENT = "event1";

    /**
     * Simple concrete implementation of the abstract {@link Converter}
     * for testing purposes.
     */
    private static class TestConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return "C:" + event;
        }
    }

    /**
     * Simple concrete implementation that prefixes the event with {@code "C:"}.
     */
    private static class PrefixConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return "C:" + event;
        }
    }

    /**
     * Converter that simply returns {@code event.toString()} (or {@code null}).
     */
    private static class ToStringConverter<E> extends Converter<E> {

        @Override
        public String convert(E event) {
            return event == null ? null : event.toString();
        }
    }

    /**
     * Converter that always returns an empty string.
     */
    private static class EmptyStringConverter<E> extends Converter<E> {

        @Override
        public String convert(E event) {
            return "";
        }
    }

    /**
     * Converter that throws a {@link RuntimeException} during conversion.
     */
    private static class ThrowingConverter<E> extends Converter<E> {

        @Override
        public String convert(E event) {
            throw new RuntimeException("forced exception");
        }
    }

    /**
     * Converter that dereferences the event (thus NPE for {@code null}).
     */
    private static class NullDereferencingConverter<E> extends Converter<E> {

        @Override
        public String convert(E event) {
            // Intentional NPE when event is null
            return event.toString().toUpperCase();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the default converter used by the majority of tests.
        // The TestConverter appends "C:" before the event string.
        converter = new TestConverter();
        builder = new StringBuilder();
    }

    private static Stream<Arguments> basicCases() {
        return Stream.of(// Normal case – toString() conversion
        Arguments.of(new ToStringConverter<>(), new StringBuilder(), "event1", "event1", "Normal case – converter returns event.toString()"), // Buffer already contains data
        Arguments.of(new ToStringConverter<>(), new StringBuilder("prefix-"), "data", "prefix-data", "Existing buffer content must be preserved"), // Empty string conversion
        Arguments.of(new EmptyStringConverter<>(), new StringBuilder(), "", "", "Empty conversion result leaves buffer unchanged"), // Null event – converter returns null, append literal "null"
        Arguments.of(new ToStringConverter<>(), new StringBuilder(), null, "null", "Appending null literal when convert returns null"));
    }

    @Test
    void write_appendsConvertedString_toEmptyBuilder() {
        // given
        // builder is empty (created in @BeforeEach)
        // when
        converter.write(builder, EVENT);
        // then
        assertEquals("C:event1", builder.toString(), "write() should append the result of convert() to the StringBuilder");
    }

    @Test
    void write_appendsConvertedString_toNonEmptyBuilder() {
        // given
        builder.append("prefix-");
        // when
        converter.write(builder, EVENT);
        // then
        assertEquals("prefix-C:event1", builder.toString(), "write() should preserve existing content and then append the conversion");
    }

    @Test
    void write_doesNotInvokeNextConverter() {
        // given
        Converter<String> nextSpy = spy(new TestConverter());
        // set the next converter in the chain
        converter.setNext(nextSpy);
        // when
        converter.write(builder, EVENT);
        // then
        // The write method of the current converter must not delegate to the next one.
        verify(nextSpy, never()).write(any(StringBuilder.class), anyString());
        // Still, the current converter must have produced the expected output.
        assertEquals("C:event1", builder.toString());
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("basicCases")
    void write_basicBehaviour(Converter<Object> conv, StringBuilder buf, Object event, String expected, String description) {
        // when
        conv.write(buf, event);
        // then
        assertEquals(expected, buf.toString(), () -> "Failed case: " + description);
    }

    @Test
    void write_nullStringBuilder_throwsNPE() {
        // given
        Converter<String> conv = new PrefixConverter();
        // when / then
        assertThrows(NullPointerException.class, () -> conv.write(null, "any"), "Passing a null StringBuilder must result in NullPointerException");
    }
}
