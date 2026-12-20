package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

class ConverterUtil_startConverters_Test {

    /**
     * shared map that mimics the converter registry used by the parser
     */
    private static final Map<String, String> CONVERTER_MAP = new HashMap<>();

    /**
     * a simple {@link Context} required by the parser and converters
     */
    private static final Context CONTEXT = new ContextBase();

    /**
     * Simple composite converter – used to test the recursive branch.
     */
    public static class Converter123 extends CompositeConverter<Object> {

        @Override
        protected String transform(Object event, String in) {
            return "";
        }
    }

    /**
     * Simple dynamic converter – used to test the non‑composite branch.
     */
    public static class ConverterHello extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // changed to public to match supertype
            return "";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Register a couple of concrete test converters.
        // The names must match the ones used in the pattern strings.
        CONVERTER_MAP.put("OTT", Converter123.class.getName());
        CONVERTER_MAP.put("hello", ConverterHello.class.getName());
        // The parser ships with a default map for composite converters
        // (e.g. the “%(... )” syntax).  We add those entries so that the
        // parser can recognise composite patterns.
        CONVERTER_MAP.putAll(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);
    }

    /**
     * Walks the converter chain recursively and asserts that each element
     * implementing {@link LifeCycle} is started.
     */
    private void assertAllStarted(Converter<?> root) {
        Converter<?> c = root;
        while (c != null) {
            if (c instanceof LifeCycle) {
                Assertions.assertTrue(((LifeCycle) c).isStarted(), "Converter " + c.getClass().getName() + " should be started");
            }
            if (c instanceof CompositeConverter) {
                CompositeConverter<?> cc = (CompositeConverter<?>) c;
                assertAllStarted(cc.childConverter);
            }
            c = c.getNext();
        }
    }

    /**
     * Helper that builds the same map used by the original test
     */
    private static java.util.Map<String, String> buildConverterMap() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        map.put("OTT", Converter123.class.getName());
        map.put("hello", ConverterHello.class.getName());
        map.putAll(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);
        return map;
    }

    /**
     * Helper to create a mock {@link DynamicConverter}.
     */
//     private static DynamicConverter<Object> mockDynamic(String id, Converter<Object> next, RuntimeException startThrows) {
//         @SuppressWarnings("unchecked")
//         DynamicConverter<Object> mock = mock(DynamicConverter.class);
//         when(mock.getNext()).thenReturn(next);
//         if (startThrows != null) {
//             doThrow(startThrows).when(mock).start();
//         } else {
//             doNothing().when(mock).start();
//         }
//         // give the mock a readable toString for debugging / verification messages
//         when(mock.toString()).thenReturn("DynamicConverterMock{id=" + id + "}");
//         return mock;
//     }

    /**
     * Helper to create a mock {@link CompositeConverter}.
     */
//     private static CompositeConverter<Object> mockComposite(String id, Converter<Object> child, Converter<Object> next, RuntimeException startThrows) throws Exception {
//         @SuppressWarnings("unchecked")
//         CompositeConverter<Object> mock = mock(CompositeConverter.class);
//         when(mock.getNext()).thenReturn(next);
//         if (startThrows != null) {
//             doThrow(startThrows).when(mock).start();
//         } else {
//             doNothing().when(mock).start();
//         }
//         // set the protected field `childConverter` via reflection
//         Field childField = CompositeConverter.class.getDeclaredField("childConverter");
//         childField.setAccessible(true);
//         childField.set(mock, child);
//         when(mock.toString()).thenReturn("CompositeConverterMock{id=" + id + "}");
//         return mock;
//     }

    /**
     * Helper to create a mock whose getNext() throws.
     */
