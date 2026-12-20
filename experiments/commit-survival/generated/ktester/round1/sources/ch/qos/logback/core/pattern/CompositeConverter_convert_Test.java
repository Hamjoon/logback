package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.StringBuilder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_convert_Test {

    /**
     * Concrete instance of the abstract class under test.
     */
    private CompositeConverter<String> converter;

    /**
     * Mocked converters that form the child chain.
     */
    @Mock
    private Converter<String> child1;

    @Mock
    private Converter<String> child2;

    /**
     * Mocked converters that form the child chain – created per test.
     */
    @Mock
    private Converter<Object> childMock1;

    @Mock
    private Converter<Object> childMock2;

    /**
     * Creates a fresh converter instance and wires the mock child chain before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete subclass of CompositeConverter.
//         converter = new CompositeConverter<Object>() {

            @Override
            protected String transform(Object event, String in) {
                // Simple transformation that prefixes the aggregated string.
                return "transformed:" + in;
            }
        };
        // Build the child chain: child1 -> child2 -> null.
        // The `next` field is package‑private in the real Converter class,
        // so we can set it directly because the test resides in the same package.
        child1.next = child2;
        child2.next = null;
        // Attach the head of the chain to the converter.
        converter.setChildConverter(child1);
    }

    /**
     * Supplies arguments for {@link #convert_childrenAggregatedAndTransformed}.
     */
    private static Stream<Arguments> basicChildrenProvider() {
        return Stream.of(Arguments.of("single child writes \"A\"", List.of("A"), "transformed:A"), Arguments.of("three children write \"A\", \"B\", \"C\"", List.of("A", "B", "C"), "transformed:ABC"));
    }

    /**
     * Verifies that {@code convert} aggregates the output of each child converter
     *  and then applies the {@code transform} step.
     */
    @Test
    void convert_aggregatesChildrenAndAppliesTransform() {
        // Arrange – each child writes a distinct fragment to the buffer.
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("part1");
            return null;
        }).when(child1).write(any(StringBuilder.class), any());
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("part2");
            return null;
        }).when(child2).write(any(StringBuilder.class), any());
        // Act
        String result = converter.convert("anyEvent");
        // Assert – the buffer should contain both fragments in order and the
        // transform method should prefix the result.
        assertEquals("transformed:part1part2", result);
    }

    /**
     * Verifies the behaviour when no child converter is configured – the
     *  intermediate string is empty and only {@code transform} is applied.
     */
    @Test
    void convert_withoutChildConverter_returnsTransformedEmptyString() {
        // Arrange – detach any child converter.
        converter.setChildConverter(null);
        // Act
        String result = converter.convert("event");
        // Assert – the transform receives an empty string.
        assertEquals("transformed:", result);
    }

    /**
     * When {@code childConverter} is {@code null} the loop is skipped,
     * the intermediate string is empty and {@code transform} returns the
     * constant {@code "empty"}.
     */
