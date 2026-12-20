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
class SSLContextFactoryBean_setTrustStore_Test {

    private SSLContextFactoryBean factoryBean;

    @Mock
    private KeyStoreFactoryBean mockTrustStore;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh factory bean for each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

    /**
     * Supplies the arguments for {@link #setTrustStore_parameterized(KeyStoreFactoryBean, String)}.
     * Two cases are provided:
     * <ul>
     *   <li>a freshly created {@code KeyStoreFactoryBean} instance</li>
     *   <li>a {@code null} value to clear the stored trust store</li>
     * </ul>
     *
     * @return a stream of arguments
     */
    private static Stream<Arguments> trustStoreProvider() {
        // non‑null instance
        KeyStoreFactoryBean realBean = new KeyStoreFactoryBean();
        // null instance
        return Stream.of(Arguments.of(realBean, "non‑null KeyStoreFactoryBean"), Arguments.of(null, "null"));
    }

    @Test
    void setTrustStore_shouldStoreReference() {
        // GIVEN a mock KeyStoreFactoryBean (already injected by Mockito)
        // WHEN the trust store is set on the factory bean
        factoryBean.setTrustStore(mockTrustStore);
        // THEN the same instance should be returned by the getter
        assertSame(mockTrustStore, factoryBean.getTrustStore(), "The trust store set via setTrustStore should be returned unchanged by getTrustStore");
    }

    /**
     * Parameterized test that covers both a non‑null and a null trust‑store
     * scenario. The expected behaviour is that {@link SSLContextFactoryBean#getTrustStore()}
     * returns exactly the value that was passed to {@code setTrustStore}.
     *
     * @param input   the {@link KeyStoreFactoryBean} instance (or null) to set
     * @param description a short description used for the test display name
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("trustStoreProvider")
    void setTrustStore_parameterized(KeyStoreFactoryBean input, String description) {
        // WHEN we set the provided trust store (could be null)
        factoryBean.setTrustStore(input);
        // THEN the getter must return the same reference (or null)
        assertSame(input, factoryBean.getTrustStore(), "After setTrustStore(" + description + "), getTrustStore() should return the same reference");
    }
}
