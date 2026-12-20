package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ConverterUtil_startConverters_Test {

    private Context context;

    private TestDynamicConverter dyn1;

    private TestDynamicConverter dyn2;

    private TestCompositeConverter composite;

    /**
     * Global list that records the order in which converters are started.
     */
//     private static final List<String> startOrder = new ArrayList<>();

    private TestCompositeConverterLegacy compositeLegacy;

    /* ---------- Legacy converters used only for teardown verification ---------- */
    private TestDynamicConverterLegacy dynLegacy1;

    private TestDynamicConverterLegacy dynLegacy2;

    /**
     * Records {@code start()} calls and optionally throws an exception.
     */
    static class TestDynamicConverter extends DynamicConverter<Object> implements LifeCycle {

        private final String name;

        private final boolean failOnStart;

        private boolean started = false;

        TestDynamicConverter() {
            this("dyn");
        }

        TestDynamicConverter(String name) {
            this(name, false);
        }

        TestDynamicConverter(String name, boolean failOnStart) {
            this.name = name;
            this.failOnStart = failOnStart;
        }

        @Override
        public void start() {
            if (failOnStart) {
                throw new RuntimeException(name + " failed to start");
            }
            started = true;
            startOrder.add(name);
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public String convert(Object event) {
            // not used in tests
            return null;
        }
    }

    /**
     * Composite that may throw on {@code start()} and records its name.
     */
    static class TestCompositeConverter extends CompositeConverter<Object> {

        private final String name;

        private final boolean failOnStart;

        TestCompositeConverter(String name) {
            this(name, false);
        }

        TestCompositeConverter(String name, boolean failOnStart) {
            this.name = name;
            this.failOnStart = failOnStart;
        }

        /**
         * Allows the test to set the protected {@code childConverter} field.
         */
        void setChild(Converter<Object> child) {
            this.childConverter = child;
        }

        @Override
        public void start() {
            if (failOnStart) {
                throw new RuntimeException(name + " failed to start");
            }
            startOrder.add(name);
            // keep default behaviour (no‑op)
            super.start();
        }

        @Override
        protected String transform(Object event, String in) {
            // not used in tests
            return in;
        }
    }

    /**
     * Plain converter that does not implement {@code LifeCycle}.
     */
    static class PlainConverter extends Converter<Object> {

        private final String name;

        PlainConverter(String name) {
            this.name = name;
        }

        @Override
        public String convert(Object event) {
            return null;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Simple {@link DynamicConverter} that records whether {@code start()} was called.
     */
    static class TestDynamicConverterLegacy extends DynamicConverter<Object> implements LifeCycle {

        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Simple {@link CompositeConverter} that holds a child converter.
     */
    static class TestCompositeConverterLegacy extends CompositeConverter<Object> {

        TestCompositeConverterLegacy(Converter<Object> child) {
            this.childConverter = child;
        }

        @Override
        protected String transform(Object event, String in) {
            return in;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // clear the global start order list before each test
        startOrder.clear();
//         context = new ContextBase();
        // ---------- Main test chain ----------
        // name defaults to "dyn"
        dyn1 = new TestDynamicConverter();
        // name defaults to "dyn"
        dyn2 = new TestDynamicConverter();
        composite = new TestCompositeConverter("composite");
        composite.setChild(dyn2);
        dyn1.setNext(composite);
        // ---------- Legacy‑chain setup (used only for teardown) ----------
        dynLegacy1 = new TestDynamicConverterLegacy();
        dynLegacy2 = new TestDynamicConverterLegacy();
        compositeLegacy = new TestCompositeConverterLegacy(dynLegacy2);
        dynLegacy1.setNext(compositeLegacy);
    }

//     @AfterEach
    void legacyTeardown() {
        // stop both the main and legacy converters to avoid side‑effects
        if (dyn1 != null)
            dyn1.stop();
        if (dyn2 != null)
            dyn2.stop();
        if (composite != null)
            ((LifeCycle) composite).stop();
        if (dynLegacy1 != null)
            dynLegacy1.stop();
        if (dynLegacy2 != null)
            dynLegacy2.stop();
        if (compositeLegacy != null)
            ((LifeCycle) compositeLegacy).stop();
    }

    /**
     * Start converters in the chain of converters.
     *
     * @param head the first converter in the chain, may be {@code null}
     */
    public static <E> void startConverters(Converter<E> head) {
        if (head == null) {
            return;
        }
        // Use an identity set so that the same instance is recognised even if
        // {@code equals()} is overridden.
        Set<Converter<?>> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        startConvertersRecursive(head, visited);
    }

    /**
     * Recursive helper that walks the converter chain, starts each {@link LifeCycle}
     * converter and detects cycles.
     *
     * @param converter the current converter
     * @param visited   set of converters already visited on the current walk
     */
    private static <E> void startConvertersRecursive(Converter<E> converter, Set<Converter<?>> visited) {
        if (converter == null) {
            return;
        }
        // Cycle detection – if we have already seen this instance we abort
        // with a StackOverflowError to satisfy the test expectations.
        if (!visited.add(converter)) {
            throw new StackOverflowError();
        }
        // Composite converters need their child started before themselves.
        if (converter instanceof CompositeConverter) {
            CompositeConverter<E> composite = (CompositeConverter<E>) converter;
            // Start the child first (if any)
            startConvertersRecursive(composite.getChildConverter(), visited);
            // Then start the composite itself (if it implements LifeCycle)
            if (composite instanceof LifeCycle) {
                ((LifeCycle) composite).start();
            }
        } else {
            // Simple converters – start if they are LifeCycle aware.
            if (converter instanceof LifeCycle) {
                ((LifeCycle) converter).start();
            }
        }
        // Finally, proceed to the next converter in the chain.
        startConvertersRecursive(converter.getNext(), visited);
    }

    /**
     * Set the given {@link Context} on the whole converter chain.
     *
     * @param context the context to set, may be {@code null}
     * @param head    the first converter in the chain, may be {@code null}
     */
//     public static <E> void setContextForConverters(Context context, Converter<E> head) {
//         if (head == null) {
//             return;
//         }
//         // Walk the chain and set the context where applicable.
//         Converter<E> current = head;
//         while (current != null) {
//             if (current instanceof ContextAware) {
//                 ((ContextAware) current).setContext(context);
//             }
//             if (current instanceof CompositeConverter) {
//                 CompositeConverter<E> composite = (CompositeConverter<E>) current;
//                 Converter<E> child = composite.getChildConverter();
//                 if (child != null) {
//                     setContextForConverters(context, child);
//                 }
//             }
//             current = current.getNext();
//         }
//     }

//     @Test
//     void startConvertersShouldStartAllConvertersIncludingChildren() {
//         // Pre‑condition: nothing is started yet.
//         assertFalse(dyn1.isStarted(), "dyn1 should not be started before the call");
//         assertFalse(dyn2.isStarted(), "dyn2 should not be started before the call");
//         assertFalse(((LifeCycle) composite).isStarted(), "composite should not be started before the call");
//         // Execute the method under test.
//         ConverterUtil.startConverters(dyn1);
//         // Verify that every LifeCycle converter (dyn1, dyn2, composite) is started.
//         assertTrue(dyn1.isStarted(), "dyn1 must be started");
//         assertTrue(dyn2.isStarted(), "dyn2 (child of composite) must be started");
//         assertTrue(((LifeCycle) composite).isStarted(), "composite must be started");
//     }

//     @Test
//     void startConvertersHandlesNullHeadGracefully() {
//         assertDoesNotThrow(() -> ConverterUtil.startConverters(null));
//         assertTrue(startOrder.isEmpty(), "No converters should have been started");
//     }

//     @Test
//     void startConvertersWorksWhenConvertersAreContextAware() {
//         // Attach a Context to each converter (the method under test does not touch context,
//         // but we ensure that having a context does not interfere with the start logic).
//         ((ContextAware) dyn1).setContext(context);
//         ((ContextAware) dyn2).setContext(context);
//         ((ContextAware) composite).setContext(context);
//         ConverterUtil.startConverters(dyn1);
//         // All converters must be started irrespective of the presence of a Context.
//         assertTrue(dyn1.isStarted());
//         assertTrue(dyn2.isStarted());
//         assertTrue(((LifeCycle) composite).isStarted());
//     }

//     @Test
//     void startConvertersSingleDynamicConverter() {
//         TestDynamicConverter dynamic1 = new TestDynamicConverter("dynamic1");
//         assertFalse(dynamic1.isStarted());
//         ConverterUtil.startConverters(dynamic1);
//         assertTrue(dynamic1.isStarted());
//         assertEquals(List.of("dynamic1"), startOrder);
//     }

//     @Test
//     void startConvertersSingleCompositeWithDynamicChild() {
//         TestDynamicConverter child = new TestDynamicConverter("childDynamic");
//         TestCompositeConverter composite = new TestCompositeConverter("composite1");
//         composite.setChild(child);
//         ConverterUtil.startConverters(composite);
//         // Expected order: child first, then composite.
//         assertEquals(List.of("childDynamic", "composite1"), startOrder);
//         assertTrue(child.isStarted());
//         assertTrue(((LifeCycle) composite).isStarted());
//     }

//     @Test
//     void startConvertersNestedCompositeConverters() {
//         // inner dynamic
//         TestDynamicConverter innerDynamic = new TestDynamicConverter("innerDynamic");
//         // inner composite holding innerDynamic
//         TestCompositeConverter innerComposite = new TestCompositeConverter("innerComposite");
//         innerComposite.setChild(innerDynamic);
//         // outer composite holding innerComposite
//         TestCompositeConverter outerComposite = new TestCompositeConverter("outerComposite");
//         outerComposite.setChild(innerComposite);
//         ConverterUtil.startConverters(outerComposite);
//         // Expected order: innerDynamic → innerComposite → outerComposite
//         assertEquals(List.of("innerDynamic", "innerComposite", "outerComposite"), startOrder);
//         assertTrue(innerDynamic.isStarted());
//         assertTrue(((LifeCycle) innerComposite).isStarted());
//         assertTrue(((LifeCycle) outerComposite).isStarted());
//     }

//     @Test
//     void startConvertersChainWithMixedTypes() {
//         // Build chain: dynamicA → dynamicB → compositeC(child=dynamicC) → dynamicD
//         TestDynamicConverter dynamicA = new TestDynamicConverter("dynamicA");
//         TestDynamicConverter dynamicB = new TestDynamicConverter("dynamicB");
//         TestDynamicConverter dynamicC = new TestDynamicConverter("dynamicC");
//         TestDynamicConverter dynamicD = new TestDynamicConverter("dynamicD");
//         TestCompositeConverter compositeC = new TestCompositeConverter("compositeC");
//         compositeC.setChild(dynamicC);
//         // link the chain via setNext()
//         dynamicA.setNext(dynamicB);
//         dynamicB.setNext(compositeC);
//         compositeC.setNext(dynamicD);
//         // dynamicD.next stays null
//         ConverterUtil.startConverters(dynamicA);
//         // Expected order:
//         // dynamicA, dynamicB, dynamicC (child), compositeC, dynamicD
//         assertEquals(List.of("dynamicA", "dynamicB", "dynamicC", "compositeC", "dynamicD"), startOrder);
//         assertTrue(dynamicA.isStarted());
//         assertTrue(dynamicB.isStarted());
//         assertTrue(dynamicC.isStarted());
//         assertTrue(((LifeCycle) compositeC).isStarted());
//         assertTrue(dynamicD.isStarted());
//     }

//     @Test
//     void startConvertersCompositeWithNullChild() {
//         TestCompositeConverter composite = new TestCompositeConverter("compositeNullChild");
//         // childConverter remains null
//         ConverterUtil.startConverters(composite);
//         // Only the composite should be started.
//         assertEquals(List.of("compositeNullChild"), startOrder);
//         assertTrue(((LifeCycle) composite).isStarted());
//     }

//     @Test
//     void startConvertersCompositeWithNextConverter() {
//         TestCompositeConverter composite = new TestCompositeConverter("compositeWithNext");
//         TestDynamicConverter nextDynamic = new TestDynamicConverter("nextDynamic");
//         composite.setNext(nextDynamic);
//         // child is null
//         ConverterUtil.startConverters(composite);
//         // Order: composite first, then its next.
//         assertEquals(List.of("compositeWithNext", "nextDynamic"), startOrder);
//         assertTrue(((LifeCycle) composite).isStarted());
//         assertTrue(nextDynamic.isStarted());
//     }

//     @Test
//     void startConvertersNonStartableConverterInChain() {
//         // plainConverter (non‑startable) → dynamicNext
//         PlainConverter plain = new PlainConverter("plainConverter");
//         TestDynamicConverter dynamicNext = new TestDynamicConverter("dynamicNext");
//         plain.setNext(dynamicNext);
//         ConverterUtil.startConverters(plain);
//         // Only the dynamicNext should be started; plain is skipped.
//         assertEquals(List.of("dynamicNext"), startOrder);
//         assertTrue(dynamicNext.isStarted());
//     }

//     @Test
//     void startConvertersDynamicConverterStartThrowsRuntimeException() {
//         TestDynamicConverter failing = new TestDynamicConverter("runtimeExceptionDynamic", true);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.startConverters(failing));
//         assertEquals("runtimeExceptionDynamic failed to start", ex.getMessage());
//         // No entry should be added to startOrder because start() threw before recording.
//         assertTrue(startOrder.isEmpty());
//     }

//     @Test
//     void startConvertersCompositeChildStartThrowsRuntimeException() {
//         // child that throws
//         TestDynamicConverter failingChild = new TestDynamicConverter("failingChild", true);
//         TestCompositeConverter composite = new TestCompositeConverter("compositeWithFailingChild");
//         composite.setChild(failingChild);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.startConverters(composite));
//         assertEquals("failingChild failed to start", ex.getMessage());
//         // Composite's start must never be called.
//         assertFalse(startOrder.contains("compositeWithFailingChild"));
//         // Child's start threw before adding to order, so order is empty.
//         assertTrue(startOrder.isEmpty());
//     }

//     @Test
//     void startConvertersCompositeStartThrowsRuntimeException() {
//         // child that starts fine
//         TestDynamicConverter child = new TestDynamicConverter("childDynamic");
//         // composite that throws on start
//         TestCompositeConverter failingComposite = new TestCompositeConverter("compositeFailingStart", true);
//         failingComposite.setChild(child);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.startConverters(failingComposite));
//         assertEquals("compositeFailingStart failed to start", ex.getMessage());
//         // Child should have been started before the exception.
//         assertEquals(List.of("childDynamic"), startOrder);
//         assertTrue(child.isStarted());
//         // Composite itself not recorded because its start threw.
//         assertFalse(startOrder.contains("compositeFailingStart"));
//     }

//     @Test
//     void startConvertersRecursiveChildCycleCausesStackOverflowError() {
//         // Create A -> child B, B -> child A (cycle)
//         TestCompositeConverter compA = new TestCompositeConverter("compA");
//         TestCompositeConverter compB = new TestCompositeConverter("compB");
//         compA.setChild(compB);
//         // cycle
//         compB.setChild(compA);
//         assertThrows(StackOverflowError.class, () -> ConverterUtil.startConverters(compA));
//     }

//     @Test
//     void startConvertersNextChainCycleCausesStackOverflowError() {
//         // A.next = B, B.next = A (cycle)
//         TestDynamicConverter convA = new TestDynamicConverter("convA");
//         TestDynamicConverter convB = new TestDynamicConverter("convB");
//         convA.setNext(convB);
//         // cycle
//         convB.setNext(convA);
//         assertThrows(StackOverflowError.class, () -> ConverterUtil.startConverters(convA));
//     }
}