//     private static Converter<Object> mockFaultyNext(String id, RuntimeException getterThrows) {
//         @SuppressWarnings("unchecked")
//         Converter<Object> mock = mock(Converter.class);
//         when(mock.getNext()).thenThrow(getterThrows);
//         when(mock.toString()).thenReturn("FaultyNextConverterMock{id=" + id + "}");
//         return mock;
//     }

    /**
     * Parameter source for the “happy path” groups (no exceptions).
     */
    private static Stream<Arguments> happyPathProvider() throws Exception {
        return Stream.of(// Single DynamicConverter
        Arguments.of("Single DynamicConverter", mockDynamic("1", null, null), new String[] { "DynamicConverterMock{id=1}.start()" }), // Single CompositeConverter with leaf child
        Arguments.of("Single CompositeConverter with leaf child", mockComposite("10", mockDynamic("11", null, null), null, null), new String[] { "DynamicConverterMock{id=11}.start()", "CompositeConverterMock{id=10}.start()" }), // CompositeConverter with Composite child (nested recursion)
        Arguments.of("CompositeConverter with Composite child", mockComposite("20", mockComposite("21", mockDynamic("22", null, null), null, null), null, null), new String[] { "DynamicConverterMock{id=22}.start()", "CompositeConverterMock{id=21}.start()", "CompositeConverterMock{id=20}.start()" }), // Mixed chain of converters (next links)
        Arguments.of("Mixed chain of converters (next links)", mockDynamic("30", mockComposite("31", mockDynamic("32", null, null), mockDynamic("33", null, null), null), null), new String[] { "DynamicConverterMock{id=30}.start()", "DynamicConverterMock{id=32}.start()", "CompositeConverterMock{id=31}.start()", "DynamicConverterMock{id=33}.start()" }), // CompositeConverter with null child
        Arguments.of("CompositeConverter with null child", mockComposite("40", null, null, null), new String[] { "CompositeConverterMock{id=40}.start()" }), // Chain containing both Composite and Dynamic converters with interleaved next links
        Arguments.of("Chain containing both Composite and Dynamic converters with interleaved next links", mockComposite("50", mockDynamic("51", null, null), mockDynamic("52", mockComposite("53", null, null, null), null), null), new String[] { "DynamicConverterMock{id=51}.start()", "CompositeConverterMock{id=50}.start()", "DynamicConverterMock{id=52}.start()", "CompositeConverterMock{id=53}.start()" }), // Multiple DynamicConverters in a straight chain
        Arguments.of("Multiple DynamicConverters in a straight chain", mockDynamic("100", mockDynamic("101", mockDynamic("102", null, null), null), null), new String[] { "DynamicConverterMock{id=100}.start()", "DynamicConverterMock{id=101}.start()", "DynamicConverterMock{id=102}.start()" }), // Composite whose child has its own next chain
        Arguments.of("Composite child has its own next chain", mockComposite("200", mockDynamic("201", mockDynamic("202", null, null), null), null, null), new String[] { "DynamicConverterMock{id=201}.start()", "DynamicConverterMock{id=202}.start()", "CompositeConverterMock{id=200}.start()" }), // Chain of CompositeConverters via next links
        Arguments.of("Chain of CompositeConverters via next links", mockComposite("300", mockDynamic("301", null, null), mockComposite("302", mockDynamic("303", null, null), null, null), null), new String[] { "DynamicConverterMock{id=301}.start()", "CompositeConverterMock{id=300}.start()", "DynamicConverterMock{id=303}.start()", "CompositeConverterMock{id=302}.start()" }), // Composite with null child followed by another Composite with a child
        Arguments.of("Composite with null child followed by another Composite with a child", mockComposite("400", null, mockComposite("401", mockDynamic("402", null, null), null, null), null), new String[] { "CompositeConverterMock{id=400}.start()", "DynamicConverterMock{id=402}.start()", "CompositeConverterMock{id=401}.start()" }), // Composite child that itself has a next chain and its own next sibling
        Arguments.of("Composite child that itself has a next chain and its own next sibling", mockComposite("500", mockComposite("501", mockDynamic("502", mockDynamic("503", null, null), null), null, null), mockDynamic("504", null, null), null), new String[] { "DynamicConverterMock{id=502}.start()", "DynamicConverterMock{id=503}.start()", "CompositeConverterMock{id=501}.start()", "CompositeConverterMock{id=500}.start()", "DynamicConverterMock{id=504}.start()" }), // DynamicConverter followed by Composite with null child and then another Dynamic
        Arguments.of("DynamicConverter followed by Composite with null child and then another Dynamic", mockDynamic("600", mockComposite("601", null, mockDynamic("602", null, null), null), null), new String[] { "DynamicConverterMock{id=600}.start()", "CompositeConverterMock{id=601}.start()", "DynamicConverterMock{id=602}.start()" }));
    }

    /**
     * Collects every mock (Dynamic or Composite) reachable from the head.
     */
    private static java.util.List<Object> extractAllMocks(Converter<?> head) {
        java.util.List<Object> list = new java.util.ArrayList<>();
        Converter<?> c = head;
        while (c != null) {
            list.add(c);
            if (c instanceof CompositeConverter) {
                CompositeConverter<?> cc = (CompositeConverter<?>) c;
                if (cc.childConverter != null) {
                    list.addAll(extractAllMocks(cc.childConverter));
                }
            }
            c = c.getNext();
        }
        return list;
    }

    /**
     * Finds a mock in the chain whose toString() matches the supplied value.
     */
    private static Object findMockByToString(Converter<?> head, String toString) {
        for (Object mock : extractAllMocks(head)) {
            if (mock.toString().equals(toString.replace(".start()", ""))) {
                return mock;
            }
        }
        return null;
    }

    @Test
    void startConverters_withCompositeAndDynamicConverters_allStarted() throws Exception {
        // Pattern that yields a CompositeConverter (the parentheses) that
        // contains a DynamicConverter (“hello”).
        String pattern = "hi %(%hello)";
        // Build the conversion chain exactly as the production code does.
        Parser<Object> parser = new Parser<>(pattern);
        parser.setContext(CONTEXT);
        Node node = parser.parse();
        Converter<Object> head = parser.compile(node, buildConverterMap());
        // The converters need a context before they can be started.
        ConverterUtil.setContextForConverters(CONTEXT, head);
        // ---- method under test ------------------------------------------------
        ConverterUtil.startConverters(head);
        // ------------------------------------------------------------------------
        // Verify that every LifeCycle element in the chain reports “started”.
        assertAllStarted(head);
    }

    @Test
    void startConverters_withNullHead_doesNotThrow() {
        Assertions.assertDoesNotThrow(() -> ConverterUtil.startConverters(null));
    }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("happyPathProvider")
