package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setKeyStore_Test {

    private SSLContextFactoryBean factoryBean;

//     private MockKeyStoreFactoryBean mockKeyStore;

    /**
     * Simple concrete implementation used as a stand‑in for a real key‑store bean.
     */
    private static class SimpleKeyStoreFactoryBean extends KeyStoreFactoryBean {
        // No additional behaviour required for the mutator test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh factory bean for each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
        // Use a real (lightweight) instance instead of a Mockito mock.
        mockKeyStore = new SimpleKeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC in long test suites.
        factoryBean = null;
        mockKeyStore = null;
    }

    /**
     * Supplies the two test cases required for {@code setKeyStore}:
     *
     * <ul>
     *   <li>A newly created {@link KeyStoreFactoryBean} instance.</li>
     *   <li>{@code null} to verify that the reference can be cleared.</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideKeyStoreValues() {
        KeyStoreFactoryBean nonNullInstance = new SimpleKeyStoreFactoryBean();
        return Stream.of(arguments(nonNullInstance, "non‑null KeyStoreFactoryBean"), arguments(null, "null (clear stored reference)"));
    }

    @Test
    void shouldStoreAndReturnKeyStore() {
        // GIVEN – a freshly created SSLContextFactoryBean and a simple KeyStoreFactoryBean
        assertNotNull(factoryBean, "Factory bean must be instantiated in @BeforeEach");
        assertNotNull(mockKeyStore, "Mock key store must be instantiated in @BeforeEach");
        // WHEN – the key store is set on the factory bean
        factoryBean.setKeyStore(mockKeyStore);
        // THEN – the same instance is returned by the getter
        KeyStoreFactoryBean retrieved = factoryBean.getKeyStore();
        assertNotNull(retrieved, "Getter should not return null after setter has been called");
        assertSame(mockKeyStore, retrieved, "The instance returned by getKeyStore() must be the same as the one passed to setKeyStore()");
    }

    @Test
    void shouldAllowNullKeyStore() {
        // GIVEN – a factory bean with no key store configured
        assertNull(factoryBean.getKeyStore(), "Initially the key store should be null");
        // WHEN – null is passed to the setter
        factoryBean.setKeyStore(null);
        // THEN – the getter returns null (no NPE should be thrown)
        assertNull(factoryBean.getKeyStore(), "Getter should return null after setKeyStore(null) is invoked");
    }

    /**
     * Parameterized test that covers both the non‑null and null scenarios
     * described in the JSON test case definition.
     *
     * @param keyStore   the value passed to {@code setKeyStore}
     * @param description textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "{index} ⇒ setKeyStore({1})")
    @MethodSource("provideKeyStoreValues")
    void setKeyStore_behaviour(KeyStoreFactoryBean keyStore, String description) {
        // GIVEN – a freshly created SSLContextFactoryBean (already created in @BeforeEach)
        assertNotNull(factoryBean, "Factory bean must be instantiated in @BeforeEach");
        // WHEN – the key store is set on the factory bean
        factoryBean.setKeyStore(keyStore);
        // THEN – the getter must return exactly the same reference that was supplied
        KeyStoreFactoryBean retrieved = factoryBean.getKeyStore();
        assertSame(keyStore, retrieved, "Getter should return the same instance that was passed to setKeyStore()");
    }
}