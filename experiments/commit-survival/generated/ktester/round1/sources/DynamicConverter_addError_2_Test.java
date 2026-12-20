package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
// <-- added
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addError_2_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // mock for the internal ContextAwareBase
    mockCab;

    /**
     * A concrete subclass of the abstract {@link DynamicConverter}.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        // Minimal implementation required by FormattingConverter<E>
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        converter = new TestDynamicConverter();
        // Build a real ContextAwareBase with a proper Context (so the StatusManager is non‑null).
        // provides a StatusManager
        ContextBase context = new ContextBase();
        ContextAwareBase realCab = new ContextAwareBase(converter);
        realCab.setContext(context);
        // use the real delegate for most tests
        converter.cab = realCab;
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Helper to retrieve the internal status list from the converter's {@code cab}.
     */
    private List<Status> getStatuses() {
        StatusManager sm = converter.cab.getStatusManager();
        return sm.getCopyOfStatusList();
    }

    /* -------------------------------------------------------------
     *  Delegation tests – normal & null parameters
     * ------------------------------------------------------------- */
    private static Stream<Arguments> delegationProvider() {
        return Stream.of(Arguments.of("Conversion failed", new IllegalArgumentException("bad arg"), "normal non‑null message and exception"), Arguments.of(null, new NullPointerException("null pointer"), "null message with non‑null throwable"), Arguments.of("Missing data", null, "non‑null message with null throwable"), Arguments.of(null, null, "both parameters null"));
    }

    /* -------------------------------------------------------------
     *  Edge‑case tests – empty, whitespace, long, cause chain, subclass, after stop
     * ------------------------------------------------------------- */
    private static Stream<Arguments> edgeCaseProvider() {
        String longMsg = String.join("", Collections.nCopies(5000, "a"));
        Exception causeChain = new Exception("top", new IllegalArgumentException("root cause"));
        return Stream.of(Arguments.of("", new IllegalStateException("empty message"), "empty string message"), Arguments.of("   leading and trailing whitespace   ", null, "preserve whitespace"), Arguments.of(longMsg, new RuntimeException("large message"), "very long message"), Arguments.of("Cause chain test", causeChain, "throwable with nested cause"), Arguments.of("Subclass exception", new java.io.IOException("io error"), "subclass of Throwable"));
    }

    @Test
    void addError_delegatesToContextAwareBase() {
        // Replace the real delegate with the mock for this specific test.
        converter.cab = mockCab;
        // GIVEN
        String expectedMessage = "something went wrong";
        Throwable expectedThrowable = new IllegalStateException("boom");
        // WHEN
        converter.addError(expectedMessage, expectedThrowable);
        // THEN
        verify(mockCab, times(1)).addError(expectedMessage, expectedThrowable);
        verifyNoMoreInteractions(mockCab);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("delegationProvider")
    void addError_delegatesCorrectly(String msg, Throwable ex, String _description) {
        // WHEN
        converter.addError(msg, ex);
        // THEN
        List<Status> statuses = getStatuses();
        assertEquals(1, statuses.size(), "Exactly one status should be recorded");
        Status status = statuses.get(0);
        assertEquals(msg, status.getMessage(), "Message should be stored unchanged");
        assertSame(ex, status.getThrowable(), "Throwable should be stored unchanged");
    }

    /* -------------------------------------------------------------
     *  Multiple sequential calls – accumulation order
     * ------------------------------------------------------------- */
    @Test
    void addError_multipleCallsAccumulateInOrder() {
        // First call
        String msg1 = "First error";
        RuntimeException ex1 = new RuntimeException("first");
        converter.addError(msg1, ex1);
        // Second call
        String msg2 = "Second error";
        IllegalStateException ex2 = new IllegalStateException("second");
        converter.addError(msg2, ex2);
        // Verify accumulation
        List<Status> statuses = getStatuses();
        assertEquals(2, statuses.size(), "Two statuses should be recorded");
        Status s1 = statuses.get(0);
        assertEquals(msg1, s1.getMessage());
        assertSame(ex1, s1.getThrowable());
        Status s2 = statuses.get(1);
        assertEquals(msg2, s2.getMessage());
        assertSame(ex2, s2.getThrowable());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCaseProvider")
    void addError_edgeCases(String msg, Throwable ex, String _description) {
        // WHEN
        converter.addError(msg, ex);
        // THEN
        List<Status> statuses = getStatuses();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    @Test
    void addError_afterStopStillDelegates() {
        // GIVEN
        // invoke LifeCycle stop
        converter.stop();
        // WHEN
        String msg = "Error after stop";
        IllegalArgumentException ex = new IllegalArgumentException("after stop");
        converter.addError(msg, ex);
        // THEN
        List<Status> statuses = getStatuses();
        assertEquals(1, statuses.size());
        Status s = statuses.get(0);
        assertEquals(msg, s.getMessage());
        assertSame(ex, s.getThrowable());
    }

    /* -------------------------------------------------------------
     *  Concurrency test – 10 parallel invocations
     * ------------------------------------------------------------- */
    @Test
    void addError_concurrentInvocationsAreAllRecorded() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            futures.add(executor.submit(() -> {
                try {
                    // ensure all threads start simultaneously
                    startLatch.await();
                    String msg = "Concurrent error";
                    RuntimeException ex = new RuntimeException("thread-" + idx);
                    converter.addError(msg, ex);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion
        for (Future<?> f : futures) {
            f.get(5, TimeUnit.SECONDS);
        }
        executor.shutdownNow();
        // Verify
        List<Status> statuses = getStatuses();
        assertEquals(threadCount, statuses.size(), "All concurrent invocations should result in a status entry");
        // Ensure each throwable is unique and matches its thread index
        Set<String> seen = new HashSet<>();
        for (Status s : statuses) {
            assertEquals("Concurrent error", s.getMessage());
            Throwable t = s.getThrowable();
            assertNotNull(t);
            String threadInfo = t.getMessage();
            assertTrue(threadInfo.startsWith("thread-"));
            assertTrue(seen.add(threadInfo), "Duplicate throwable message: " + threadInfo);
        }
    }

    /* -------------------------------------------------------------
     *  Internal delegate null scenario – expect NPE
     * ------------------------------------------------------------- */
    @Test
    void addError_whenDelegateIsNull_throwsNullPointerException() throws Exception {
        // Use reflection to set the `cab` field to null, simulating corruption.
        Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, null);
        String msg = "Message when delegate is null";
        IllegalArgumentException ex = new IllegalArgumentException("delegate null");
        // The method should attempt to dereference `cab` and thus throw NPE.
        assertThrows(NullPointerException.class, () -> converter.addError(msg, ex));
    }
}
