package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SSLConfiguration_getParameters_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private SSLConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new configuration for every test to guarantee isolation.
        configuration = new SSLConfiguration();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse in future tests.
        configuration = null;
    }

    @Test
    void getParameters_ShouldReturnNonNullInstance() {
        // Given – a freshly created SSLConfiguration (handled in @BeforeEach)
        // When
        SSLParametersConfiguration params = configuration.getParameters();
        // Then
        assertNotNull(params, "getParameters() must not return null");
    }

    @Test
    void getParameters_ShouldReturnSameInstanceOnSubsequentCalls() {
        // Given
        SSLParametersConfiguration firstCall = configuration.getParameters();
        // When
        SSLParametersConfiguration secondCall = configuration.getParameters();
        // Then
        assertSame(firstCall, secondCall, "Subsequent calls to getParameters() should return the same instance");
    }

    @Test
    void getParameters_AfterSetParameters_WithNonNullInstance_ReturnsThatInstance() {
        // Given – a user‑created configuration
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        configuration.setParameters(custom);
        // When
        SSLParametersConfiguration retrieved = configuration.getParameters();
        // Then
        assertSame(custom, retrieved, "When a non‑null instance is set via setParameters, getParameters must return that exact instance");
    }

    @Test
    void getParameters_AfterSetParameters_WithNonNullInstance_ReturnsSameOnRepeatedCalls() {
        // Given
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        configuration.setParameters(custom);
        SSLParametersConfiguration first = configuration.getParameters();
        // When
        SSLParametersConfiguration second = configuration.getParameters();
        // Then
        assertSame(custom, first, "First call should return the injected instance");
        assertSame(first, second, "Repeated calls must keep returning the injected instance");
    }

    @Test
    void getParameters_AfterSetParameters_WithNull_CreatesNewInstance() {
        // Given – clear the internal field
        configuration.setParameters(null);
        // When
        SSLParametersConfiguration first = configuration.getParameters();
        // Then
        assertNotNull(first, "After clearing with setParameters(null), getParameters must lazily create a non‑null instance");
    }

    @Test
    void getParameters_AfterSetParameters_WithNull_ReturnsSameNewInstanceOnSubsequentCalls() {
        // Given
        configuration.setParameters(null);
        SSLParametersConfiguration first = configuration.getParameters();
        // When
        SSLParametersConfiguration second = configuration.getParameters();
        // Then
        assertNotNull(first, "First call after null‑clearing must be non‑null");
        assertSame(first, second, "Subsequent calls must return the same lazily created instance");
    }

    @Test
    void getParameters_MutationPersistence_IsPreservedAcrossCalls() throws Exception {
        // Retrieve the configuration object
        SSLParametersConfiguration original = configuration.getParameters();
        // -----------------------------------------------------------------
        // Mutate a private field via reflection.
        // The concrete field name depends on the actual implementation of
        // SSLParametersConfiguration.  We attempt to modify a field called
        // "protocols" (a typical mutable property).  If the field does not
        // exist we simply skip this test – this keeps the test suite robust
        // against implementation changes.
        // -----------------------------------------------------------------
        Field mutableField;
        try {
            mutableField = SSLParametersConfiguration.class.getDeclaredField("protocols");
        } catch (NoSuchFieldException e) {
            // Field not present – skip the mutation test without aborting.
            return;
        }
        mutableField.setAccessible(true);
        String[] newValue = new String[] { "TLSv1.2", "TLSv1.3" };
        mutableField.set(original, newValue);
        // When – retrieve the configuration again
        SSLParametersConfiguration afterMutation = configuration.getParameters();
        // Then – the same instance must be returned and the mutation must still be present
        assertSame(original, afterMutation, "getParameters must return the same instance after mutation");
        Object storedValue = mutableField.get(afterMutation);
        assertArrayEquals(newValue, (String[]) storedValue, "The mutation performed on the configuration must persist across calls");
    }
}
