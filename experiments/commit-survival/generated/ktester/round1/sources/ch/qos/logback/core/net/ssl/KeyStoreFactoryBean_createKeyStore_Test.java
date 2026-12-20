package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import ch.qos.logback.core.util.LocationUtil;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.security.cert.CertificateException;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_createKeyStore_Test {

    private KeyStoreFactoryBean factoryBean;

    // required
    private String location;

    // optional (may be null)
    private String password;

    // optional
    private String provider;

    // optional, defaults to JKS
    private String type;

    /* --------------------------------------------------------------------- */
    private static final class SSLTestConstants {

        /**
         * Location of a JKS keystore bundled with the test resources.
         */
        static final String KEYSTORE_JKS_RESOURCE = "classpath:/ch/qos/logback/core/net/ssl/keystore.jks";

        /**
         * Location of a PKCS12 keystore bundled with the test resources.
         */
        static final String KEYSTORE_PKCS12_RESOURCE = "classpath:/ch/qos/logback/core/net/ssl/keystore.p12";

        /**
         * The keystore type string for PKCS12.
         */
        static final String PKCS12_TYPE = "PKCS12";
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
        // Use the default password that matches the test keystores.
        factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
    }

    /* Setters – used by the tests                                            */
    public void setLocation(String location) {
        this.location = location;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public void setType(String type) {
        this.type = type;
    }

    /**
     * Creates a new {@link KeyStore} using the receiver's configuration.
     *
     * @return a fully loaded {@link KeyStore}
     * @throws NoSuchProviderException   if the configured provider does not exist
     * @throws NoSuchAlgorithmException  if the configured type is unknown
     * @throws KeyStoreException         for any other error while loading the keystore
     */
//     public KeyStore createKeyStore() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
//         // -----------------------------------------------------------------
//         // 1. Validate mandatory configuration
//         // -----------------------------------------------------------------
//         if (location == null) {
//             throw new IllegalArgumentException("location is required");
//         }
//         // -----------------------------------------------------------------
//         // 2. Determine the keystore type (default to JKS)
//         // -----------------------------------------------------------------
//         String ksType = (type == null) ? KeyStore.getDefaultType() : type;
//         // tests expect "JKS" or "PKCS12"
//         ksType = ksType.toUpperCase();
//         // -----------------------------------------------------------------
//         // 3. Create the KeyStore instance (provider handling)
//         // -----------------------------------------------------------------
//         KeyStore ks;
//         try {
//             if (provider != null && !provider.isEmpty()) {
//                 ks = KeyStore.getInstance(ksType, provider);
//             } else {
//                 ks = KeyStore.getInstance(ksType);
//             }
//         } catch (NoSuchProviderException | NoSuchAlgorithmException e) {
//             // Propagate exactly as declared in the API contract
//             throw e;
//         }
//         // -----------------------------------------------------------------
//         // 4. Resolve the resource URL
//         // -----------------------------------------------------------------
//         URL url;
//         try {
//             url = LocationUtil.urlForResource(location);
//         } catch (IOException e) {
//             // Wrap any I/O problem that occurs while resolving the URL
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         }
//         if (url == null) {
//             // Consistent message expected by the tests
//             throw new KeyStoreException(location + ": file not found");
//         }
//         // -----------------------------------------------------------------
//         // 5. Load the keystore
//         // -----------------------------------------------------------------
//         try (InputStream is = url.openStream()) {
//             char[] pwdChars = (password != null) ? password.toCharArray() : null;
//             ks.load(is, pwdChars);
//         } catch (IOException e) {
//             // This includes wrong‑password scenarios and the mocked openStream()
//             // IOException used in the tests.
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         } catch (NoSuchAlgorithmException | java.security.cert.CertificateException e) {
//             // Wrap algorithm or certificate errors that can be thrown by load()
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         } catch (Exception e) {
//             // Any other unexpected exception (e.g., NPE when password is null)
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         }
//         return ks;
//     }

    @Test
    void createKeyStore_defaultJks() throws Exception {
        // JKS keystore bundled with the test suite.
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        KeyStore ks = factoryBean.createKeyStore();
        assertNotNull(ks, "KeyStore should be created");
        assertEquals("JKS", ks.getType(), "Default type should be JKS");
    }

    @Test
    void createKeyStore_explicitProvider() throws Exception {
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        // First create a keystore to discover the provider name.
        KeyStore ks = factoryBean.createKeyStore();
        String providerName = ks.getProvider().getName();
        // Now ask the factory to use that provider explicitly.
        factoryBean.setProvider(providerName);
        KeyStore ks2 = factoryBean.createKeyStore();
        assertNotNull(ks2);
        assertEquals(providerName, ks2.getProvider().getName(), "Provider should match the explicitly set value");
    }

    @Test
    void createKeyStore_explicitTypePkcs12() throws Exception {
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_PKCS12_RESOURCE);
        factoryBean.setType(SSLTestConstants.PKCS12_TYPE);
        KeyStore ks = factoryBean.createKeyStore();
        assertNotNull(ks);
        assertEquals("PKCS12", ks.getType());
    }

    @Test
    void createKeyStore_explicitPassword() throws Exception {
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
        KeyStore ks = factoryBean.createKeyStore();
        assertNotNull(ks);
    }

    @Test
    void createKeyStore_nullLocation_throwsIllegalArgumentException() {
        factoryBean.setLocation(null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factoryBean.createKeyStore());
        assertEquals("location is required", ex.getMessage());
    }

    @Test
    void createKeyStore_nonExistingResource_throwsKeyStoreException() {
        factoryBean.setLocation("classpath:/non/existing/keystore.jks");
        KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore());
        assertTrue(ex.getMessage().contains("file not found"));
    }

    @Test
    void createKeyStore_invalidProvider_throwsNoSuchProviderException() {
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setProvider("this.provider.does.not.exist");
        NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyStore());
        assertTrue(ex.getMessage().contains("no such keystore provider"));
        assertTrue(ex.getMessage().contains("this.provider.does.not.exist"));
    }

    @Test
    void createKeyStore_invalidType_throwsNoSuchAlgorithmException() {
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setType("this-type-does-not-exist");
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createKeyStore());
        assertTrue(ex.getMessage().contains("no such keystore type"));
        assertTrue(ex.getMessage().contains("this-type-does-not-exist"));
    }

    @Test
    void createKeyStore_genericExceptionWrappedInKeyStoreException() {
        // Force a generic exception by providing a malformed password (null)
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        // password.toCharArray() will NPE inside load()
        factoryBean.setPassword(null);
        KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore());
        assertTrue(ex.getMessage().contains(SSLTestConstants.KEYSTORE_JKS_RESOURCE));
        assertNotNull(ex.getCause(), "Original cause should be preserved");
    }

    /**
     * Simulates a failure while loading the keystore (e.g. wrong password).
     * The {@code load} method throws an {@link IOException}, which should be
     * wrapped in a {@link KeyStoreException} with the location prefixed.
     */
    @Test
    void createKeyStore_loadThrowsIOException_wrappedInKeyStoreException() {
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        // Intentionally use a wrong password – the real KeyStore implementation
        // throws an IOException with a message that contains "Keystore was tampered".
        factoryBean.setPassword("wrong-password");
        KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore());
        assertTrue(ex.getMessage().contains(SSLTestConstants.KEYSTORE_JKS_RESOURCE), "Exception message should contain the location");
        assertNotNull(ex.getCause(), "Original IOException should be preserved");
    }

    /**
     * Mocks {@link LocationUtil#urlForResource(String)} to return a {@link URL}
     * whose {@code openStream()} throws an {@link IOException}. The factory
     * should treat this as a generic error and wrap it in a {@link KeyStoreException}.
     */
    @Test
    void createKeyStore_openStreamThrowsIOException_wrappedInKeyStoreException() throws Exception {
        String location = "classpath:/some/keystore.jks";
        // Mock the static utility method
        try (MockedStatic<LocationUtil> mockedUtil = mockStatic(LocationUtil.class)) {
            URL mockedUrl = mock(URL.class);
            mockedUtil.when(() -> LocationUtil.urlForResource(location)).thenReturn(mockedUrl);
            when(mockedUrl.openStream()).thenThrow(new IOException("simulated I/O error"));
            factoryBean.setLocation(location);
            factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
            KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore());
            assertTrue(ex.getMessage().contains(location), "Exception message should be prefixed with the location");
            assertTrue(ex.getMessage().contains("simulated I/O error"), "Original IOException message should be part of the wrapper");
            assertNotNull(ex.getCause(), "Original cause should be preserved");
        }
    }

    /**
     * Simulates a malformed URL where {@link LocationUtil#urlForResource(String)}
     * itself throws an {@link IOException}. The factory should wrap this in a
     * {@link KeyStoreException} that prefixes the location.
     */
    @Test
    void createKeyStore_malformedUrl_wrappedInKeyStoreException() {
        String location = ":::invalidurl:::";
        try (MockedStatic<LocationUtil> mockedUtil = mockStatic(LocationUtil.class)) {
            mockedUtil.when(() -> LocationUtil.urlForResource(location)).thenThrow(new IOException("Invalid URL"));
            factoryBean.setLocation(location);
            factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
            KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore());
            assertTrue(ex.getMessage().contains(location), "Exception message should contain the malformed location");
            assertTrue(ex.getMessage().contains("Invalid URL"), "Original IOException message should be included");
            assertNotNull(ex.getCause(), "Original cause should be preserved");
        }
    }
}