package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_convert_Test {

    private TestCompositeConverter converter;

    /**
     * A concrete implementation of {@link CompositeConverter} used for the
     * majority of the tests.  It simply prefixes the intermediate string with
     * {@code "transformed:"}.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            return "transformed:" + in;
        }
    }

    /**
     * Simple implementation that upper‑cases the intermediate string,
     * but returns a sentinel value {@code "EMPTY"} when the intermediate
     * string is empty.
     */
    private static class UpperCaseCompositeConverter extends CompositeConverter<String> {

        @Override
        protected String transform(String event, String in) {
            return in.isEmpty() ? "EMPTY" : in.toUpperCase();
        }
    }

    /**
     * Implementation that always throws a {@link RuntimeException}
     * with a configurable message – used to verify exception propagation
     * from the {@code transform} method.
     */
    private static class ThrowingTransformCompositeConverter extends CompositeConverter<String> {

        private final RuntimeException toThrow;

        ThrowingTransformCompositeConverter(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        protected String transform(String event, String in) {
            throw toThrow;
        }
    }

    /**
     * Simple concrete {@link Converter} that writes a fixed payload
     * into the supplied {@link StringBuilder}.
     */
    private static class SimpleConverter extends Converter<String> {

        private final String payload;

        SimpleConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public void write(StringBuilder sb, String event) {
            sb.append(payload);
        }

        /**
         * The {@link Converter} class in this code base declares an abstract
         * {@code convert} method.  For a leaf converter we can implement it by
         * delegating to {@link #write(StringBuilder, Object)}.
         */
        @Override
        public String convert(String event) {
            StringBuilder sb = new StringBuilder();
            write(sb, event);
            return sb.toString();
        }
    }

    /**
     * Container for the parameterised test data.
     */
    private static class BehaviourCase {

        final String description;

        final Converter<String> childChain;

        final String event;

        final String expected;

        BehaviourCase(String description, Converter<String> childChain, String event, String expected) {
            this.description = description;
            this.childChain = childChain;
            this.event = event;
            this.expected = expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we use the TestCompositeConverter – individual tests
        // may replace this with another concrete subclass.
        converter = new TestCompositeConverter();
    }

    private static Stream<BehaviourCase> behaviourCases() {
        // 1️⃣ No child converter – expect the sentinel "EMPTY".
        BehaviourCase noChild = new BehaviourCase("No child converter (null) → transform receives empty string", null, "testEvent", "EMPTY");
        // 2️⃣ Single child that writes "hello" → transformed result.
        Converter<String> single = mock(Converter.class);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("hello");
            return null;
        }).when(single).write(any(StringBuilder.class), eq("testEvent"));
        BehaviourCase singleChild = new BehaviourCase("Single child writes \"hello\" → transformed result", single, "testEvent", "transformed:hello");
        // 3️⃣ Three chained children: "hello", " ", "world" → transformed result.
        SimpleConverter first = new SimpleConverter("hello");
        SimpleConverter second = new SimpleConverter(" ");
        SimpleConverter third = new SimpleConverter("world");
        first.next = second;
        second.next = third;
        BehaviourCase threeChildren = new BehaviourCase("Three chained children produce \"hello world\" → transformed result", first, "testEvent", "transformed:hello world");
        // 4️⃣ Child that writes the literal string "null" → transformed "null".
        Converter<String> writesNull = mock(Converter.class);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("null");
            return null;
        }).when(writesNull).write(any(StringBuilder.class), eq("testEvent"));
        BehaviourCase nullString = new BehaviourCase("Child writes literal \"null\" → transformed result", writesNull, "testEvent", "transformed:null");
        // 5️⃣ Child throws a RuntimeException – we expect the same exception to
        //    propagate, not to be wrapped.
        Converter<String> throwsRuntime = mock(Converter.class);
        doThrow(new RuntimeException("write error")).when(throwsRuntime).write(any(StringBuilder.class), eq("testEvent"));
        BehaviourCase runtimeException = new BehaviourCase("Child throws RuntimeException → exception propagates", throwsRuntime, "testEvent", "EXCEPTION");
        return Stream.of(noChild, singleChild, threeChildren, nullString, runtimeException);
    }

    @Test
    void convert_whenNoChildConverter_returnsTransformedEmptyString() {
        // GIVEN – no child converter has been set (default is null)
        // WHEN
        String result = converter.convert("anyEvent");
        // THEN
        // The transform method should receive an empty intermediary string.
        assertEquals("transformed:", result, "When there is no child converter the result should be the transformed empty string.");
    }

    @Test
    void convert_withSingleChildConverter_appendsChildOutputAndTransforms() {
        // GIVEN
        @SuppressWarnings("unchecked")
        Converter<String> child = mock(Converter.class);
        // Simulate the child writing the literal "hello" into the buffer.
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("hello");
            return null;
        }).when(child).write(any(StringBuilder.class), eq("myEvent"));
        // Attach the mock child to the converter.
        converter.setChildConverter(child);
        // WHEN
        String result = converter.convert("myEvent");
        // THEN
        // Verify that the child’s write method was invoked exactly once.
        verify(child, times(1)).write(any(StringBuilder.class), eq("myEvent"));
        // The transform method should receive the string produced by the child ("hello").
        assertEquals("transformed:hello", result, "The convert method should concatenate child output and then apply the transform.");
    }

    @Test
    void convert_withMultipleChildren_appendsInOrderAndTransforms() {
        // GIVEN – we create two simple concrete converters that write known strings.
        SimpleConverter first = new SimpleConverter("first-");
        SimpleConverter second = new SimpleConverter("-second");
        // Chain them: first -> second
        first.next = second;
        // Set the head of the chain as the child converter.
        converter.setChildConverter(first);
        // WHEN
        String result = converter.convert("event");
        // THEN
        // Expected buffer content is "first--second" (the two writes concatenated).
        assertEquals("transformed:first--second", result, "All children should be visited in order and their output concatenated before transformation.");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("behaviourCases")
    void convert_behaviourTests(BehaviourCase tc) {
        // Arrange
        if (tc.childChain != null) {
            converter.setChildConverter(tc.childChain);
        }
        // Act & Assert
        if ("EXCEPTION".equals(tc.expected)) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.convert(tc.event), "Expected the RuntimeException from the child to propagate");
            assertEquals("write error", ex.getMessage(), "Exception message should be unchanged");
        } else {
            String result = converter.convert(tc.event);
            assertEquals(tc.expected, result, "Unexpected conversion result for case: " + tc.description);
        }
    }

    @Test
    void convert_childWriteThrowsNullPointerException_propagates() {
        // GIVEN
        Converter<String> child = mock(Converter.class);
        doThrow(new NullPointerException()).when(child).write(any(StringBuilder.class), eq("testEvent"));
        converter.setChildConverter(child);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.convert("testEvent"), "NullPointerException from child.write must propagate unchanged");
    }

    @Test
    void convert_childWriteThrowsIllegalArgumentException_propagates() {
        // GIVEN
        Converter<String> child = mock(Converter.class);
        doThrow(new IllegalArgumentException("invalid argument")).when(child).write(any(StringBuilder.class), eq("testEvent"));
        converter.setChildConverter(child);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> converter.convert("testEvent"));
        assertEquals("invalid argument", ex.getMessage(), "Exception message should be preserved");
    }

    @Test
    void convert_eventIsNull_childDereferencesEvent_throwsNullPointerException() {
        // GIVEN – a child that calls event.toString(), which fails when event == null.
        Converter<String> child = mock(Converter.class);
        doAnswer(invocation -> {
            String event = invocation.getArgument(1);
            // This line will throw NPE when event is null.
            event.toString();
            return null;
        }).when(child).write(any(StringBuilder.class), isNull());
        converter.setChildConverter(child);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.convert(null), "A NullPointerException caused by a null event must propagate");
    }

