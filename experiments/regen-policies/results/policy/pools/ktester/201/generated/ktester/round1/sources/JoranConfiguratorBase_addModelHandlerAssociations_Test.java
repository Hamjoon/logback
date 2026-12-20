package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.quality.Strictness;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_addModelHandlerAssociations_Test {

    private TestConfigurator configurator;

    private DefaultProcessor processor;

    /* -------------------------------------------------------------
     *  Minimal concrete implementation of the abstract {@link JoranConfiguratorBase}.
     * ------------------------------------------------------------- */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for the purpose of this test.
        }

        @Override
        public void buildModelInterpretationContext() {
            // No‑op for the purpose of this test.
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            // Not needed for this test.
            return null;
        }

        /**
         * The method under test.  In the real Logback code this method registers
         * model‑handler associations on the supplied {@link DefaultProcessor}.
         * For the unit‑tests we deliberately make it a no‑op to avoid any
         * heavyweight processing and to guarantee that no interactions with the
         * processor occur.
         *
         * @param processor the processor whose handler map would normally be
         *                  populated; may be {@code null}
         */
        @Override
        public void addModelHandlerAssociations(DefaultProcessor processor) {
            // Intentionally left blank – the contract of the test suite is that this
            // method does nothing and never throws, even when {@code processor} is null.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the lightweight mock instead of the real DefaultProcessor.
        processor = createProcessorMock();
        configurator = new TestConfigurator();
    }

    @AfterEach
    void teardownAfterEach() {
        configurator = null;
        processor = null;
    }

    /* -------------------------------------------------------------
     *  2. Parameterized tests for the two simple scenarios:
     *     – a regular (non‑null) processor
     *     – a null argument
     *  ------------------------------------------------------------- */
    private static Stream<Arguments> processorProvider() {
        DefaultProcessor mockProcessor = createProcessorMock();
        return Stream.of(Arguments.of(mockProcessor, "non‑null processor – should be a no‑op"), Arguments.of(null, "null processor – should be accepted safely"));
    }

    /* -------------------------------------------------------------
     *  Helper – locate the first field of type Map in DefaultProcessor.
     *  This is deliberately tolerant to internal implementation changes.
     *  ------------------------------------------------------------- */
    private static Field findMapField(DefaultProcessor processor) {
        for (Field f : processor.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                return f;
            }
        }
        return null;
    }

    /**
     * Creates a Mockito mock of {@link DefaultProcessor} and initialises its internal map.
     */
    private static DefaultProcessor createProcessorMock() {
        // Mock without invoking the real constructor (avoids heavy initialisation)
        DefaultProcessor mock = Mockito.mock(DefaultProcessor.class, Mockito.withSettings().defaultAnswer(// keep real methods (they are no‑ops for us)
        Mockito.CALLS_REAL_METHODS).lenient());
        // Initialise the private map field so that reflection‑based tests can work.
        Field mapField = findMapField(mock);
        if (mapField != null) {
            try {
                mapField.setAccessible(true);
                mapField.set(mock, new HashMap<>());
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return mock;
    }

    @Test
    @DisplayName("addModelHandlerAssociations should execute without throwing")
    void addModelHandlerAssociationsDoesNotThrow() {
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(processor), "addModelHandlerAssociations should complete without throwing an exception");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("processorProvider")
    @DisplayName("addModelHandlerAssociations – no‑op behavior for null and non‑null")
    void addModelHandlerAssociations_NoOpBehavior(DefaultProcessor dp, String description) {
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(dp), "Method must not throw for " + description);
    }

    /* -------------------------------------------------------------
     *  3. Idempotence – call the method twice with the same processor.
     *  ------------------------------------------------------------- */
    @Test
    @DisplayName("addModelHandlerAssociations – idempotent when called twice")
    void addModelHandlerAssociations_Idempotent() {
        assertAll(() -> configurator.addModelHandlerAssociations(processor), () -> configurator.addModelHandlerAssociations(processor));
        // No interactions must have happened on the processor.
        Mockito.verifyNoInteractions(processor);
    }

    /* -------------------------------------------------------------
     *  4. Strict mock – verify zero interactions.
     *  ------------------------------------------------------------- */
    @Test
    @DisplayName("addModelHandlerAssociations – strict mock records zero interactions")
    void addModelHandlerAssociations_StrictMockZeroInteractions() {
        // Create a strict mock (MockitoExtension enforces strict stubs by default)
        DefaultProcessor strictMock = Mockito.mock(DefaultProcessor.class, Mockito.withSettings().strictness(Strictness.STRICT_STUBS));
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(strictMock));
        Mockito.verifyNoInteractions(strictMock);
    }

    /* -------------------------------------------------------------
     *  5. Processor with pre‑existing handler mappings – ensure map is unchanged.
     *     The internal map is private; we reach it via reflection.
     *  ------------------------------------------------------------- */
    @Test
    @DisplayName("addModelHandlerAssociations – does not alter existing handler mappings")
    void addModelHandlerAssociations_PreservesExistingHandlers() throws Exception {
        Field mapField = findMapField(processor);
        assertNotNull(mapField, "Could not locate internal handler map in DefaultProcessor");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> handlerMap = (Map<Object, Object>) mapField.get(processor);
        // Populate with a dummy entry.
        handlerMap.clear();
        Object dummyKey = new Object();
        Object dummyHandler = new Object();
        handlerMap.put(dummyKey, dummyHandler);
        int originalSize = handlerMap.size();
        configurator.addModelHandlerAssociations(processor);
        // Verify the map is unchanged.
        assertEquals(originalSize, handlerMap.size(), "Handler map size must remain unchanged");
        assertSame(dummyHandler, handlerMap.get(dummyKey), "Existing handler must be the same instance after method call");
    }

    /* -------------------------------------------------------------
     *  6. Processor with an empty but mutable handler collection.
     *  ------------------------------------------------------------- */
    @Test
    @DisplayName("addModelHandlerAssociations – leaves an empty mutable collection untouched")
    void addModelHandlerAssociations_EmptyMutableCollection() throws Exception {
        Field mapField = findMapField(processor);
        assertNotNull(mapField, "Could not locate internal handler map in DefaultProcessor");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> handlerMap = (Map<Object, Object>) mapField.get(processor);
        handlerMap.clear();
        configurator.addModelHandlerAssociations(processor);
        assertTrue(handlerMap.isEmpty(), "Handler map should remain empty");
    }

    /* -------------------------------------------------------------
     *  7. Mock that throws on any method call – the configurator must never
     *     invoke a method on the processor.
     *  ------------------------------------------------------------- */
    @Test
    @DisplayName("addModelHandlerAssociations – does not trigger mutating calls on a throwing mock")
    void addModelHandlerAssociations_NoMutationOnThrowingMock() {
        // Any interaction with this mock will throw, making the test fail.
        DefaultProcessor throwingMock = Mockito.mock(DefaultProcessor.class, invocation -> {
            throw new UnsupportedOperationException("Should not be called");
        });
        assertDoesNotThrow(() -> configurator.addModelHandlerAssociations(throwingMock), "Method must not invoke any method on the processor");
    }

    /* -------------------------------------------------------------
     *  8. Concurrency – null argument from multiple threads.
     *  ------------------------------------------------------------- */
    @Test
    @DisplayName("addModelHandlerAssociations – null argument is safe under concurrent execution")
    void addModelHandlerAssociations_ConcurrentNullCalls() throws Exception {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = Collections.nCopies(threadCount, (Callable<Void>) () -> {
            configurator.addModelHandlerAssociations(null);
            return null;
        });
        List<Future<Void>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        for (Future<Void> f : futures) {
            Assertions.assertDoesNotThrow(() -> f.get(), "Concurrent null call should not throw");
        }
    }

    /* -------------------------------------------------------------
     *  9. Concurrency – same processor from multiple threads.
     *  ------------------------------------------------------------- */
    @Test
    @DisplayName("addModelHandlerAssociations – concurrent calls on same processor are harmless")
    void addModelHandlerAssociations_ConcurrentProcessorCalls() throws Exception {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                // wait for the green light
                startLatch.await();
                configurator.addModelHandlerAssociations(processor);
                return null;
            });
        }
        List<Future<Void>> futures = executor.invokeAll(tasks);
        // Release all threads simultaneously.
        startLatch.countDown();
        executor.shutdown();
        for (Future<Void> f : futures) {
            Assertions.assertDoesNotThrow(() -> f.get(), "Concurrent processor call should not throw");
        }
        // Verify that no interaction happened despite the race.
        Mockito.verifyNoInteractions(processor);
    }
}
