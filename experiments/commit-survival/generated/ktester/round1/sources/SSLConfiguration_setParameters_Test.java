package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLConfiguration_setParameters_Test {

    private SSLConfiguration configuration;

    @Mock
    private SSLParametersConfiguration mockParameters;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        configuration = new SSLConfiguration();
        // Mockito will initialise mockParameters automatically because of @Mock.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        configuration = null;
    }

    @Test
    void testSetParameters_assignsGivenConfiguration() {
        // Given: a mock SSLParametersConfiguration (already provided by @Mock)
        // When: we set the parameters on the SSLConfiguration instance
        configuration.setParameters(mockParameters);
        // Then: the same instance should be returned by getParameters()
        assertSame(mockParameters, configuration.getParameters(), "The parameters set should be the same instance returned by getParameters()");
    }

    @Test
    @DisplayName("Initial state: getParameters() should return null before any set")
    void testInitialStateBeforeSet() {
        // When: the configuration is freshly constructed (no setParameters call)
        // Then: getter must return null
        assertNull(configuration.getParameters(), "A newly created SSLConfiguration should have a null parameters field");
    }

    @Test
    @DisplayName("Setting a valid SSLParametersConfiguration instance")
    void testSetParametersWithValidObject() {
        // Given: a real SSLParametersConfiguration instance
        SSLParametersConfiguration realParameters = new SSLParametersConfiguration();
        // When: we set it on the SSLConfiguration
        configuration.setParameters(realParameters);
        // Then: the same instance must be returned by the getter (reference equality)
        assertSame(realParameters, configuration.getParameters(), "The parameters set should be the same instance returned by getParameters()");
    }

    @Test
    @DisplayName("Setting null clears the stored configuration")
    void testSetParametersWithNull() {
        // Given: the configuration already holds a non‑null value
        configuration.setParameters(new SSLParametersConfiguration());
        // When: we set null
        configuration.setParameters(null);
        // Then: getter must return null
        assertNull(configuration.getParameters(), "Setting null should clear the stored parameters and getParameters() must return null");
    }

    @Test
    @DisplayName("Idempotent assignment: multiple calls with the same instance")
    void testSetParametersIdempotent() {
        // Given: a single SSLParametersConfiguration instance
        SSLParametersConfiguration params = new SSLParametersConfiguration();
        // When: setParameters is called twice with the same object
        configuration.setParameters(params);
        configuration.setParameters(params);
        // Then: getter still returns the exact same instance
        assertSame(params, configuration.getParameters(), "Repeated calls with the same object must leave the stored reference unchanged");
    }

    @Test
    @DisplayName("Reference equality: the getter returns the exact object supplied")
    void testSetParametersReferenceEquality() {
        // Given: a variable named config holding the instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        // When: we set it
        configuration.setParameters(config);
        // Then: the getter must return the same reference
        assertSame(config, configuration.getParameters(), "The returned object must be the same reference that was supplied to setParameters");
    }
}
