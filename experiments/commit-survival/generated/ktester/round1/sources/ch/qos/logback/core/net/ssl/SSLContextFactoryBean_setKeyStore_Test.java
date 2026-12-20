package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setKeyStore_Test {

    private SSLContextFactoryBean factoryBean;

    @Mock
    private KeyStoreFactoryBean mockKeyStore;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        factoryBean = new SSLContextFactoryBean();
    }

    @Test
    void setKeyStore_assignsProvidedInstance() {
        // Given: a mocked KeyStoreFactoryBean (already provided by @Mock)
        // When: the key store is set on the factory bean
        factoryBean.setKeyStore(mockKeyStore);
        // Then: the getter should return the exact same instance
        assertSame(mockKeyStore, factoryBean.getKeyStore(), "The keyStore returned by getKeyStore() should be the same instance that was set");
    }

    @Test
    void setKeyStore_allowsNullValue() {
        // Given: the factory bean initially has no key store
        assertNull(factoryBean.getKeyStore(), "Initially, getKeyStore() should return null");
        // When: we explicitly set a null key store
        factoryBean.setKeyStore(null);
        // Then: the getter should also return null
        assertNull(factoryBean.getKeyStore(), "After setting null, getKeyStore() should return null");
    }

    /**
     * A second call to {@code setKeyStore} should overwrite the previously
     * stored instance.
     */
    @Test
    void setKeyStore_overwritesPreviousInstance() {
        KeyStoreFactoryBean first = new KeyStoreFactoryBean();
        KeyStoreFactoryBean second = new KeyStoreFactoryBean();
        // First assignment
        factoryBean.setKeyStore(first);
        assertSame(first, factoryBean.getKeyStore(), "First assignment should be stored");
        // Overwrite with a new instance
        factoryBean.setKeyStore(second);
        assertSame(second, factoryBean.getKeyStore(), "Second assignment should replace the first instance");
    }

    /**
     * Setting the same {@link KeyStoreFactoryBean} instance twice must not
     * change the stored reference (idempotent behaviour).
     */
    @Test
    void setKeyStore_idempotentSameInstance() {
        KeyStoreFactoryBean shared = new KeyStoreFactoryBean();
        factoryBean.setKeyStore(shared);
        // second call with the same object
        factoryBean.setKeyStore(shared);
        assertSame(shared, factoryBean.getKeyStore(), "Repeated setting of the same instance should leave the reference unchanged");
    }

    /**
     * After clearing the field with {@code null}, a subsequent non‑null
     * assignment must restore a valid instance.
     */
    @Test
    void setKeyStore_nullFollowedByNonNull() {
        // Clear any existing value
        factoryBean.setKeyStore(null);
        assertNull(factoryBean.getKeyStore(), "After setting null the getter should return null");
        // Assign a new, non‑null instance
        KeyStoreFactoryBean ks = new KeyStoreFactoryBean();
        factoryBean.setKeyStore(ks);
        assertSame(ks, factoryBean.getKeyStore(), "Non‑null assignment after a null should store the new instance");
    }

    /**
     * Verify that a sequence of assignments (null → non‑null → null) ends with
     * the field being {@code null}.
     */
    @Test
    void setKeyStore_multipleSequentialAssignments() {
        // 1️⃣ Set to null
        factoryBean.setKeyStore(null);
        assertNull(factoryBean.getKeyStore(), "After first null assignment the getter should return null");
        // 2️⃣ Set to a real instance
        KeyStoreFactoryBean ks = new KeyStoreFactoryBean();
        factoryBean.setKeyStore(ks);
        assertSame(ks, factoryBean.getKeyStore(), "After non‑null assignment the getter should return that instance");
        // 3️⃣ Set back to null
        factoryBean.setKeyStore(null);
        assertNull(factoryBean.getKeyStore(), "After final null assignment the getter should again return null");
    }
}