//     void startConverters_happyPaths(String description, Converter<Object> head, String[] expectedOrder) {
//         // Act
//         ConverterUtil.startConverters(head);
//         // Verify order using InOrder
//         InOrder inOrder = inOrder(extractAllMocks(head).toArray());
//         for (String expected : expectedOrder) {
//             // each expected string is the mock's toString()
//             // find the mock with that toString()
//             Object mock = findMockByToString(head, expected);
//             assertNotNull(mock, "Mock with description " + expected + " not found in chain");
//             verify((LifeCycle) mock).start();
//             inOrder.verify((LifeCycle) mock).start();
//         }
//         // ensure no extra start() calls
//         verifyNoMoreInteractions(extractAllMocks(head).toArray());
//     }

//     @Test
//     void startConverters_dynamicStartThrows_propagatesException() {
//         DynamicConverter<Object> head = mockDynamic("1", null, new RuntimeException("dynamic start failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.startConverters(head));
//         assertEquals("dynamic start failure", ex.getMessage());
//         // start was attempted
//         verify(head).start();
//     }

//     @Test
//     void startConverters_compositeStartThrows_propagatesException() throws Exception {
//         CompositeConverter<Object> head = mockComposite("2", null, null, new IllegalStateException("composite start failure"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConverterUtil.startConverters(head));
//         assertEquals("composite start failure", ex.getMessage());
//         verify(head).start();
//     }

//     @Test
//     void startConverters_childDynamicStartThrows_propagatesException() throws Exception {
//         DynamicConverter<Object> child = mockDynamic("4", null, new RuntimeException("child start failure"));
//         CompositeConverter<Object> head = mockComposite("3", child, null, null);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.startConverters(head));
//         assertEquals("child start failure", ex.getMessage());
//         // child start should be invoked, parent start must NOT be invoked
//         verify(child).start();
//         verify(head, never()).start();
//     }

//     @Test
//     void startConverters_childCompositeStartThrowsAfterChildStarted_propagatesException() throws Exception {
//         // inner composite (id=6) with a working child (id=7)
//         CompositeConverter<Object> inner = mockComposite("6", mockDynamic("7", null, null), null, null);
//         // outer composite (id=5) whose start() throws
//         CompositeConverter<Object> outer = mockComposite("5", inner, null, new IllegalArgumentException("parent composite failure"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConverterUtil.startConverters(outer));
//         assertEquals("parent composite failure", ex.getMessage());
//         // verify child hierarchy started
//         verify(inner).start();
//         verify(((DynamicConverter<?>) inner.childConverter)).start();
//         // outer start should be attempted and throw
//         verify(outer).start();
//     }

//     @Test
//     void startConverters_nextGetterThrows_propagatesException() {
//         Converter<Object> faultyNext = mockFaultyNext("faulty", new RuntimeException("next getter failure"));
//         DynamicConverter<Object> head = mockDynamic("8", faultyNext, null);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.startConverters(head));
//         assertEquals("next getter failure", ex.getMessage());
//         // head.start() should have been called before the exception on getNext()
//         verify(head).start();
//     }

//     @Test
//     void startConverters_compositeNullChildStartThrows_propagatesException() throws Exception {
//         CompositeConverter<Object> head = mockComposite("9", null, null, new RuntimeException("composite null child start failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.startConverters(head));
//         assertEquals("composite null child start failure", ex.getMessage());
//         verify(head).start();
//     }

    @Test
    void startConverters_nullHead_doesNotThrow() {
        assertDoesNotThrow(() -> ConverterUtil.startConverters(null));
    }
}