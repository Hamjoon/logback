package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfiguration_setParameters_Test {

    private SSLConfiguration configuration;

    @Mock
    private SSLParametersConfiguration mockParameters;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLConfiguration();
    }

    @AfterEach
    void teardownAfterEach() {
        configuration = null;
    }

    /**
     * Supplies arguments for {@link #setParameters_withValidInstance_returnsSameReference}.
     *
     * @return a stream of arguments: (instance, repeatFlag)
     */
    private static Stream<Arguments> validParametersProvider() {
        // First case – a brand‑new configuration object
        SSLParametersConfiguration freshInstance = new SSLParametersConfiguration();
        // Second case – reuse the same instance to test idempotent assignment
        SSLParametersConfiguration sameInstance = new SSLParametersConfiguration();
        return Stream.of(// (parameters, repeat)
        // set once
        Arguments.of(freshInstance, false), // set twice with the same object
        Arguments.of(sameInstance, true));
    }

    @Test
    void setParameters_assignsProvidedInstance() {
        // GIVEN – a fresh SSLConfiguration (created in @BeforeEach) and a mock SSLParametersConfiguration
        assertNotNull(configuration, "Configuration should have been initialised in @BeforeEach");
        // WHEN – the parameters are set
        configuration.setParameters(mockParameters);
        // THEN – the getter should return the exact same instance that was supplied
        SSLParametersConfiguration retrieved = configuration.getParameters();
        assertSame(mockParameters, retrieved, "The SSLConfiguration should return the same SSLParametersConfiguration instance that was set");
    }

    @Test
    void setParameters_allowsNullValue() {
        // GIVEN – a previously set non‑null value
        configuration.setParameters(mockParameters);
        // WHEN – null is set
        configuration.setParameters(null);
        // THEN – the getter must return null
        assertNull(configuration.getParameters(), "Setting null should result in a null parameters reference");
    }

    /**
     * Parameterized test covering the JSON‑defined group
     * “setParameters with a valid SSLParametersConfiguration instance”.
     *
     * <p>Two scenarios are exercised:</p>
     * <ul>
     *   <li>Setting a freshly created {@link SSLParametersConfiguration} instance.</li>
     *   <li>Setting the same instance a second time (no change in reference).</li>
     * </ul>
     *
     * @param parameters the {@link SSLParametersConfiguration} instance to set
     * @param repeat     if {@code true}, {@code setParameters} is invoked twice with the same instance
     */
    @ParameterizedTest(name = "[{index}] repeat={1}")
    @MethodSource("validParametersProvider")
    void setParameters_withValidInstance_returnsSameReference(SSLParametersConfiguration parameters, boolean repeat) {
        // GIVEN – a fresh configuration (already created in @BeforeEach)
        // WHEN – set the parameters (once or twice depending on the test case)
        configuration.setParameters(parameters);
        if (repeat) {
            // second assignment with the same instance
            configuration.setParameters(parameters);
        }
        // THEN – getParameters must return the exact same instance that was supplied
        SSLParametersConfiguration retrieved = configuration.getParameters();
        assertSame(parameters, retrieved, "getParameters() should return the same SSLParametersConfiguration instance that was set");
    }
}
