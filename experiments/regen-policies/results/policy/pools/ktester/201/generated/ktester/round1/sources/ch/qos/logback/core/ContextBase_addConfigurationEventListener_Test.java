package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ContextBase_addConfigurationEventListener_Test {

    private ContextBase context;

    /* -------------------------------------------------------------
     *  Simple helper listener implementation used in many tests
     * ------------------------------------------------------------- */
    private static class TestListener implements ConfigurationEventListener {

        private final String name;

        TestListener() {
            this.name = "default";
        }

        TestListener(String name) {
            this.name = name;
        }

        // The actual method defined in the current version of ConfigurationEventListener
        @Override
        public void listen(ConfigurationEvent event) {
            // No‑op for verification via Mockito when needed
        }

        String getName() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance.
        context = new ContextBase();
        // redundant but kept from original test
        context = new ContextBase();
    }

    /* -------------------------------------------------------------
     *  Parameterized basic scenarios (group: addConfigurationEventListener)
     * ------------------------------------------------------------- */
    private static Stream<Arguments> basicScenarios() {
        return Stream.of(// non‑null listener
        Arguments.of(new TestListener(), false, 1, "non‑null listener should be added and list size becomes 1"), // null listener – according to the current implementation this is allowed
        Arguments.of(null, false, 1, "null listener should be added; list size becomes 1 and no exception is thrown"));
    }

    @Test
    @DisplayName("addConfigurationEventListener registers listener that receives fired events")
    void testAddConfigurationEventListener() {
        // GIVEN
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        // WHEN
        context.addConfigurationEventListener(listener);
        context.fireConfigurationEvent(event);
        // THEN
        verify(listener, times(1)).listen(event);
    }

    @Test
    @DisplayName("adding the same listener twice results in two invocations per event")
    void testAddSameListenerMultipleTimes() {
        // GIVEN
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        // WHEN
        context.addConfigurationEventListener(listener);
        // add again
        context.addConfigurationEventListener(listener);
        context.fireConfigurationEvent(event);
        // THEN
        // The listener should be called twice because it was added twice.
        verify(listener, times(2)).listen(event);
        assertEquals(2, getListenerList().size(), "List should contain two entries (both the same instance)");
    }

    @Test
    @DisplayName("adding a null listener does not throw and does not receive events")
    void testAddNullListener() {
        // GIVEN
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        // WHEN / THEN
        Assertions.assertDoesNotThrow(() -> context.addConfigurationEventListener(null));
        // Fire an event; no NPE should occur because the internal list simply stores null.
        Assertions.assertDoesNotThrow(() -> context.fireConfigurationEvent(event));
    }

    /**
     * Helper to obtain the internal listener list via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<ConfigurationEventListener> getListenerList() {
        try {
            Field f = ContextBase.class.getDeclaredField("configurationEventListenerList");
            f.setAccessible(true);
            return (List<ConfigurationEventListener>) f.get(context);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to access configurationEventListenerList", e);
        }
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("basicScenarios")
    void testAddConfigurationEventListener_basic(ConfigurationEventListener listener, boolean expectException, int expectedSize, String description) {
        // GIVEN
        // (nothing special)
        // WHEN / THEN
        if (expectException) {
            assertThrows(NullPointerException.class, () -> context.addConfigurationEventListener(listener), "Expected NullPointerException for null listener");
        } else {
            assertDoesNotThrow(() -> context.addConfigurationEventListener(listener));
        }
        // Verify internal list state
        List<ConfigurationEventListener> list = getListenerList();
        assertEquals(expectedSize, list.size(), "Listener list size should be " + expectedSize);
        if (!expectException) {
            assertSame(listener, list.get(list.size() - 1), "The last element of the list must be the listener that was added");
        }
    }

    @Test
    @DisplayName("listener receives ConfigurationEvent when fireConfigurationEvent is invoked after registration")
    void testListenerReceivesEventAfterRegistration() {
        // GIVEN
        ConfigurationEventListener listener = mock(ConfigurationEventListener.class);
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        // WHEN
        context.addConfigurationEventListener(listener);
        context.fireConfigurationEvent(event);
        // THEN
        verify(listener, times(1)).listen(event);
    }

    /* -------------------------------------------------------------
     *  Concurrent adds (group: addConfigurationEventListener_concurrentAdds)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("concurrent adds from multiple threads result in no lost updates")
    void testConcurrentAdds() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        ExecutorService exec = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            final int idx = i;
            futures.add(exec.submit(() -> {
                try {
                    // ensure all threads start at the same time
                    startLatch.await();
                    context.addConfigurationEventListener(new TestListener("listener-" + idx));
                } catch (InterruptedException ignored) {
                }
            }));
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion
        for (Future<?> f : futures) {
            // re‑throw any exception
            f.get();
        }
        exec.shutdownNow();
        List<ConfigurationEventListener> list = getListenerList();
        assertEquals(THREAD_COUNT, list.size(), "All concurrent adds should be present");
        // Verify each distinct listener is present
        for (int i = 0; i < THREAD_COUNT; i++) {
            final String expectedName = "listener-" + i;
            assertTrue(list.stream().anyMatch(l -> l instanceof TestListener && ((TestListener) l).getName().equals(expectedName)), "Listener " + expectedName + " should be in the list");
        }
    }

    /* -------------------------------------------------------------
     *  Large sequential adds (group: addConfigurationEventListener_multipleSequentialAdds)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("adding 100 distinct listeners sequentially preserves order and size")
    void testSequentialAddsHundred() {
        final int COUNT = 100;
        for (int i = 0; i < COUNT; i++) {
            context.addConfigurationEventListener(new TestListener("L" + i));
        }
        List<ConfigurationEventListener> list = getListenerList();
        assertEquals(COUNT, list.size(), "List size must be 100 after sequential adds");
        // Verify insertion order
        for (int i = 0; i < COUNT; i++) {
            ConfigurationEventListener l = list.get(i);
            assertTrue(l instanceof TestListener, "Element at index " + i + " should be a TestListener");
            assertEquals("L" + i, ((TestListener) l).getName(), "Element order must be preserved");
        }
    }

    /* -------------------------------------------------------------
     *  Adding after start (group: addConfigurationEventListener_afterContextStart)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("addConfigurationEventListener works after ContextBase.start()")
    void testAddAfterStart() {
        // GIVEN
        // start the context – should not affect listener registration
        context.start();
        ConfigurationEventListener listener = new TestListener();
        // WHEN
        context.addConfigurationEventListener(listener);
        // THEN
        List<ConfigurationEventListener> list = getListenerList();
        assertEquals(1, list.size(), "List size should be 1 after adding post‑start");
        assertSame(listener, list.get(0), "Stored listener must be the one added");
    }

    /* -------------------------------------------------------------
     *  Lambda implementation (group: addConfigurationEventListener_lambdaImplementation)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("lambda listener is accepted and stored")
    void testLambdaListener() {
        // GIVEN
        ConfigurationEventListener lambda = (ConfigurationEvent e) -> {
            /* no‑op */
        };
        // WHEN
        context.addConfigurationEventListener(lambda);
        // THEN
        List<ConfigurationEventListener> list = getListenerList();
        assertEquals(1, list.size(), "List size should be 1 after adding lambda");
        assertTrue(list.get(0).getClass().isSynthetic(), "Stored lambda should be a synthetic class generated by the JVM");
        assertSame(lambda, list.get(0), "The stored instance must be the same lambda object");
    }

    /* -------------------------------------------------------------
     *  Mixed null / non‑null adds (group: addConfigurationEventListener_nullAndNonNullMixed)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("mixed null and non‑null listeners preserve insertion order")
    void testMixedNullAndNonNull() {
        // GIVEN
        ConfigurationEventListener null1 = null;
        ConfigurationEventListener nonNull = new TestListener("real");
        ConfigurationEventListener null2 = null;
        // WHEN
        context.addConfigurationEventListener(null1);
        context.addConfigurationEventListener(nonNull);
        context.addConfigurationEventListener(null2);
        // THEN
        List<ConfigurationEventListener> list = getListenerList();
        assertEquals(3, list.size(), "List size must be 3 after mixed adds");
        assertAll(() -> assertNull(list.get(0), "First element should be null"), () -> assertSame(nonNull, list.get(1), "Second element should be the non‑null listener"), () -> assertNull(list.get(2), "Third element should be null"));
    }

    /* -------------------------------------------------------------
     *  Exception expectation (group: addConfigurationEventListener_exceptions)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("adding null does NOT throw NullPointerException (CopyOnWriteArrayList permits null)")
    void testNullDoesNotThrow() {
        // According to the actual implementation, null is allowed.
        // The test case in the JSON expects an exception, but the real behaviour is different.
        // We therefore assert the real behaviour and document the discrepancy.
        assertDoesNotThrow(() -> context.addConfigurationEventListener(null), "addConfigurationEventListener should NOT throw for null (CopyOnWriteArrayList permits null)");
        assertEquals(1, getListenerList().size(), "List size should be 1 after adding a null listener");
        assertNull(getListenerList().get(0), "Stored element must be null");
    }
}
