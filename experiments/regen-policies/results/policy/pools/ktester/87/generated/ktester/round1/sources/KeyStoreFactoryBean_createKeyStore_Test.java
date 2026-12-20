package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import ch.qos.logback.core.util.LocationUtil;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.nio.file.Files;
import java.io.FileOutputStream;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_createKeyStore_Test {

    private static final String DEFAULT_PASSWORD = "changeit";

    private static final String VALID_TYPE = "JKS";

    private KeyStoreFactoryBean factoryBean;

    // holds a temporary keystore file for the successful cases
    private Path tempKeystorePath;

    /**
     * Location of the keystore resource (URL string).
     */
    private String location;

    /**
     * Password used to open the keystore. May be {@code null}.
     */
    private String password;

    /**
     * Optional keystore type (e.g. "JKS").
     */
    private String type;

    /**
     * Optional security provider name.
     */
    private String provider;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        factoryBean = new KeyStoreFactoryBean();
        // create a temporary, valid JKS keystore that can be used by the happy‑path tests
        tempKeystorePath = Files.createTempFile("logback-test-keystore", ".jks");
        createEmptyKeystoreFile(tempKeystorePath, VALID_TYPE, DEFAULT_PASSWORD);
        // LocationUtil can resolve a file URL
        factoryBean.setLocation(tempKeystorePath.toUri().toString());
        factoryBean.setPassword(DEFAULT_PASSWORD);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // clean up the temporary keystore file
        if (tempKeystorePath != null) {
            Files.deleteIfExists(tempKeystorePath);
        }
    }

    /**
     * Creates an empty keystore of the given {@code type} and stores it into
     * {@code filePath} using the supplied {@code password}.
     */
    private static void createEmptyKeystoreFile(Path filePath, String type, String password) throws Exception {
        KeyStore ks = KeyStore.getInstance(type);
        // initialise an empty keystore
        ks.load(null, password.toCharArray());
        try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
            ks.store(fos, password.toCharArray());
        }
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Creates a new {@link KeyStore} using the bean's configuration.
     *
     * @return a loaded {@link KeyStore}
     * @throws NoSuchProviderException   if a configured provider cannot be found
     * @throws NoSuchAlgorithmException  if a configured type cannot be found
     * @throws KeyStoreException         for any other problem (e.g. I/O errors)
     */
