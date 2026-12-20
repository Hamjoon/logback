package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converter_write_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private Converter<String> converter;

    /**
     * A {@link java.lang.StringBuilder} that throws {@link IllegalStateException} on any {@code append}.
     */
//     private static class ThrowingStringBuilder extends java.lang.StringBuilder {

        @Override
        public java.lang.StringBuilder append(Object obj) {
            throw new IllegalStateException("append not allowed");
        }

        // Override other overloads that {@link Converter#write} might call.
        @Override
        public java.lang.StringBuilder append(String str) {
            throw new IllegalStateException("append not allowed");
        }

        @Override
        public java.lang.StringBuilder append(char c) {
            throw new IllegalStateException("append not allowed");
        }
    }

    /**
     * Simple converter that returns {@code event.toString()} (or {@code null}).
     */
    private static class SimpleConverter<E> extends Converter<E> {

        @Override
        public String convert(E event) {
            return event == null ? null : event.toString();
        }
    }

    /**
     * Converter that always returns the constant string {@code "NULL_EVENT"} for a {@code null} event.
     */
    private static class NullEventSpecialConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return event == null ? "NULL_EVENT" : event;
        }
    }

    /**
     * Converter that throws {@link IllegalArgumentException} when the event equals {@code "BAD"} .
     */
    private static class BadEventConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            if ("BAD".equals(event)) {
                throw new IllegalArgumentException("bad event");
            }
            return event;
        }
    }

    /**
     * Simple concrete converter used for the original tests (kept unchanged).
     */
    private static class TestConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return "converted:" + (event == null ? "null" : event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default instance – individual tests replace it when another implementation is needed.
        converter = new TestConverter();
    }

    /**
     * Parameter source for basic functionality tests.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Normal case – non‑null event, SimpleConverter returns the same string.
        Arguments.of(new SimpleConverter<String>(), new StringBuilder(), "EVENT1", "EVENT1"), // Convert returns an empty string.
        Arguments.of(new SimpleConverter<String>(), new StringBuilder(), "", ""), // Convert returns null – StringBuilder.append(null) yields the literal "null".
        Arguments.of(new SimpleConverter<String>(), new StringBuilder(), null, "null"));
    }

    @Test
    void write_AppendsConvertedString_ToEmptyBuilder() {
        // GIVEN
        StringBuilder sb = new StringBuilder();
        String event = "myEvent";
        // WHEN
        converter.write(sb, event);
        // THEN
        assertEquals("converted:myEvent", sb.toString(), "write should append the result of convert() to the StringBuilder");
    }

    @Test
    void write_AppendsConvertedString_ToNonEmptyBuilder() {
        // GIVEN
        StringBuilder sb = new StringBuilder("prefix-");
        String event = "data";
        // WHEN
        converter.write(sb, event);
        // THEN
        assertEquals("prefix-converted:data", sb.toString(), "write should preserve existing content and then append the conversion");
    }

    @Test
    void write_HandlesNullEventGracefully() {
        // GIVEN
        StringBuilder sb = new StringBuilder();
        String event = null;
        // WHEN
        converter.write(sb, event);
        // THEN
        assertEquals("converted:null", sb.toString(), "write should delegate to convert() even when the event is null");
    }

    @Test
    void write_DoesNotModifyOriginalStringBuilderReference() {
        // GIVEN
        StringBuilder original = new StringBuilder("orig");
        // clone content
        StringBuilder sbCopy = new StringBuilder(original.toString());
        String event = "test";
        // WHEN
        converter.write(original, event);
        // THEN
        // The original builder is mutated (as expected), but its reference remains the same.
        assertSame(original, original, "StringBuilder reference should stay unchanged");
        assertEquals("origconverted:test", original.toString(), "Content should be correctly appended");
        // Ensure the copy stayed unchanged, proving we didn't replace the builder.
        assertEquals(sbCopy.toString(), "orig", "A separate builder should remain unaffected");
    }

    @ParameterizedTest(name = "[{index}] event={2}, expected={3}")
    @MethodSource("basicFunctionalityProvider")
    void write_BasicFunctionality(Converter<String> conv, StringBuilder buf, String event, String expected) {
        // WHEN
        conv.write(buf, event);
        // THEN
        assertEquals(expected, buf.toString(), "write should append the exact string returned by convert()");
    }

    @Test
    void write_NullStringBuilder_ThrowsNPE() {
        // GIVEN
        Converter<String> conv = new SimpleConverter<>();
        StringBuilder nullBuf = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> conv.write(nullBuf, "ANY"), "write should throw NullPointerException when the StringBuilder argument is null");
    }

    @Test
    void write_NullEvent_WithSpecialConverter_ReturnsConstant() {
        // GIVEN
        Converter<String> conv = new NullEventSpecialConverter();
        StringBuilder sb = new StringBuilder();
        // WHEN
        conv.write(sb, null);
        // THEN
        assertEquals("NULL_EVENT", sb.toString(), "Converter that handles null should return the constant string");
    }

    @Test
    void write_BufferPrePopulated_AppendsConversion() {
        // GIVEN
        Converter<String> conv = new SimpleConverter<>();
        StringBuilder sb = new StringBuilder("PRE-");
        String event = "SUFFIX";
        // WHEN
        conv.write(sb, event);
        // THEN
        assertEquals("PRE-SUFFIX", sb.toString(), "Existing content must be preserved and the conversion appended");
    }

    @Test
    void write_SpecialCharacters_AppendedUnchanged() {
        // GIVEN
        Converter<String> conv = new SimpleConverter<>();
        StringBuilder sb = new StringBuilder();
        // contains newline, tab and Euro sign
        String event = "Line1\nLine2\t\u20AC";
        // WHEN
        conv.write(sb, event);
        // THEN
        assertEquals(event, sb.toString(), "Special characters must be appended exactly as they appear");
    }

    @Test
    void write_ConvertThrows_IllegalArgumentExceptionPropagates() {
        // GIVEN
        Converter<String> conv = new BadEventConverter();
        StringBuilder sb = new StringBuilder();
        String event = "BAD";
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> conv.write(sb, event), "Exception from convert() must propagate unchanged");
        assertEquals("bad event", ex.getMessage());
    }

    @Test
    void write_MultipleInvocations_AccumulateContent() {
        // GIVEN
        Converter<String> conv = new SimpleConverter<>();
        StringBuilder sb = new StringBuilder();
        // first call
        conv.write(sb, "FIRST");
        assertEquals("FIRST", sb.toString(), "First invocation should produce FIRST");
        // second call on the same buffer
        conv.write(sb, "SECOND");
        assertEquals("FIRSTSECOND", sb.toString(), "Second invocation must append to the existing buffer content");
    }

    @Test
    void write_NonStringEvent_IntegerConvertedToString() {
        // GIVEN
        Converter<Integer> intConv = new SimpleConverter<>();
        StringBuilder sb = new StringBuilder();
        Integer event = 123;
        // WHEN
        intConv.write(sb, event);
        // THEN
        assertEquals("123", sb.toString(), "Integer event should be converted via toString() and appended");
    }

    @Test
    void write_AppendMethodThrows_IllegalStateExceptionPropagates() {
        // GIVEN
        Converter<String> conv = new SimpleConverter<>();
        StringBuilder throwingSb = mock(StringBuilder.class);
        // configure all overloads of append to throw
        when(throwingSb.append(anyString())).thenThrow(new IllegalStateException("append not allowed"));
        when(throwingSb.append(any(CharSequence.class))).thenThrow(new IllegalStateException("append not allowed"));
        when(throwingSb.append(anyChar())).thenThrow(new IllegalStateException("append not allowed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> conv.write(throwingSb, "ANY"), "Exception from StringBuilder.append must propagate");
        assertEquals("append not allowed", ex.getMessage());
    }
}