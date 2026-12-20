package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfiguration_setParameters_Test {

    private SSLConfiguration configuration;

    @Mock
    private SSLParametersConfiguration mockParameters;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        configuration = new SSLConfiguration();
    }

    /**
     * Supplies the three scenarios described in the JSON test cases:
     * <ol>
     *   <li>non‑null instance</li>
     *   <li>null (clears the stored configuration)</li>
     *   <li>second instance overwriting a previous one (handled in a dedicated test)</li>
     * </ol>
     */
    private static Stream<SSLParametersConfiguration> provideParametersForSetAndGet() {
        // 1. a brand‑new configuration instance
        SSLParametersConfiguration first = new SSLParametersConfiguration();
        // 2. null – represents clearing the configuration
        SSLParametersConfiguration nullConfig = null;
        // 3. a mock instance – demonstrates that any implementation works
        //    (Mockito will inject the mock via the @Mock field in the test class)
        //    We cannot reference the @Mock field here, so we create a simple instance.
        SSLParametersConfiguration second = new SSLParametersConfiguration();
        // The third case (overwrite) is exercised in a separate test method.
        return Stream.of(first, nullConfig, second);
    }

    @Test
    void setParameters_assignsParameters() {
        // given – mockParameters is injected by Mockito
        // when
        configuration.setParameters(mockParameters);
        // then
        assertSame(mockParameters, configuration.getParameters(), "The parameters set via setParameters should be returned by getParameters");
    }

    @Test
    void getParameters_returnsNonNullWhenNotSet() {
        // This test mirrors the original behaviour check: a newly created
        // SSLConfiguration should provide a non‑null parameters object.
        // If the implementation returns null, the assertion will fail,
        // highlighting a contract violation.
        assertNotNull(configuration.getParameters(), "A newly instantiated SSLConfiguration should have a non‑null SSLParametersConfiguration");
    }

    /**
     * Verify that the {@code setParameters} method stores the exact instance
     * supplied (including {@code null}) and that {@code getParameters} returns
     * the stored reference.
     */
    @ParameterizedTest(name = "{index}: setParameters({0}) → expected getParameters() = {0}")
    @MethodSource("provideParametersForSetAndGet")
    void setParameters_storesSuppliedInstance(SSLParametersConfiguration input) {
        // when
        configuration.setParameters(input);
        // then
        assertSame(input, configuration.getParameters(), "The parameters set via setParameters should be returned by getParameters");
    }

    /**
     * Specific test for the overwrite behaviour: after setting a first
     * configuration, a second call to {@code setParameters} should replace the
     * stored reference.
     */
    @Test
    void setParameters_overwritesPreviousConfiguration() {
        // given – first configuration
        SSLParametersConfiguration firstConfig = new SSLParametersConfiguration();
        configuration.setParameters(firstConfig);
        assertSame(firstConfig, configuration.getParameters(), "Pre‑condition failed: first configuration should be stored");
        // when – second configuration overwrites the first
        SSLParametersConfiguration secondConfig = new SSLParametersConfiguration();
        configuration.setParameters(secondConfig);
        // then – the stored reference must be the second one
        assertSame(secondConfig, configuration.getParameters(), "After a second setParameters call, getParameters should return the newest instance");
    }

    /**
     * Demonstrates that a Mockito mock can be used interchangeably with a real
     * instance. This mirrors the original test that used a mock.
     */
    @Test
    void setParameters_assignsMockParameters() {
        // when
        configuration.setParameters(mockParameters);
        // then
        assertSame(mockParameters, configuration.getParameters(), "The parameters set via setParameters should be returned by getParameters");
    }
}
