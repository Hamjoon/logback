package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_convert_Test {

    /**
     * Appends the suffix "-transformed" to the intermediate string.
     */
    private static class SuffixCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            return in + "-transformed";
        }
    }

    /**
     * Returns {@code null} irrespective of the inputs.
     */
    private static class NullReturningCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            return null;
        }
    }

    /**
     * Returns an empty string irrespective of the inputs.
     */
    private static class EmptyReturningCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            return "";
        }
    }

    /**
     * Uses event data (a {@link TestEvent}) to build the result.
     */
    private static class EventAwareCompositeConverter extends CompositeConverter<TestEvent> {

        @Override
        protected String transform(TestEvent event, String in) {
            // event is guaranteed non‑null for the test that uses this class
            return event.getPrefix() + in + "-transformed";
        }
    }

    /**
     * Transform that deliberately throws {@link NullPointerException}.
     */
    private static class NPEThrowingCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            // event is expected to be null in the corresponding test – will NPE
            return event.toString();
        }
    }

    /**
     * Transform that always throws {@link IllegalStateException}.
     */
    private static class IllegalStateThrowingCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            throw new IllegalStateException("transform failed");
        }
    }

    /**
     * Writes a fixed piece of text to the supplied {@link StringBuilder}.
     * Implemented via {@code convert} because {@link Converter} defines that
     * method as abstract in the version used for the tests.
     *
     * The class extends the raw {@code Converter} type so that it can be used
     * as a child of any {@code CompositeConverter<E>}. This matches the test
     * code that creates a {@code StubConverter} without specifying a generic
     * type argument.
     */
    private static class StubConverter extends Converter {

        private final String text;

        StubConverter(String text) {
            this.text = text;
        }

        @Override
        public String convert(Object event) {
            // ignore the event – just return the fixed text
            return text;
        }
    }

    /**
     * Writes the empty string.
     */
    private static class EmptyWriteConverter extends Converter {

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Writes the literal {@code "null"} by appending a null reference.
     */
    private static class NullWriteConverter extends Converter {

        @Override
        public String convert(Object event) {
            // Mimic StringBuilder.append((String) null) → "null"
            return "null";
        }
    }

    /**
     * Converter whose {@code convert} method throws a supplied unchecked
     * exception (or error).  The constructor accepts {@link Throwable} so that
     * both {@link RuntimeException} and {@link Error} instances can be used.
     *
     * Extends the raw {@code Converter} type for the same reason as {@code StubConverter}.
     */
    private static class ExceptionThrowingConverter extends Converter {

        private final Throwable toThrow;

        ExceptionThrowingConverter(Throwable toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public String convert(Object event) {
            if (toThrow instanceof RuntimeException) {
                throw (RuntimeException) toThrow;
            } else if (toThrow instanceof Error) {
                throw (Error) toThrow;
            } else {
                // Wrap checked exceptions – this path is not exercised by the tests
                throw new RuntimeException(toThrow);
            }
        }
    }

    /* --------------------------------------------------------------------- */
    private static class TestEvent {

        private final String prefix;

        TestEvent(String prefix) {
            this.prefix = prefix;
        }

        String getPrefix() {
            return prefix;
        }
    }

    /**
     * Simple concrete implementation that prefixes the result with
     * {@code "transformed:"}.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            return "transformed:" + in;
        }
    }

    @Test
    void convert_WithTwoChildConverters_ProducesTransformedResult() {
        // GIVEN
        TestCompositeConverter composite = new TestCompositeConverter();
        StubConverter first = new StubConverter("A");
        StubConverter second = new StubConverter("B");
        // Build the chain: first -> second
        first.next = second;
        // set the head of the chain
        composite.setChildConverter(first);
        // WHEN
        String result = composite.convert("anyEvent");
        // THEN
        assertEquals("transformed:AB", result, "The convert method should concatenate the output of both child converters " + "and then apply the transform logic.");
    }

    @Test
    void convert_WithNoChildConverter_ReturnsTransformedEmptyString() {
        // GIVEN
        TestCompositeConverter composite = new TestCompositeConverter();
        // No child converter is set (childConverter == null)
        // WHEN
        String result = composite.convert("anyEvent");
        // THEN
        assertEquals("transformed:", result, "When there is no child converter the intermediate string should be empty " + "and transform should be applied to that empty string.");
    }

    @Test
    void convert_NoChildConverter_ReturnsSuffixTransformed() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        // childConverter left null
        // WHEN
        String result = composite.convert("testEvent");
        // THEN
        assertEquals("-transformed", result, "With no child converter the intermediate string is empty, " + "so the suffix should be the whole result.");
    }

    @Test
    void convert_SingleChildConverter_ReturnsSuffixTransformed() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        StubConverter child = new StubConverter("A");
        composite.setChildConverter(child);
        // WHEN
        String result = composite.convert("event1");
        // THEN
        assertEquals("A-transformed", result, "A single child converter should contribute its text before the suffix.");
    }

    @Test
    void convert_MultipleChildConverters_ReturnsSuffixTransformed() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        StubConverter first = new StubConverter("A");
        StubConverter second = new StubConverter("B");
        first.next = second;
        composite.setChildConverter(first);
        // WHEN
        String result = composite.convert("event2");
        // THEN
        assertEquals("AB-transformed", result, "Both child converters should be visited in order, concatenating their output.");
    }

    @Test
    void convert_TransformReturnsNull_WithChild_ReturnsNull() {
        // GIVEN
        NullReturningCompositeConverter composite = new NullReturningCompositeConverter();
        StubConverter child = new StubConverter("X");
        composite.setChildConverter(child);
        // WHEN
        String result = composite.convert("event3");
        // THEN
        assertNull(result, "When transform returns null, convert must propagate that null.");
    }

    @Test
    void convert_TransformReturnsNull_NoChild_ReturnsNull() {
        // GIVEN
        NullReturningCompositeConverter composite = new NullReturningCompositeConverter();
        // childConverter stays null
        // WHEN
        String result = composite.convert("eventNullTransform");
        // THEN
        assertNull(result, "Null result must be returned even when there is no child converter.");
    }

    @Test
    void convert_NullEventArgument_WithChild_UsesSuffixTransform() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        StubConverter child = new StubConverter("A");
        composite.setChildConverter(child);
        // WHEN
        // event is null
        String result = composite.convert(null);
        // THEN
        assertEquals("A-transformed", result, "The event being null must not affect the child converter execution " + "or the suffix‑based transform implementation.");
    }

    @Test
    void convert_TransformUsesEventData() {
        // GIVEN
        EventAwareCompositeConverter composite = new EventAwareCompositeConverter();
        StubConverter child = new StubConverter("A");
        composite.setChildConverter(child);
        TestEvent event = new TestEvent("prefix-");
        // WHEN
        String result = composite.convert(event);
        // THEN
        assertEquals("prefix-A-transformed", result, "Transform should prepend the event prefix before the intermediate result.");
    }

    @Test
    void convert_ChildWritesEmptyString() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        EmptyWriteConverter child = new EmptyWriteConverter();
        composite.setChildConverter(child);
        // WHEN
        String result = composite.convert("eventEmptyWrite");
        // THEN
        assertEquals("-transformed", result, "An empty write still yields an empty intermediate string, so only the suffix remains.");
    }

    @Test
    void convert_ChildWritesNullString() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        NullWriteConverter child = new NullWriteConverter();
        composite.setChildConverter(child);
        // WHEN
        String result = composite.convert("eventNullWrite");
        // THEN
        assertEquals("null-transformed", result, "Appending a null reference results in the literal \"null\" in the buffer.");
    }

    @Test
    void convert_TransformReturnsEmptyString() {
        // GIVEN
        EmptyReturningCompositeConverter composite = new EmptyReturningCompositeConverter();
        StubConverter child = new StubConverter("A");
        composite.setChildConverter(child);
        // WHEN
        String result = composite.convert("eventEmptyTransform");
        // THEN
        assertEquals("", result, "When transform returns an empty string, convert must return exactly that.");
    }

    @Test
    void convert_ChildConverterThrowsRuntimeException() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        RuntimeException toThrow = new RuntimeException("child failure");
        ExceptionThrowingConverter child = new ExceptionThrowingConverter(toThrow);
        composite.setChildConverter(child);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> composite.convert("eventException"), "convert must propagate RuntimeException thrown by a child converter");
        assertSame(toThrow, ex, "The exact exception instance should be propagated.");
    }

    @Test
    void convert_ChildConverterThrowsIllegalArgumentException() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        IllegalArgumentException iae = new IllegalArgumentException("bad argument");
        ExceptionThrowingConverter child = new ExceptionThrowingConverter(iae);
        composite.setChildConverter(child);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> composite.convert("eventWithBadArg"), "convert must propagate IllegalArgumentException from child.");
        assertSame(iae, ex);
    }

    @Test
    void convert_ChildConverterThrowsAssertionError() {
        // GIVEN
        SuffixCompositeConverter composite = new SuffixCompositeConverter();
        AssertionError err = new AssertionError("assertion failed");
        ExceptionThrowingConverter child = new ExceptionThrowingConverter(err);
        composite.setChildConverter(child);
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, () -> composite.convert("eventWithError"), "Errors must not be swallowed by convert.");
        assertSame(err, thrown);
    }

    @Test
    void convert_TransformThrowsNullPointerException() {
        // GIVEN
        NPEThrowingCompositeConverter composite = new NPEThrowingCompositeConverter();
        StubConverter child = new StubConverter("A");
        composite.setChildConverter(child);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> composite.convert(null), "Transform that dereferences a null event must propagate NullPointerException.");
    }

    @Test
    void convert_TransformThrowsIllegalStateException_NoChild() {
        // GIVEN
        IllegalStateThrowingCompositeConverter composite = new IllegalStateThrowingCompositeConverter();
        // childConverter stays null
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> composite.convert("anyEvent"), "Transform throwing IllegalStateException must propagate it even without children.");
        assertEquals("transform failed", ex.getMessage());
    }

    @Test
    void convert_NullChildConverter_TransformThrowsIllegalStateException() {
        // GIVEN
        IllegalStateThrowingCompositeConverter composite = new IllegalStateThrowingCompositeConverter();
        // childConverter explicitly left null
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> composite.convert("event"), "When child is null, transform's exception must still be propagated.");
        assertEquals("transform failed", ex.getMessage());
    }
}
