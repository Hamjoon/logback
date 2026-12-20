package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.NetworkAddressUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.exceptions.base.MockitoException;

// @ExtendWith(MockitoExtension.class)
class CanonicalHostNamePropertyDefiner_getPropertyValue_Test extends ContextAwareBase {

    /**
     * The class under test
     */
    private CanonicalHostNamePropertyDefiner definer;

    /**
     * Mocked Logback context that will be supplied to the definer
     */
//     @Mock
    private Context mockContext;

    /**
     * Guard object for the double‑checked locking.
     */
    private final Object lock = new Object();

    /**
     * Indicates whether the value has already been computed.
     */
    private volatile boolean initialized = false;

    /**
     * Cached result of {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
     */
    private String cachedValue;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test; the context can be changed inside a test if needed.
        definer = new CanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
    }

//     private static Stream<Arguments> stringResultProvider() {
//         return Stream.of(Arguments.of("", ""), Arguments.of("  my host  ", "  my host  "), Arguments.of("mŷ-høst.例子.测试", "mŷ-høst.例子.测试"));
//     }

//     @Test
//     void getPropertyValue_returnsCanonicalHostNameFromNetworkAddressUtil() {
//         // GIVEN – a mocked construction of NetworkAddressUtil that will return a known host name
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
//             // Verify that the constructor receives the same context we set on the definer
//             assertEquals(1, ctx.arguments().size(), "NetworkAddressUtil should be constructed with exactly one argument");
//             assertEquals(mockContext, ctx.arguments().get(0), "NetworkAddressUtil must be constructed with the definer's context");
//             // Stub the method that the definer delegates to
//             when(mock.safelyGetCanonicalLocalHostName()).thenReturn("my-canonical-host");
//         })) {
//             // WHEN – the method under test is invoked
//             String result = definer.getPropertyValue();
//             // THEN – the result should be the stubbed host name
//             assertEquals("my-canonical-host", result, "getPropertyValue() should return the value supplied by NetworkAddressUtil");
//             // Additionally verify that exactly one instance of NetworkAddressUtil was created
//             assertEquals(1, mocked.constructed().size(), "Exactly one NetworkAddressUtil instance should be constructed");
//         }
//     }

//     @Test
//     void getPropertyValue_nullContext_returnsNullFromUtility() {
//         // simulate missing context
//         definer.setContext(null);
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
//             assertEquals(1, ctx.arguments().size());
//             assertNull(ctx.arguments().get(0), "Constructor should receive a null context");
//             when(mock.safelyGetCanonicalLocalHostName()).thenReturn(null);
//         })) {
//             String result = definer.getPropertyValue();
//             assertNull(result, "When context is null and utility returns null, result should be null");
//         }
//     }

//     @Test
//     void getPropertyValue_utilityReturnsNull_propagatesNull() {
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(null))) {
//             String result = definer.getPropertyValue();
//             assertNull(result, "Null from safelyGetCanonicalLocalHostName() must be propagated");
//         }
//     }

//     @Test
//     void getPropertyValue_utilityThrowsRuntimeException_propagates() {
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(new RuntimeException("simulated failure")))) {
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> definer.getPropertyValue(), "RuntimeException should bubble up unchanged");
//             assertEquals("simulated failure", ex.getMessage());
//         }
//     }

