package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SSLConfiguration_getParameters_Test {

    private SSLConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLConfiguration();
    }

    @AfterEach
    void teardownAfterEach() {
        configuration = null;
    }

    /**
     * Verify that a fresh {@link SSLConfiguration} lazily creates a non‑null
     * {@link SSLParametersConfiguration} instance and that subsequent calls
     * return the same instance.
     */
    @Test
    void getParameters_createsAndCachesInstance() {
        // given – a fresh configuration (created in @BeforeEach)
        // when
        SSLParametersConfiguration firstCall = configuration.getParameters();
        SSLParametersConfiguration secondCall = configuration.getParameters();
        // then
        assertNotNull(firstCall, "First call to getParameters() should not return null");
        assertSame(firstCall, secondCall, "Subsequent calls should return the cached instance");
    }

    /**
     * Verify that if a {@link SSLParametersConfiguration} is injected via
     * {@code setParameters()}, {@code getParameters()} returns the injected
     * instance rather than creating a new one.
     */
    @Test
    void getParameters_returnsInjectedInstance() {
        // given
        SSLParametersConfiguration customParams = new SSLParametersConfiguration();
        configuration.setParameters(customParams);
        // when
        SSLParametersConfiguration retrieved = configuration.getParameters();
        // then
        assertNotNull(retrieved, "Retrieved parameters should not be null");
        assertSame(customParams, retrieved, "getParameters() should return the instance set via setParameters()");
    }

    /**
     * getParameters_initializesWhenNull
     *
     * <p>When the internal {@code parameters} field is {@code null},
     * calling {@code getParameters()} should lazily create a new
     * {@link SSLParametersConfiguration} instance and return it.
     */
    @Test
    void getParameters_initializesWhenNull() {
        // given – a fresh configuration (created in @BeforeEach) where
        // the 'parameters' field is still null
        // when
        SSLParametersConfiguration result = configuration.getParameters();
        // then
        assertNotNull(result, "getParameters() should create and return a non‑null SSLParametersConfiguration");
    }

    /**
     * getParameters_returnsExistingInstance
     *
     * <p>After the first call (which creates the instance), a second call
     * must return the exact same object reference, confirming that the
     * method does not recreate the object.
     */
    @Test
    void getParameters_returnsExistingInstance() {
        // given – first call creates the instance
        SSLParametersConfiguration first = configuration.getParameters();
        // when – call a second time
        SSLParametersConfiguration second = configuration.getParameters();
        // then
        assertSame(first, second, "Subsequent calls should return the cached SSLParametersConfiguration instance");
    }

    /**
     * getParameters_returnsSetInstance
     *
     * <p>When a user explicitly sets a {@link SSLParametersConfiguration}
     * via {@code setParameters()}, {@code getParameters()} must return that
     * exact instance rather than creating a new one.
     */
    @Test
    void getParameters_returnsSetInstance() {
        // given
        SSLParametersConfiguration customParams = new SSLParametersConfiguration();
        // (custom settings could be applied here if the class exposed any)
        configuration.setParameters(customParams);
        // when
        SSLParametersConfiguration retrieved = configuration.getParameters();
        // then
        assertNotNull(retrieved, "Retrieved parameters should not be null");
        assertSame(customParams, retrieved, "getParameters() should return the instance that was set via setParameters()");
    }

    /**
     * getParameters_multipleCallsAfterSet
     *
     * <p>After calling {@code setParameters(customParameters)}, multiple
     * invocations of {@code getParameters()} should consistently return the
     * same custom instance, ensuring no accidental re‑initialisation.
     */
    @Test
    void getParameters_multipleCallsAfterSet() {
        // given
        SSLParametersConfiguration customParams = new SSLParametersConfiguration();
        configuration.setParameters(customParams);
        // when – invoke getParameters() several times
        SSLParametersConfiguration firstCall = configuration.getParameters();
        SSLParametersConfiguration secondCall = configuration.getParameters();
        SSLParametersConfiguration thirdCall = configuration.getParameters();
        // then
        assertSame(customParams, firstCall, "First call after setParameters should return the injected instance");
        assertSame(customParams, secondCall, "Second call after setParameters should return the same injected instance");
        assertSame(customParams, thirdCall, "Third call after setParameters should also return the same injected instance");
    }
}
