package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedConstruction;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLConfiguration_getParameters_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private SSLConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh configuration before each test.
        configuration = new SSLConfiguration();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        configuration = null;
    }

    @Test
    void getParameters_returnsNonNullInstance() {
        // GIVEN – a freshly created SSLConfiguration (handled in @BeforeEach)
        // WHEN
        SSLParametersConfiguration params = configuration.getParameters();
        // THEN
        assertNotNull(params, "getParameters() should never return null");
    }

    @Test
    void getParameters_returnsSameInstanceOnSubsequentCalls() {
        // GIVEN
        SSLParametersConfiguration firstCall = configuration.getParameters();
        // WHEN
        SSLParametersConfiguration secondCall = configuration.getParameters();
        // THEN
        assertSame(firstCall, secondCall, "Subsequent calls to getParameters() must return the same instance");
    }

    /**
     * Simulate a failure in the {@link SSLParametersConfiguration} default constructor.
     * Using Mockito's {@code mockConstruction} we make the constructor throw a
     * {@link RuntimeException}. The test asserts that this exception propagates
     * unchanged from {@code SSLConfiguration#getParameters()}.
     */
    @Test
    void getParameters_propagatesConstructorException() {
        // Arrange: mock the construction of SSLParametersConfiguration so that its
        // initializer throws a RuntimeException.
        try (MockedConstruction<SSLParametersConfiguration> ignored = mockConstruction(SSLParametersConfiguration.class, (mock, context) -> {
            // Throwing here simulates a constructor failure.
            throw new RuntimeException("Simulated constructor failure");
        })) {
            // Act & Assert: the exception should bubble up from getParameters().
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> configuration.getParameters(), "Expected getParameters() to propagate the constructor exception");
            // Mockito wraps the original exception, so we verify the wrapper message.
            assertEquals("Could not initialize mocked construction", thrown.getMessage(), "Exception message should match the Mockito wrapper for constructor failures");
        }
    }
}
