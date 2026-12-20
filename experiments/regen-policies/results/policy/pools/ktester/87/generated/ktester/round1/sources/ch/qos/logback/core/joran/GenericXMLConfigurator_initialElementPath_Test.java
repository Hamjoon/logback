package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_initialElementPath_Test {

    @Mock
    private Context mockContext;

    private TestConfigurator configurator;

    /**
     * A minimal concrete implementation of the abstract {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rule associations needed for this test.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // ContextAwareBase requires a Context; provide a mock.
        configurator.setContext(mockContext);
    }

    @Test
    @DisplayName("initialElementPath() should return a non‑null ElementPath instance")
    void testInitialElementPathReturnsNonNull() {
        ElementPath path = configurator.initialElementPath();
        assertNotNull(path, "initialElementPath() must not return null");
        assertTrue(path instanceof ElementPath, "Returned object must be an ElementPath");
    }

    @Test
    @DisplayName("initialElementPath() should create a fresh ElementPath on each call")
    void testInitialElementPathCreatesNewInstanceEachCall() {
        ElementPath first = configurator.initialElementPath();
        ElementPath second = configurator.initialElementPath();
        assertNotSame(first, second, "Each invocation of initialElementPath() should produce a new ElementPath instance");
    }

    @Test
    @DisplayName("initialElementPath() returns exactly an ElementPath (no subclass/proxy)")
    void testInitialElementPathExactType() {
        ElementPath path = configurator.initialElementPath();
        assertEquals(ElementPath.class, path.getClass(), "initialElementPath() must return a concrete ElementPath, not a subclass or proxy");
    }

    @Test
    @DisplayName("Modifying one ElementPath does not affect a newly created one")
    void testIndependentMutableState() throws Exception {
        // Obtain two independent instances.
        ElementPath first = configurator.initialElementPath();
        ElementPath second = configurator.initialElementPath();
        // Use reflection to locate the internal List that stores the path elements.
        // The exact field name is not part of the public API, so we search for a List field.
        Field listField = Arrays.stream(ElementPath.class.getDeclaredFields()).filter(f -> List.class.isAssignableFrom(f.getType())).findFirst().orElseThrow(() -> new IllegalStateException("Unable to locate internal List field in ElementPath"));
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> firstList = (List<Object>) listField.get(first);
        @SuppressWarnings("unchecked")
        List<Object> secondList = (List<Object>) listField.get(second);
        // Mutate the first instance.
        firstList.add("dummy-element");
        // Verify that the second instance remains untouched.
        assertEquals(0, secondList.size(), "A newly created ElementPath must start with an empty internal list regardless of mutations on other instances");
    }

    @Test
    @DisplayName("Stress test: 1,000 successive calls all return non‑null instances")
    void testStressNonNullInstances() {
        IntStream.rangeClosed(1, 1000).forEach(i -> {
            ElementPath path = configurator.initialElementPath();
            assertNotNull(path, "Call #" + i + " returned null");
        });
    }

    @Test
    @DisplayName("Thread‑safety: each thread receives a distinct, non‑null ElementPath")
    void testThreadSafetyDistinctInstances() throws Exception {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<ElementPath>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> configurator.initialElementPath()));
            }
            Set<ElementPath> distinctSet = new HashSet<>();
            for (Future<ElementPath> f : futures) {
                ElementPath path = f.get(5, TimeUnit.SECONDS);
                assertNotNull(path, "Thread returned null ElementPath");
                assertTrue(distinctSet.add(path), "Two threads received the same ElementPath instance (reference equality)");
            }
            assertEquals(threadCount, distinctSet.size(), "All threads should have produced distinct ElementPath objects");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("Thread‑safety: concurrent invocations complete without throwing exceptions")
    void testConcurrentInvocationsNoException() throws Exception {
        final int taskCount = 50;
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        try {
            List<Callable<Void>> callables = new ArrayList<>();
            for (int i = 0; i < taskCount; i++) {
                callables.add(() -> {
                    // each task calls the method a few times to increase contention
                    for (int j = 0; j < 20; j++) {
                        configurator.initialElementPath();
                    }
                    return null;
                });
            }
            List<Future<Void>> futures = executor.invokeAll(callables);
            // Ensure none of the futures completed exceptionally.
            for (Future<Void> f : futures) {
                // will re‑throw any exception that occurred inside the task
                f.get();
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