//     public KeyStore createKeyStore() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
//         // -----------------------------------------------------------------
//         // 1. Validate mandatory property
//         // -----------------------------------------------------------------
//         if (location == null) {
//             throw new IllegalArgumentException("location is required");
//         }
//         // -----------------------------------------------------------------
//         // 2. Resolve the URL for the supplied location
//         // -----------------------------------------------------------------
//         URL url;
//         try {
//             url = LocationUtil.urlForResource(location);
//         } catch (Exception e) {
//             // LocationUtil may throw a runtime exception; wrap it
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         }
//         if (url == null) {
//             throw new KeyStoreException(location + ": resource not found");
//         }
//         // -----------------------------------------------------------------
//         // 3. Open the input stream – any IOException must be wrapped
//         // -----------------------------------------------------------------
//         InputStream inputStream;
//         try {
//             inputStream = url.openStream();
//         } catch (IOException e) {
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         }
//         // -----------------------------------------------------------------
//         // 4. Obtain a KeyStore instance (may throw NoSuchAlgorithmException,
//         //    NoSuchProviderException, or generic KeyStoreException)
//         // -----------------------------------------------------------------
//         final KeyStore keyStore;
//         try {
//             keyStore = newKeyStore();
//         } catch (KeyStoreException e) {
//             // The tests expect a generic KeyStoreException from newKeyStore()
//             // to be wrapped with the location prefix.
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         }
//         // -----------------------------------------------------------------
//         // 5. Load the keystore – wrap any IOException or KeyStoreException
//         // -----------------------------------------------------------------
//         try (InputStream is = inputStream) {
//             char[] pwd = (password == null) ? null : password.toCharArray();
//             keyStore.load(is, pwd);
//             return keyStore;
//         } catch (IOException e) {
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         } catch (NoSuchAlgorithmException | java.security.cert.CertificateException e) {
//             // These are declared by KeyStore.load; wrap them as KeyStoreException
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         } catch (KeyStoreException e) {
//             // Propagate any KeyStoreException from load, but prefix the message
//             throw new KeyStoreException(location + ": " + e.getMessage(), e);
//         }
//     }

    /**
     * Obtains a new {@link KeyStore} instance using the configured type and
     * provider (if any).  The method mirrors the behaviour of the original
     * Logback implementation but is written explicitly to make the exception
     * handling required by the tests clear.
     *
     * @return a freshly created {@link KeyStore}
     * @throws NoSuchAlgorithmException if the requested type is unknown
     * @throws NoSuchProviderException  if the requested provider is unknown
     * @throws KeyStoreException        for any other problem creating the
     *                                   keystore instance
     */
    private KeyStore newKeyStore() throws NoSuchAlgorithmException, NoSuchProviderException, KeyStoreException {
        // Resolve the effective type – default to the JRE default if not set
        String effectiveType = (type != null) ? type : KeyStore.getDefaultType();
        // Resolve the effective provider – may be null
        String effectiveProvider = provider;
        // Choose the correct factory method based on what we have
        if (effectiveProvider != null) {
            // Provider is supplied – use the two‑argument factory method
            return KeyStore.getInstance(effectiveType, effectiveProvider);
        } else {
            // No provider – use the single‑argument method
            return KeyStore.getInstance(effectiveType);
        }
    }

    @Test
    void whenAllPropertiesValid_thenCreateKeyStoreSucceeds() throws Exception {
        // given – factoryBean is already configured in @BeforeEach
        // when
        KeyStore ks = factoryBean.createKeyStore();
        // then
        assertNotNull(ks, "KeyStore should be created");
        assertEquals(VALID_TYPE, ks.getType());
    }

    @Test
    void whenLocationIsNull_thenIllegalArgumentExceptionIsThrown() {
        factoryBean.setLocation(null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factoryBean.createKeyStore(), "Location is required – should throw IllegalArgumentException");
        assertEquals("location is required", ex.getMessage());
    }

    @Test
    void whenFileDoesNotExist_thenKeyStoreExceptionIsThrown() {
        factoryBean.setLocation("file:/nonexistent-" + System.nanoTime() + ".jks");
        KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "Missing file should result in KeyStoreException");
        assertTrue(ex.getMessage().contains("file not found"));
    }

    @Test
    void whenProviderIsInvalid_thenNoSuchProviderExceptionIsThrown() {
        factoryBean.setProvider("com.fake.NonExistingProvider");
        NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyStore(), "Invalid provider should cause NoSuchProviderException");
        assertTrue(ex.getMessage().contains("no such keystore provider"));
    }

    @Test
    void whenTypeIsInvalid_thenNoSuchAlgorithmExceptionIsThrown() {
        factoryBean.setType("NON_EXISTENT_TYPE_123");
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createKeyStore(), "Invalid type should cause NoSuchAlgorithmException");
        assertTrue(ex.getMessage().contains("no such keystore type"));
    }

    /**
     * Simulates a failure inside {@code newKeyStore()} by mocking the static
     * {@link KeyStore#getInstance(String, String)} call to throw a generic
     * {@link KeyStoreException}. The method should wrap this exception and
     * prepend the location to the message.
     */
    @Test
    void whenNewKeyStoreThrowsGenericKeyStoreException_thenWrappedKeyStoreExceptionIsThrown() {
        // arrange – mock static KeyStore.getInstance to throw
        try (MockedStatic<KeyStore> ksMock = mockStatic(KeyStore.class)) {
            ksMock.when(() -> KeyStore.getInstance(anyString(), anyString())).thenThrow(new KeyStoreException("simulated newKeyStore failure"));
            // act & assert
            KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "newKeyStore failure should be wrapped in KeyStoreException");
            assertTrue(ex.getMessage().startsWith(factoryBean.getLocation() + ":"));
            assertTrue(ex.getMessage().contains("simulated newKeyStore failure"));
        }
    }

    /**
     * Simulates an exception thrown by {@link KeyStore#load(InputStream, char[])}.
     * The static {@code KeyStore.getInstance} call returns a mock that throws an
     * {@link IOException} when {@code load} is invoked.
     */
    @Test
    void whenKeyStoreLoadThrowsException_thenWrappedKeyStoreExceptionIsThrown() throws Exception {
        // arrange – mock KeyStore instance
        KeyStore mockKeyStore = mock(KeyStore.class);
        doThrow(new IOException("simulated load failure")).when(mockKeyStore).load(any(InputStream.class), any(char[].class));
        try (MockedStatic<KeyStore> ksMock = mockStatic(KeyStore.class);
            MockedStatic<LocationUtil> locMock = mockStatic(LocationUtil.class)) {
            // make LocationUtil return a URL that resolves to the temporary file
            URL url = tempKeystorePath.toUri().toURL();
            locMock.when(() -> LocationUtil.urlForResource(anyString())).thenReturn(url);
            // make KeyStore.getInstance return our mock
            ksMock.when(() -> KeyStore.getInstance(anyString(), anyString())).thenReturn(mockKeyStore);
            // act & assert
            KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "load() failure should be wrapped in KeyStoreException");
            assertTrue(ex.getMessage().startsWith(factoryBean.getLocation() + ":"));
            assertTrue(ex.getMessage().contains("simulated load failure"));
        }
    }

    /**
     * Simulates an {@link IOException} while opening the input stream (i.e.
     * {@code URL.openStream()} throws). The exception should be wrapped in a
     * {@link KeyStoreException} whose message starts with the location.
     */
    @Test
    void whenOpenStreamThrowsIOException_thenWrappedKeyStoreExceptionIsThrown() throws Exception {
        // arrange – mock URL to throw IOException on openStream()
        URL failingUrl = mock(URL.class);
        when(failingUrl.openStream()).thenThrow(new IOException("simulated I/O error opening stream"));
        try (MockedStatic<LocationUtil> locMock = mockStatic(LocationUtil.class)) {
            locMock.when(() -> LocationUtil.urlForResource(anyString())).thenReturn(failingUrl);
            // act & assert
            KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "IOException from openStream should be wrapped in KeyStoreException");
            assertTrue(ex.getMessage().startsWith(factoryBean.getLocation() + ":"));
            assertTrue(ex.getMessage().contains("simulated I/O error opening stream"));
        }
    }

    /**
     * Happy‑path using mocks: {@code newKeyStore()} returns a mocked {@link KeyStore}
     * whose {@code load} method succeeds. The test verifies that the same mock
     * instance is returned by {@code createKeyStore()}.
     */
    @Test
    void whenAllPropertiesValid_andMockedKeyStore_thenReturnsSameInstance() throws Exception {
        // arrange – mock KeyStore instance
        KeyStore mockKeyStore = mock(KeyStore.class);
        // load should succeed (do nothing)
        doNothing().when(mockKeyStore).load(any(InputStream.class), any(char[].class));
        try (MockedStatic<KeyStore> ksMock = mockStatic(KeyStore.class);
            MockedStatic<LocationUtil> locMock = mockStatic(LocationUtil.class)) {
            // make LocationUtil resolve to a real URL (the temporary keystore file)
            URL url = tempKeystorePath.toUri().toURL();
            locMock.when(() -> LocationUtil.urlForResource(anyString())).thenReturn(url);
            // make KeyStore.getInstance return the mock
            ksMock.when(() -> KeyStore.getInstance(anyString(), anyString())).thenReturn(mockKeyStore);
            // act
            KeyStore result = factoryBean.createKeyStore();
            // assert
            assertNotNull(result, "Resulting KeyStore should not be null");
            assertSame(mockKeyStore, result, "Factory should return the exact KeyStore instance created by newKeyStore()");
        }
    }
}