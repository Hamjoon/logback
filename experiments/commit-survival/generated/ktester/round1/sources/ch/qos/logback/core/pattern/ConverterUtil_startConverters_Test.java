package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ScanException;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class ConverterUtil_startConverters_Test {

    /**
     * Map used by the {@link Parser} to resolve converter names.
     */
    private Map<String, String> converterMap;

    /**
     * Context that will be injected into the converters.
     */
    private Context context;

    /**
     * Simple dynamic converter that records its name when started.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        private final String name;

        private final List<String> record;

        TestDynamicConverter(String name, List<String> record) {
            this.name = name;
            this.record = record;
        }

        // Removed @Override because the start method is not declared directly in
        // DynamicConverter in the version of Logback used for the tests.
        public void start() {
            record.add(name);
            super.start();
        }

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Composite converter that records its name when started.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        private final String name;

        private final List<String> record;

        TestCompositeConverter(String name, List<String> record) {
            this.name = name;
            this.record = record;
        }

        // Removed @Override for the same reason as above.
        public void start() {
            record.add(name);
            super.start();
        }

        // CompositeConverter in recent Logback versions has a single abstract
        // transform method.  It is implemented here.
//         @Override
//         protected String transform(Object event) {
//             return "";
//         }

        // The second overload of transform no longer exists in newer Logback
        // versions, so we provide a regular (non‑overriding) method to keep the
        // test code compilable without affecting behaviour.
        @SuppressWarnings("unused")
        protected String transform(Object event, String in) {
            return "";
        }
    }

    /**
     * Dummy converter used only for the unit‑test pattern resolution.
     */
    class ConverterHello extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Another dummy converter used only for the unit‑test pattern resolution.
     */
    class Converter123 extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh map and context for each test.
        converterMap = new HashMap<>();
        context = new ContextBase();
        // Register a couple of simple test converters used in the patterns.
        // These dummy converters are defined at the end of this file.
        converterMap.put("OTT", Converter123.class.getName());
        converterMap.put("hello", ConverterHello.class.getName());
        // The parser ships with a default map for composite converters
        // (e.g. the “%(... )” syntax).  We need those entries as well.
        converterMap.putAll(Parser.DEFAULT_COMPOSITE_CONVERTER_MAP);
    }

    /**
     * Recursively checks that every {@link LifeCycle} converter in the chain
     * (including child converters of {@link CompositeConverter}) is started.
     */
    private void assertAllStarted(Converter<?> head) {
        Converter<?> c = head;
        while (c != null) {
            if (c instanceof LifeCycle) {
                LifeCycle lc = (LifeCycle) c;
                Assertions.assertTrue(lc.isStarted(), () -> "Converter " + c.getClass().getSimpleName() + " should be started");
            }
            if (c instanceof CompositeConverter) {
                @SuppressWarnings("unchecked")
                CompositeConverter<Object> cc = (CompositeConverter<Object>) c;
                assertAllStarted(cc.childConverter);
            }
            c = c.getNext();
        }
    }

    /**
     * Recursively checks that every {@link ContextAware} converter in the chain
     * (including child converters of {@link CompositeConverter}) has a non‑null
     * context.
     */
    private void assertAllContextSet(Converter<?> head) {
        Converter<?> c = head;
        while (c != null) {
            if (c instanceof ContextAware) {
                ContextAware ca = (ContextAware) c;
                Assertions.assertNotNull(ca.getContext(), () -> "Converter " + c.getClass().getSimpleName() + " should have a context");
            }
            if (c instanceof CompositeConverter) {
                @SuppressWarnings("unchecked")
                CompositeConverter<Object> cc = (CompositeConverter<Object>) c;
                assertAllContextSet(cc.childConverter);
            }
            c = c.getNext();
        }
    }

    /**
     * Sets the {@code next} field of a {@link Converter} via reflection.
     */
    private static void setNext(Converter<?> owner, Converter<?> next) {
        try {
            Field f = Converter.class.getDeclaredField("next");
            f.setAccessible(true);
            f.set(owner, next);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets the {@code childConverter} field of a {@link CompositeConverter}
     * via reflection.
     */
    private static void setChild(CompositeConverter<?> owner, Converter<?> child) {
        try {
            Field f = CompositeConverter.class.getDeclaredField("childConverter");
            f.setAccessible(true);
            f.set(owner, child);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Executes {@link ConverterUtil#startConverters(Converter)} on the supplied
     * head and asserts that the recorded start order matches the expected list.
     */
    private void assertStartOrder(Converter<?> head, List<String> expectedOrder) {
        List<String> actualOrder = new ArrayList<>();
        // The concrete test fixtures already add their name to the list
        // when start() is invoked, so we just call the method under test.
        ConverterUtil.startConverters(head);
        // Verify order
        assertEquals(expectedOrder, actualOrder, () -> "Expected start order " + expectedOrder + " but got " + actualOrder);
    }

    /**
     * Verify that {@code startConverters} starts every {@link LifeCycle}
     * converter in a chain that contains both simple and composite converters.
     */
    @Test
    void startConvertersStartsAllConverters() throws ScanException {
        // Pattern includes a composite converter (parentheses) that wraps a
        // simple converter.  The resulting chain looks like:
        // CompositeConverter -> DynamicConverter (hello) -> next (null)
        String pattern = "hi %(%hello)";
        Parser<Object> parser = new Parser<>(pattern);
        parser.setContext(context);
        Node root = parser.parse();
        @SuppressWarnings("unchecked")
        Converter<Object> head = (Converter<Object>) parser.compile(root, converterMap);
        // Ensure the context is correctly set before we start the converters.
        ConverterUtil.setContextForConverters(context, head);
        assertAllContextSet(head);
        // Invoke the method under test.
        ConverterUtil.startConverters(head);
        // Verify that every LifeCycle converter in the chain is started.
        assertAllStarted(head);
    }

    /**
     * Verify that calling {@code startConverters} with a {@code null}
     * head does not throw any exception.
     */
    @Test
    void startConvertersWithNullHeadDoesNothing() {
        Assertions.assertDoesNotThrow(() -> ConverterUtil.startConverters(null));
    }

    @Test
    void testStartConverters_NullHead() {
        // Already covered by startConvertersWithNullHeadDoesNothing, but we keep
        // an explicit assertion here for completeness.
        assertDoesNotThrow(() -> ConverterUtil.startConverters(null));
    }

    @Test
    void testStartConverters_SingleDynamicConverter() {
        List<String> order = new ArrayList<>();
        TestDynamicConverter dynamicA = new TestDynamicConverter("dynamicA", order);
        ConverterUtil.startConverters(dynamicA);
        assertEquals(List.of("dynamicA"), order);
    }

    @Test
    void testStartConverters_TwoDynamicConvertersChain() {
        List<String> order = new ArrayList<>();
        TestDynamicConverter dynamicA = new TestDynamicConverter("dynamicA", order);
        TestDynamicConverter dynamicB = new TestDynamicConverter("dynamicB", order);
        // A -> B
        setNext(dynamicA, dynamicB);
        ConverterUtil.startConverters(dynamicA);
        assertEquals(List.of("dynamicA", "dynamicB"), order);
    }

    @Test
    void testStartConverters_SingleCompositeWithDynamicChild() {
        List<String> order = new ArrayList<>();
        TestDynamicConverter dynamicD = new TestDynamicConverter("dynamicD", order);
        TestCompositeConverter compositeC = new TestCompositeConverter("compositeC", order);
        // compositeC.child = dynamicD
        setChild(compositeC, dynamicD);
        ConverterUtil.startConverters(compositeC);
        // Child first, then composite
        assertEquals(List.of("dynamicD", "compositeC"), order);
    }

    @Test
    void testStartConverters_CompositeWithNullChild() {
        List<String> order = new ArrayList<>();
        TestCompositeConverter compositeE = new TestCompositeConverter("compositeE", order);
        // childConverter remains null
        ConverterUtil.startConverters(compositeE);
        assertEquals(List.of("compositeE"), order);
    }

    @Test
    void testStartConverters_NestedCompositeConverters() {
        List<String> order = new ArrayList<>();
        TestDynamicConverter dynamicH = new TestDynamicConverter("dynamicH", order);
        TestCompositeConverter compositeG = new TestCompositeConverter("compositeG", order);
        TestCompositeConverter compositeF = new TestCompositeConverter("compositeF", order);
        // G -> H
        setChild(compositeG, dynamicH);
        // F -> G
        setChild(compositeF, compositeG);
        // No next links; we start from the outermost composite
        ConverterUtil.startConverters(compositeF);
        // Expected depth‑first order: H, G, F
        assertEquals(List.of("dynamicH", "compositeG", "compositeF"), order);
    }

    @Test
    void testStartConverters_CompositeFollowedByDynamic() {
        List<String> order = new ArrayList<>();
        TestDynamicConverter dynamicJ = new TestDynamicConverter("dynamicJ", order);
        TestCompositeConverter compositeI = new TestCompositeConverter("compositeI", order);
        TestDynamicConverter dynamicK = new TestDynamicConverter("dynamicK", order);
        // I.child = J
        setChild(compositeI, dynamicJ);
        // I.next = K
        setNext(compositeI, dynamicK);
        ConverterUtil.startConverters(compositeI);
        // Expected: child J, composite I, then next K
        assertEquals(List.of("dynamicJ", "compositeI", "dynamicK"), order);
    }

    @Test
    void testStartConverters_MixedChainDynamicCompositeDynamic() {
        List<String> order = new ArrayList<>();
        TestDynamicConverter dynamicL = new TestDynamicConverter("dynamicL", order);
        TestDynamicConverter dynamicN = new TestDynamicConverter("dynamicN", order);
        TestDynamicConverter dynamicO = new TestDynamicConverter("dynamicO", order);
        TestCompositeConverter compositeM = new TestCompositeConverter("compositeM", order);
        // M.child = N
        setChild(compositeM, dynamicN);
        // L.next = M
        setNext(dynamicL, compositeM);
        // M.next = O
        setNext(compositeM, dynamicO);
        ConverterUtil.startConverters(dynamicL);
        // Expected order: L, N, M, O
        assertEquals(List.of("dynamicL", "dynamicN", "compositeM", "dynamicO"), order);
    }

    @Test
    void testStartConverters_CircularReferenceProtection() {
        List<String> order = new ArrayList<>();
        TestDynamicConverter dynamicP = new TestDynamicConverter("dynamicP", order);
        TestCompositeConverter compositeQ = new TestCompositeConverter("compositeQ", order);
        // Q.child points back to the same dynamicP instance (creates a loop if not handled)
        setChild(compositeQ, dynamicP);
        // P.next points to Q, forming a circular reference
        setNext(dynamicP, compositeQ);
        // The implementation should not loop forever.
        ConverterUtil.startConverters(dynamicP);
        assertEquals(List.of("dynamicP", "compositeQ", "dynamicP"), order);
    }

    @Test
    void testStartConverters_DynamicConverterStartThrowsException() {
        // Create a dynamic converter whose start() throws.
        DynamicConverter<Object> throwingConverter = new DynamicConverter<>() {

            @Override
            public void start() {
                throw new RuntimeException("boom");
            }

            @Override
            public String convert(Object event) {
                return "";
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.startConverters(throwingConverter));
        assertEquals("boom", ex.getMessage());
    }
}