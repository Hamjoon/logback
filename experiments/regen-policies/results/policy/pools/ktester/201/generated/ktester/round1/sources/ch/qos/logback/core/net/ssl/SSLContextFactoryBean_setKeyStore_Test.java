package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setKeyStore_Test {

    private SSLContextFactoryBean factoryBean;

    private MockKeyStoreFactoryBean mockKeyStore;

    /**
     * Minimal mock implementation – no extra behaviour, just a concrete subclass.
     */
    static class MockKeyStoreFactoryBean extends KeyStoreFactoryBean {
        // No additional logic needed for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        mockKeyStore = new MockKeyStoreFactoryBean();
    }

    @Test
    void setKeyStore_assignsKeyStore_correctly() {
        // Given: a mock KeyStoreFactoryBean instance
        KeyStoreFactoryBean mockKeyStore = new KeyStoreFactoryBean();
        // When: the factory bean is configured with this key store
        factoryBean.setKeyStore(mockKeyStore);
        // Then: the getter should return the same instance
        assertSame(mockKeyStore, factoryBean.getKeyStore(), "The key store set via setKeyStore should be returned by getKeyStore");
    }

    /**
     * Verify that a non‑null {@link KeyStoreFactoryBean} passed to {@code setKeyStore}
     * is stored and returned by {@code getKeyStore()}.
     */
    @Test
    void setKeyStore_nonNull_instanceIsStored() {
        // Given
        KeyStoreFactoryBean keyStore = new KeyStoreFactoryBean();
        // When
        factoryBean.setKeyStore(keyStore);
        // Then
        assertSame(keyStore, factoryBean.getKeyStore(), "The key store set via setKeyStore should be returned by getKeyStore");
    }

    /**
     * Ensure that {@code setKeyStore(null)} clears the internal reference.
     */
    @Test
    void setKeyStore_null_resultsInNullReference() {
        // Given: a previously set non‑null key store
        factoryBean.setKeyStore(new KeyStoreFactoryBean());
        assertNotNull(factoryBean.getKeyStore(), "Precondition: key store should be non‑null before setting null");
        // When
        factoryBean.setKeyStore(null);
        // Then
        assertNull(factoryBean.getKeyStore(), "After setting null, getKeyStore() should return null");
    }

    /**
     * Confirm that a second call to {@code setKeyStore} overwrites the previous value.
     */
    @Test
    void setKeyStore_multipleCalls_lastOneWins() {
        // Given
        KeyStoreFactoryBean firstKeyStore = new KeyStoreFactoryBean();
        KeyStoreFactoryBean secondKeyStore = new KeyStoreFactoryBean();
        // When: first call
        factoryBean.setKeyStore(firstKeyStore);
        // And: second call
        factoryBean.setKeyStore(secondKeyStore);
        // Then
        assertSame(secondKeyStore, factoryBean.getKeyStore(), "The most recent key store set should be returned by getKeyStore");
    }

    /**
     * Validate that the method works with a Mockito mock of {@link KeyStoreFactoryBean}.
     */
    @Test
    void setKeyStore_withMockitoMock_isStoredCorrectly() {
        // Given
        KeyStoreFactoryBean mockedKeyStore = mock(KeyStoreFactoryBean.class);
        // When
        factoryBean.setKeyStore(mockedKeyStore);
        // Then
        assertSame(mockedKeyStore, factoryBean.getKeyStore(), "A Mockito mock should be stored and returned unchanged");
    }

    /**
     * Additional sanity check using the provided {@link MockKeyStoreFactoryBean}
     * (a concrete test double from the test sources).
     */
    @Test
    void setKeyStore_withProvidedMockKeyStore_isStoredCorrectly() {
        // When
        factoryBean.setKeyStore(mockKeyStore);
        // Then
        assertSame(mockKeyStore, factoryBean.getKeyStore(), "The MockKeyStoreFactoryBean instance should be returned by getKeyStore");
    }

    /**
     * Additional sanity check using a concrete {@link KeyStoreFactoryBean} instance.
     */
    @Test
    void setKeyStore_withConcreteInstance_isStoredCorrectly() {
        // Given
        KeyStoreFactoryBean concreteKeyStore = new KeyStoreFactoryBean();
        // When
        factoryBean.setKeyStore(concreteKeyStore);
        // Then
        assertSame(concreteKeyStore, factoryBean.getKeyStore(), "The concrete KeyStoreFactoryBean instance should be returned by getKeyStore");
    }
}
