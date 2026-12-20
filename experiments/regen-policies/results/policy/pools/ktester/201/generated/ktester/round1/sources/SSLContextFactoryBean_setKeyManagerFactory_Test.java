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
class SSLContextFactoryBean_setKeyManagerFactory_Test {

    /**
     * Instance under test.
     */
    private SSLContextFactoryBean factoryBean;

    /**
     * Mocked dependency that will be injected via the setter.
     */
    @Mock
    private KeyManagerFactoryFactoryBean mockKeyManagerFactoryFactoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean before each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple setter test.
        factoryBean = null;
    }

    /**
     * Provides the different inputs for the {@code setKeyManagerFactory} tests.
     *
     * @return a stream of arguments: the bean to set (may be {@code null})
     *         and a description used only for readability.
     */
    private static Stream<Arguments> provideKeyManagerFactoryValues() {
        return Stream.of(// Non‑null instance created with its public no‑arg constructor.
        Arguments.of(new KeyManagerFactoryFactoryBean(), "non‑null bean"), // Explicit {@code null} to verify that the setter clears the field.
        Arguments.of(null, "null"));
    }

    /**
     * Verify that {@code setKeyManagerFactory} stores the supplied bean and that
     * {@code getKeyManagerFactory} returns the same instance.
     */
    @Test
    void setKeyManagerFactory_assignsBeanCorrectly() {
        // GIVEN: a mock KeyManagerFactoryFactoryBean (already injected by Mockito)
        // WHEN: the setter is invoked
        factoryBean.setKeyManagerFactory(mockKeyManagerFactoryFactoryBean);
        // THEN: the getter should return the exact same instance
        assertSame(mockKeyManagerFactoryFactoryBean, factoryBean.getKeyManagerFactory(), "The KeyManagerFactoryFactoryBean set via the setter should be returned by the getter.");
    }

    /**
     * Parameterized test that checks whether {@link SSLContextFactoryBean#setKeyManagerFactory}
     * stores the supplied bean (or {@code null}) and that the getter returns the exact same reference.
     *
     * @param keyManagerFactory the bean (or {@code null}) to pass to the setter
     * @param description       a human‑readable description of the test case
     */
    @ParameterizedTest(name = "[{index}] setKeyManagerFactory with {1}")
    @MethodSource("provideKeyManagerFactoryValues")
    void setKeyManagerFactory_storesProvidedInstanceCorrectly(KeyManagerFactoryFactoryBean keyManagerFactory, String description) {
        // WHEN: invoke the setter with the supplied argument.
        factoryBean.setKeyManagerFactory(keyManagerFactory);
        // THEN: the getter must return the *exact* same reference (including null).
        assertSame(keyManagerFactory, factoryBean.getKeyManagerFactory(), () -> "Getter should return the same instance that was set (" + description + ").");
    }
}