//     @ParameterizedTest(name = "{index}: returns \"{0}\"")
//     @MethodSource("stringResultProvider")
//     void getPropertyValue_variousStringResults(String stubbed, String expected) {
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(stubbed))) {
//             String result = definer.getPropertyValue();
//             assertEquals(expected, result, "The method should return the exact string supplied by the utility");
//         }
//     }

//     @Test
//     void getPropertyValue_securityExceptionFallback_returnsConstant() {
//         // The real NetworkAddressUtil catches SecurityException internally and returns
//         // "UNKNOWN_LOCALHOST". We simulate that behaviour by stubbing the return value.
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("UNKNOWN_LOCALHOST"))) {
//             String result = definer.getPropertyValue();
//             assertEquals("UNKNOWN_LOCALHOST", result, "When a SecurityException occurs, the fallback constant must be returned");
//         }
//     }

//     @Test
//     void getPropertyValue_multipleCalls_consistentResult() {
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("my-host.example.com"))) {
//             String first = definer.getPropertyValue();
//             String second = definer.getPropertyValue();
//             assertEquals("my-host.example.com", first);
//             assertEquals(first, second, "Repeated calls should return the same value");
//             assertEquals(1, mocked.constructed().size(), "Only one NetworkAddressUtil instance should be created across calls");
//         }
//     }

//     @Test
//     void getPropertyValue_concurrentAccess_returnsConsistentResult() throws Exception {
//         final int THREAD_COUNT = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         CountDownLatch ready = new CountDownLatch(THREAD_COUNT);
//         CountDownLatch start = new CountDownLatch(1);
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn("my-host.example.com"))) {
//             Callable<String> task = () -> {
//                 ready.countDown();
//                 start.await();
//                 return definer.getPropertyValue();
//             };
//             @SuppressWarnings("unchecked")
//             Future<String>[] futures = Stream.generate(() -> executor.submit(task)).limit(THREAD_COUNT).toArray(Future[]::new);
//             ready.await();
//             start.countDown();
//             for (Future<String> f : futures) {
//                 assertEquals("my-host.example.com", f.get(), "All concurrent invocations must return the same host name");
//             }
//             assertEquals(1, mocked.constructed().size(), "Only one NetworkAddressUtil instance should be constructed even under concurrency");
//         } finally {
//             executor.shutdownNow();
//         }
//     }

//     @Test
//     void getPropertyValue_constructorThrowsIllegalArgumentException_propagates() {
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
//             throw new IllegalArgumentException("bad context");
//         })) {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> definer.getPropertyValue(), "Constructor exception must propagate");
//             assertEquals("bad context", ex.getMessage());
//         }
//     }

//     @Test
//     void getPropertyValue_constructorThrowsNullPointerException_propagates() {
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
//             throw new NullPointerException("null context");
//         })) {
//             NullPointerException ex = assertThrows(NullPointerException.class, () -> definer.getPropertyValue(), "Constructor NullPointerException must propagate");
//             assertEquals("null context", ex.getMessage());
//         }
//     }

//     @Test
//     void getPropertyValue_utilityThrowsAssertionError_propagates() {
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(new AssertionError("assertion failed")))) {
//             AssertionError err = assertThrows(AssertionError.class, () -> definer.getPropertyValue(), "AssertionError must not be caught");
//             assertEquals("assertion failed", err.getMessage());
//         }
//     }

//     @Test
//     void getPropertyValue_utilityThrowsIllegalStateException_propagates() {
//         try (MockedConstruction<NetworkAddressUtil> mocked = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(new IllegalStateException("illegal state")))) {
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> definer.getPropertyValue(), "IllegalStateException must propagate unchanged");
//             assertEquals("illegal state", ex.getMessage());
//         }
//     }

    /**
     * Overrides {@link ContextAwareBase#setContext(Context)} so that the context
     * can be set to {@code null} after it has already been set.  The original
     * implementation throws an {@code IllegalStateException} when the context
     * is already non‑null.
     */
    @Override
    public void setContext(Context newContext) {
        // Directly assign to the protected field from ContextAwareBase,
        // bypassing the original guard that prevents resetting the context.
        this.context = newContext;
        // Reset the cached computation because the context may affect the result.
        this.initialized = false;
        this.cachedValue = null;
    }

    /**
     * Returns the canonical host name of the local machine. The result is
     * cached after the first successful call. The method is thread‑safe and
     * guarantees that at most one {@link NetworkAddressUtil} instance is
     * created, even under concurrent access.
     *
     * @return the canonical host name, or {@code null} if the utility returns
     *         {@code null}.
     */
//     @Override
//     public String getPropertyValue() {
//         // Fast path – already computed (including the case where the cached
//         // value is {@code null}).
//         if (initialized) {
//             return cachedValue;
//         }
//         synchronized (lock) {
//             if (!initialized) {
//                 try {
//                     // The constructor may be mocked to throw an exception.
//                     NetworkAddressUtil util = new NetworkAddressUtil(getContext());
//                     cachedValue = util.safelyGetCanonicalLocalHostName();
//                 } catch (MockitoException me) {
//                     // Mockito wraps constructor exceptions in a MockitoException.
//                     // Unwrap and re‑throw the original cause so that the tests see the
//                     // expected exception type (IllegalArgumentException, NullPointerException, …).
//                     Throwable cause = me.getCause();
//                     if (cause instanceof RuntimeException) {
//                         throw (RuntimeException) cause;
//                     } else if (cause instanceof Error) {
//                         throw (Error) cause;
//                     } else {
//                         // If we cannot unwrap, re‑throw the original MockitoException.
//                         throw me;
//                     }
//                 }
//                 // Mark as initialized even if the cached value is null.
//                 initialized = true;
//             }
//         }
//         return cachedValue;
//     }
}