//     @Test
//     void convert_transformThrowsRuntimeException_propagates() {
//         // GIVEN – a converter whose transform method always throws.
//         converter = new ThrowingTransformCompositeConverter(new RuntimeException("transform failure"));
//         // Attach a harmless child so that the loop itself does not fail.
//         Converter<String> child = mock(Converter.class);
//         doAnswer(invocation -> {
//             ((StringBuilder) invocation.getArgument(0)).append("ignored");
//             return null;
//         }).when(child).write(any(StringBuilder.class), anyString());
//         converter.setChildConverter(child);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> converter.convert("testEvent"));
//         assertEquals("transform failure", ex.getMessage(), "Transform exception should propagate unchanged");
//     }

//     @Test
//     void convert_transformThrowsIllegalStateException_propagates() {
//         // GIVEN – transform throws a specific IllegalStateException.
//         converter = new ThrowingTransformCompositeConverter(new IllegalStateException("illegal state"));
//         // Child that writes something simple.
//         Converter<String> child = mock(Converter.class);
//         doAnswer(invocation -> {
//             ((StringBuilder) invocation.getArgument(0)).append("data");
//             return null;
//         }).when(child).write(any(StringBuilder.class), anyString());
//         converter.setChildConverter(child);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.convert("testEvent"));
//         assertEquals("illegal state", ex.getMessage(), "IllegalStateException from transform must propagate");
//     }
}