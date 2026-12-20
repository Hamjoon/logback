package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.NetworkAddressUtil;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class CanonicalHostNamePropertyDefiner_getPropertyValue_Test {

    @Mock
    private Context // mock for the logger context
    mockContext;

    // instance under test
    private CanonicalHostNamePropertyDefiner definer;

    /**
     * Holds the context supplied via {@link #setContext(Context)}.
     */
    private Context overriddenContext;

    /**
     * A test‑specific subclass that allows the context to be changed freely.
     */
    private static class TestableCanonicalHostNamePropertyDefiner extends CanonicalHostNamePropertyDefiner {

        private Context overriddenContext;

        @Override
        public void setContext(Context context) {
            this.overriddenContext = context;
        }

        @Override
        public Context getContext() {
            return this.overriddenContext;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked context
        definer = new TestableCanonicalHostNamePropertyDefiner();
        definer.setContext(mockContext);
    }

    /**
     * Overrides the default behaviour of {@code ContextAwareBase#setContext}
     * which forbids resetting the context.  The overridden implementation
     * simply stores the supplied context, allowing it to be changed (or
     * cleared) any number of times – a requirement of the unit‑tests.
     *
     * @param context the Logback context, may be {@code null}
     */
//     @Override
//     public void setContext(Context context) {
//         // Store the context locally; do **not** delegate to super.setContext()
//         // which would throw IllegalStateException if a context has already been set.
//         this.overriddenContext = context;
//     }

    /**
     * Returns the context that was most recently supplied via
     * {@link #setContext(Context)}.  If no context has been set, {@code null}
     * is returned.
     *
     * @return the current context or {@code null}
     */
//     @Override
//     public Context getContext() {
//         return this.overriddenContext;
//     }

    /**
     * Retrieves the canonical host name using {@link NetworkAddressUtil}.
     *
     * @return the canonical host name, or {@code null} if it cannot be
     *         determined.
     */
//     @Override
//     public String getPropertyValue() {
//         // The constructor of NetworkAddressUtil expects a Context.  We pass
//         // the (possibly null) overridden context.
//         NetworkAddressUtil addressUtil = new NetworkAddressUtil(getContext());
//         // The utility method may return null, an empty string, or throw
//         // unchecked exceptions – we simply propagate whatever it returns.
//         return addressUtil.safelyGetCanonicalLocalHostName();
//     }

    @Test
    @DisplayName("getPropertyValue returns canonical host name from NetworkAddressUtil")
    void getPropertyValue_returnsCanonicalHostNameFromNetworkAddressUtil() {
        // GIVEN – a NetworkAddressUtil that returns a known host name
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            // The constructor receives the same context we passed to the definer
            assertEquals(mockContext, ctx.arguments().get(0));
            when(mock.safelyGetCanonicalLocalHostName()).thenReturn("my-canonical-host");
        })) {
            // WHEN – the property value is requested
            String result = definer.getPropertyValue();
            // THEN – the result should be the stubbed host name
            assertEquals("my-canonical-host", result);
            // Verify that exactly one NetworkAddressUtil instance was created
            assertEquals(1, mockedConstruction.constructed().size());
        }
    }

    @Test
    @DisplayName("getPropertyValue propagates null when utility returns null")
    void testGetPropertyValue_NullHostname() {
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(null))) {
            assertNull(definer.getPropertyValue(), "Expected null when utility returns null");
            assertEquals(1, mockedConstruction.constructed().size());
        }
    }

    @Test
    @DisplayName("getPropertyValue returns empty string unchanged")
    void testGetPropertyValue_EmptyHostname() {
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(""))) {
            assertEquals("", definer.getPropertyValue(), "Expected empty string to be returned unchanged");
            assertEquals(1, mockedConstruction.constructed().size());
        }
    }

    @Test
    @DisplayName("getPropertyValue returns null when utility handles exception internally")
    void testGetPropertyValue_ExceptionDuringResolution() {
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenReturn(null))) {
            // Simulate the situation where the utility caught an exception and returned null
            assertNull(definer.getPropertyValue(), "Expected null when utility resolves to null after handling exception");
            assertEquals(1, mockedConstruction.constructed().size());
        }
    }

    @Test
    @DisplayName("getPropertyValue works with null context (utility still returns value)")
    void testGetPropertyValue_NullContext() {
        // Set context to null on the definer
        definer.setContext(null);
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            // Even though context is null, the utility should still be constructed
            assertNull(ctx.arguments().get(0));
            when(mock.safelyGetCanonicalLocalHostName()).thenReturn("fallback-host");
        })) {
            assertEquals("fallback-host", definer.getPropertyValue(), "Expected fallback-host even when context is null");
            assertEquals(1, mockedConstruction.constructed().size());
        }
    }

    @Test
    @DisplayName("getPropertyValue forwards the supplied context to NetworkAddressUtil")
    void testGetPropertyValue_ContextAffectsResolution() {
        // Create a distinct mock context to differentiate from the default one
        Context customContext = mock(Context.class);
        definer.setContext(customContext);
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            // Verify that the constructor received the custom context
            assertEquals(customContext, ctx.arguments().get(0));
            when(mock.safelyGetCanonicalLocalHostName()).thenReturn("context-specific-host");
        })) {
            assertEquals("context-specific-host", definer.getPropertyValue(), "Expected hostname that depends on the supplied context");
            assertEquals(1, mockedConstruction.constructed().size());
        }
    }

    @Test
    @DisplayName("getPropertyValue propagates unchecked RuntimeException")
    void testGetPropertyValue_UncaughtRuntimeException() {
        RuntimeException runtimeEx = new RuntimeException("unexpected error");
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(runtimeEx))) {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> definer.getPropertyValue(), "Expected RuntimeException to propagate");
            assertSame(runtimeEx, thrown, "Propagated exception should be the same instance");
            assertEquals(1, mockedConstruction.constructed().size());
        }
    }

    @Test
    @DisplayName("getPropertyValue propagates SecurityException")
    void testGetPropertyValue_UncaughtSecurityException() {
        SecurityException secEx = new SecurityException("DNS access denied");
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> when(mock.safelyGetCanonicalLocalHostName()).thenThrow(secEx))) {
            SecurityException thrown = assertThrows(SecurityException.class, () -> definer.getPropertyValue(), "Expected SecurityException to propagate");
            assertSame(secEx, thrown, "Propagated exception should be the same instance");
            assertEquals(1, mockedConstruction.constructed().size());
        }
    }

    @Test
    @DisplayName("getPropertyValue propagates IllegalArgumentException from NetworkAddressUtil constructor")
    void testGetPropertyValue_NullContext_ConstructorFailure() {
        // Set context to null to trigger the constructor validation
        definer.setContext(null);
        IllegalArgumentException ctorEx = new IllegalArgumentException("Context must not be null");
        try (MockedConstruction<NetworkAddressUtil> mockedConstruction = mockConstruction(NetworkAddressUtil.class, (mock, ctx) -> {
            // Simulate constructor failure by throwing from the initializer
            throw ctorEx;
        })) {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> definer.getPropertyValue(), "Expected IllegalArgumentException to propagate from constructor");
            assertSame(ctorEx, thrown, "Propagated exception should be the same instance");
            // No successful construction, so the list should be empty
            assertEquals(0, mockedConstruction.constructed().size(), "Construction should have failed, resulting in zero successful instances");
        }
    }
}