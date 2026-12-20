package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CanonicalHostNamePropertyDefiner_getPropertyValue_Test {

    /**
     * The class under test
     */
    private CanonicalHostNamePropertyDefiner definer;

    /**
     * Mocked Logback context that will be supplied to the definer
     */
    @Mock
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test; the context can be changed inside a test if needed.
        definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
    }

    private static Stream<Arguments> stringResultProvider() {
        return Stream.of(// empty string
        Arguments.of("", ""), // leading/trailing whitespace
        Arguments.of("  my host  ", "  my host  "), // Unicode characters
        Arguments.of("mŷ-høst.例子.测试", "mŷ-høst.例子.测试"));
    }

    @Test
    void getPropertyValue_returnsCanonicalHostNameFromNetworkAddressUtil() {
        // GIVEN – a mocked construction of NetworkAddressUtil that will return a known host name
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            // Verify that the constructor receives the same context we set on the definer
            assertEquals(1, ctx.arguments().size(), "NetworkAddressUtil should be constructed with exactly one argument");
            assertEquals(mockContext, ctx.arguments().get(0), "NetworkAddressUtil must be constructed with the definer's context");
            // Stub the method that the definer delegates to
            when(mock.safelyGetCanonicalLocalHostName()).thenReturn("my-canonical-host");
        })) {
            // WHEN – the method under test is invoked
            String result = definer.getPropertyValue();
            // THEN – the result should be the stubbed host name
            assertEquals("my-canonical-host", result, "getPropertyValue() should return the value supplied by NetworkAddressUtil");
            // Additionally verify that exactly one instance of NetworkAddressUtil was created
            assertEquals(1, mocked.constructed().size(), "Exactly one NetworkAddressUtil instance should be constructed");
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_nullContext_returnsNullFromUtility() {
        // simulate missing context
        definer.setContext(null);
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            assertEquals(1, ctx.arguments().size());
            assertNull(ctx.arguments().get(0), "Constructor should receive a null context");
            when(mock.safelyGetCanonicalLocalHostName()).thenReturn(null);
        })) {
            String result = definer.getPropertyValue();
            assertNull(result, "When context is null and utility returns null, result should be null");
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_utilityReturnsNull_propagatesNull() {
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(null))) {
            String result = definer.getPropertyValue();
            assertNull(result, "Null from safelyGetCanonicalLocalHostName() must be propagated");
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_utilityThrowsRuntimeException_propagates() {
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(new RuntimeException("simulated failure")))) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> definer.getPropertyValue(), "RuntimeException should bubble up unchanged");
            assertEquals("simulated failure", ex.getMessage());
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @ParameterizedTest(name = "{index}: returns \"{0}\"")
    @MethodSource("stringResultProvider")
    void getPropertyValue_variousStringResults(String stubbed, String expected) {
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(stubbed))) {
            String result = definer.getPropertyValue();
            assertEquals(expected, result, "The method should return the exact string supplied by the utility");
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_securityExceptionFallback_returnsConstant() {
        // The real NetworkAddressUtil catches SecurityException internally and returns
        // "UNKNOWN_LOCALHOST". We simulate that behaviour by stubbing the return value.
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("UNKNOWN_LOCALHOST"))) {
            String result = definer.getPropertyValue();
            assertEquals("UNKNOWN_LOCALHOST", result, "When a SecurityException occurs, the fallback constant must be returned");
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_multipleCalls_consistentResult() {
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("my-host.example.com"))) {
            String first = definer.getPropertyValue();
            String second = definer.getPropertyValue();
            assertEquals("my-host.example.com", first);
            assertEquals(first, second, "Repeated calls should return the same value");
            assertEquals(1, mocked.constructed().size(), "Only one NetworkAddressUtil instance should be created across calls");
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_concurrentAccess_returnsConsistentResult() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch ready = new CountDownLatch(THREAD_COUNT);
        CountDownLatch start = new CountDownLatch(1);
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("my-host.example.com"))) {
            Callable<String> task = () -> {
                // signal ready
                ready.countDown();
                // wait for the go‑signal
                start.await();
                return definer.getPropertyValue();
            };
            // Submit tasks
            var futures = Stream.generate(() -> executor.submit(task)).limit(THREAD_COUNT).toArray(Future[]::new);
            // Wait until all threads are ready
            ready.await();
            // Release them simultaneously
            start.countDown();
            // Verify all results
            for (Future<String> f : futures) {
                assertEquals("my-host.example.com", f.get(), "All concurrent invocations must return the same host name");
            }
            assertEquals(1, mocked.constructed().size(), "Only one NetworkAddressUtil instance should be constructed even under concurrency");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_constructorThrowsIllegalArgumentException_propagates() {
        // Force the constructor to throw when the supplied context is the mockContext
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            throw new IllegalArgumentException("bad context");
        })) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> definer.getPropertyValue(), "Constructor exception must propagate");
            assertEquals("bad context", ex.getMessage());
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_constructorThrowsNullPointerException_propagates() {
        // Simulate NPE from the constructor (e.g., null context not handled)
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            throw new NullPointerException("null context");
        })) {
            NullPointerException ex = assertThrows(NullPointerException.class, () -> definer.getPropertyValue(), "Constructor NullPointerException must propagate");
            assertEquals("null context", ex.getMessage());
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_utilityThrowsAssertionError_propagates() {
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(new AssertionError("assertion failed")))) {
            AssertionError err = assertThrows(AssertionError.class, () -> definer.getPropertyValue(), "AssertionError must not be caught");
            assertEquals("assertion failed", err.getMessage());
        }
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    void getPropertyValue_utilityThrowsIllegalStateException_propagates() {
        try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(new IllegalStateException("illegal state")))) {
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> definer.getPropertyValue(), "IllegalStateException must propagate unchanged");
            assertEquals("illegal state", ex.getMessage());
        }
    }
}