//     @Test
//     void convert_nullChild_returnsConstantEmpty() {
//         // concrete subclass where transform returns the constant "empty"
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return "empty";
//             }
//         };
//         // detach any child converter
//         converter.setChildConverter(null);
//         String result = converter.convert(new Object());
//         assertEquals("empty", result, "When no child is present the result should be the constant \"empty\"");
//     }

    /**
     * Parameterised test covering the cases where one or more child converters
     * write fragments that are concatenated and then prefixed by the
     * {@code transform} implementation (which simply prefixes with
     * {@code "transformed:"}).
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("basicChildrenProvider")
//     void convert_childrenAggregatedAndTransformed(String description, List<String> fragments, String expected) {
//         // concrete subclass with simple prefix transform
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return "transformed:" + in;
//             }
//         };
//         // Build a chain of mocks according to the supplied fragments.
//         List<Converter<Object>> chain = new ArrayList<>();
//         for (String fragment : fragments) {
//             @SuppressWarnings("unchecked")
//             Converter<Object> mock = mock(Converter.class);
//             doAnswer(invocation -> {
//                 StringBuilder sb = invocation.getArgument(0);
//                 sb.append(fragment);
//                 return null;
//             }).when(mock).write(any(StringBuilder.class), any());
//             chain.add(mock);
//         }
//         // Link the chain via the package‑private `next` field.
//         for (int i = 0; i < chain.size() - 1; i++) {
//             chain.get(i).next = chain.get(i + 1);
//         }
//         // Attach the head of the chain to the converter.
//         if (!chain.isEmpty()) {
//             converter.setChildConverter(chain.get(0));
//         } else {
//             converter.setChildConverter(null);
//         }
//         String result = converter.convert(new Object());
//         assertEquals(expected, result);
//     }

//     @Test
//     void convert_childWritesEventString() {
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return "transformed:" + in;
//             }
//         };
//         // child appends event.toString()
//         doAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             Object event = invocation.getArgument(1);
//             sb.append(event.toString());
//             return null;
//         }).when(childMock1).write(any(StringBuilder.class), any());
//         childMock1.next = null;
//         converter.setChildConverter(childMock1);
//         String result = converter.convert("HelloWorld");
//         assertEquals("transformed:HelloWorld", result);
//     }

//     @Test
//     void convert_firstChildWritesEmptySecondWritesX() {
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return "transformed:" + in;
//             }
//         };
//         // first child writes nothing
//         doAnswer(invocation -> null).when(childMock1).write(any(StringBuilder.class), any());
//         // second child writes "X"
//         doAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             sb.append("X");
//             return null;
//         }).when(childMock2).write(any(StringBuilder.class), any());
//         childMock1.next = childMock2;
//         childMock2.next = null;
//         converter.setChildConverter(childMock1);
//         String result = converter.convert(new Object());
//         assertEquals("transformed:X", result);
//     }

//     @Test
//     void convert_childAppendsNullLiteral() {
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return "transformed:" + in;
//             }
//         };
//         // child calls sb.append((String) null)
//         doAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             // results in the literal "null"
//             sb.append((String) null);
//             return null;
//         }).when(childMock1).write(any(StringBuilder.class), any());
//         childMock1.next = null;
//         converter.setChildConverter(childMock1);
//         String result = converter.convert(new Object());
//         assertEquals("transformed:null", result);
//     }

//     @Test
//     void convert_transformUsesEvent() {
//         // transform returns event.toString() + ":" + in
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return event.toString() + ":" + in;
//             }
//         };
//         // single child writes "A"
//         doAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             sb.append("A");
//             return null;
//         }).when(childMock1).write(any(StringBuilder.class), any());
//         childMock1.next = null;
//         converter.setChildConverter(childMock1);
//         // Integer event
//         String result = converter.convert(42);
//         assertEquals("42:A", result);
//     }

//     @Test
//     void convert_hundredChildrenAllWriteA() {
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return "transformed:" + in;
//             }
//         };
//         // Build 100 mock converters, each appending "A"
//         Converter<Object> first = null;
//         Converter<Object> previous = null;
//         for (int i = 0; i < 100; i++) {
//             @SuppressWarnings("unchecked")
//             Converter<Object> mock = mock(Converter.class);
//             doAnswer(invocation -> {
//                 StringBuilder sb = invocation.getArgument(0);
//                 sb.append("A");
//                 return null;
//             }).when(mock).write(any(StringBuilder.class), any());
//             if (first == null) {
//                 first = mock;
//             }
//             if (previous != null) {
//                 previous.next = mock;
//             }
//             previous = mock;
//         }
//         // terminate the chain
//         if (previous != null) {
//             previous.next = null;
//         }
//         converter.setChildConverter(first);
//         String result = converter.convert(new Object());
//         StringBuilder expected = new StringBuilder("transformed:");
//         for (int i = 0; i < 100; i++) {
//             expected.append('A');
//         }
//         assertEquals(expected.toString(), result);
//     }

//     @Test
//     void convert_nullEvent_transformDereferencesEvent_NPE() {
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 // deliberately dereference the event to provoke NPE
//                 return event.toString() + ":" + in;
//             }
//         };
//         // No child converters – the loop is skipped.
//         converter.setChildConverter(null);
//         assertThrows(NullPointerException.class, () -> converter.convert(null));
//     }

//     @Test
//     void convert_childWriteThrowsNPE_propagatesException() {
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return "transformed:" + in;
//             }
//         };
//         // child throws NPE from its write method
//         doThrow(new NullPointerException("intentional")).when(childMock1).write(any(StringBuilder.class), any());
//         childMock1.next = null;
//         converter.setChildConverter(childMock1);
//         assertThrows(NullPointerException.class, () -> converter.convert(new Object()));
//     }

//     @Test
//     void convert_childWriteThrowsIllegalArgumentException_propagates() {
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 return "transformed:" + in;
//             }
//         };
//         doThrow(new IllegalArgumentException("bad argument")).when(childMock1).write(any(StringBuilder.class), any());
//         childMock1.next = null;
//         converter.setChildConverter(childMock1);
//         assertThrows(IllegalArgumentException.class, () -> converter.convert(new Object()));
//     }

//     @Test
//     void convert_transformThrowsIllegalStateExceptionOnX() {
//         converter = new CompositeConverter<Object>() {
// 
//             @Override
//             protected String transform(Object event, String in) {
//                 if ("X".equals(in)) {
//                     throw new IllegalStateException("intermediate is X");
//                 }
//                 return "transformed:" + in;
//             }
//         };
//         // single child writes "X"
//         doAnswer(invocation -> {
//             StringBuilder sb = invocation.getArgument(0);
//             sb.append("X");
//             return null;
//         }).when(childMock1).write(any(StringBuilder.class), any());
//         childMock1.next = null;
//         converter.setChildConverter(childMock1);
//         assertThrows(IllegalStateException.class, () -> converter.convert(new Object()));
//     }
}