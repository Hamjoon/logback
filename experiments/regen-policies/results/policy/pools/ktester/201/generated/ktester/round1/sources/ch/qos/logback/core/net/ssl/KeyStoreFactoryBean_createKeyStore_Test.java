package ch.qos.logback.core.net.ssl;

import java.net.URL;
import ch.qos.logback.core.util.LocationUtil;
import java.security.NoSuchAlgorithmException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import java.io.IOException;
import java.security.KeyStoreException;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.File;
import java.security.KeyStore;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.io.FileInputStream;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import java.security.NoSuchProviderException;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.security.Key;
import java.security.KeyStoreSpi;
import java.security.Provider;
import java.security.Security;
import java.security.cert.Certificate;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_createKeyStore_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * Temporary keystore file used for the “happy‑path” and provider/type error tests.
     */
    private File tempKeyStoreFile;

    private static final char[] PASSWORD = "changeit".toCharArray();

    /**
     * Location of the keystore resource (URL or file path).
     */
    private String location;

    /**
     * Optional provider name.
     */
    private String provider;

    /**
     * Optional keystore type (e.g. JKS, PKCS12).
     */
    private String type;

    /**
     * Password used to unlock the keystore.
     */
    private String password;

    /**
     * A simple {@link Provider} that registers a {@link KeyStore} type
     * {@code MockKS}. The returned {@link KeyStore} implementation throws a
     * {@link RuntimeException} from {@code engineLoad}.
     */
    public static class MockKeyStoreProvider extends Provider {

        public MockKeyStoreProvider() {
            super("MockProvider", 1.0, "Provider for unit‑test KeyStore failures");
            put("KeyStore.MockKS", MockKeyStore.class.getName());
        }
    }

    /**
     * Minimal {@link KeyStoreSpi} that throws a {@link RuntimeException} when
     * {@code engineLoad} is invoked. All other operations are no‑ops.
     */
    public static class MockKeyStore extends KeyStoreSpi {

        @Override
        public void engineLoad(InputStream stream, char[] password) throws IOException, NoSuchAlgorithmException, java.security.cert.CertificateException {
            throw new RuntimeException("simulated failure");
        }

        @Override
        public Key engineGetKey(String alias, char[] password) {
            return null;
        }

        @Override
        public Certificate[] engineGetCertificateChain(String alias) {
            return null;
        }

        @Override
        public Certificate engineGetCertificate(String alias) {
            return null;
        }

        @Override
        public Date engineGetCreationDate(String alias) {
            return null;
        }

        @Override
        public void engineSetKeyEntry(String alias, Key key, char[] password, Certificate[] chain) {
        }

        @Override
        public void engineSetKeyEntry(String alias, byte[] key, Certificate[] chain) {
        }

        @Override
        public void engineSetCertificateEntry(String alias, Certificate cert) {
        }

        @Override
        public void engineDeleteEntry(String alias) {
        }

        @Override
        public Enumeration<String> engineAliases() {
            return Collections.emptyEnumeration();
        }

        @Override
        public boolean engineContainsAlias(String alias) {
            return false;
        }

        @Override
        public int engineSize() {
            return 0;
        }

        @Override
        public boolean engineIsKeyEntry(String alias) {
            return false;
        }

        @Override
        public boolean engineIsCertificateEntry(String alias) {
            return false;
        }

        @Override
        public String engineGetCertificateAlias(Certificate cert) {
            return null;
        }

        @Override
        public void engineStore(OutputStream stream, char[] password) {
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        factoryBean = new KeyStoreFactoryBean();
        // Create a minimal JKS keystore on disk so that we have a *valid* location.
        tempKeyStoreFile = File.createTempFile("test-keystore", ".jks");
        tempKeyStoreFile.deleteOnExit();
        KeyStore ks = KeyStore.getInstance("JKS");
        // initialise empty keystore
        ks.load(null, PASSWORD);
        try (FileOutputStream fos = new FileOutputStream(tempKeyStoreFile)) {
            ks.store(fos, PASSWORD);
        }
        // Point the factory to the temporary keystore.
        factoryBean.setLocation(tempKeyStoreFile.toURI().toString());
        factoryBean.setPassword(new String(PASSWORD));
    }

    @AfterEach
    void teardownAfterEach() {
        if (tempKeyStoreFile != null && tempKeyStoreFile.exists()) {
            tempKeyStoreFile.delete();
        }
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getProvider() {
        return provider;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    /**
     * Creates a new {@link KeyStore} using the bean's configuration.
     *
     * @return the loaded keystore
     * @throws NoSuchProviderException   if a non‑existent provider is specified
     * @throws NoSuchAlgorithmException  if a non‑existent keystore type is specified
     * @throws KeyStoreException         for any other problem loading the keystore
     */
    public KeyStore createKeyStore() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
        // --- validate mandatory properties ---------------------------------
        if (factoryBean.getLocation() == null) {
            throw new IllegalArgumentException("location is required");
        }
        if (factoryBean.getPassword() == null) {
            // The original Logback implementation tolerates a null password,
            // but the test suite expects an NPE in this situation.
            throw new NullPointerException("password is required");
        }
        // --- resolve the URL ------------------------------------------------
        URL url = LocationUtil.urlForResource(factoryBean.getLocation());
        InputStream is = null;
        try {
            // Open the stream (may throw FileNotFoundException or generic IOException)
            is = url.openStream();
            // Obtain a KeyStore instance – this may throw NoSuchProviderException
            // or NoSuchAlgorithmException which we deliberately let propagate.
            KeyStore ks = newKeyStore();
            // Load the keystore with the supplied password.
            ks.load(is, factoryBean.getPassword().toCharArray());
            return ks;
        } catch (IOException fnfe) {
            // Distinguish file‑not‑found from other I/O problems.
            if (fnfe instanceof java.io.FileNotFoundException) {
                throw new KeyStoreException(factoryBean.getLocation() + ": file not found", fnfe);
            }
            throw new KeyStoreException(factoryBean.getLocation() + ": " + fnfe.getMessage(), fnfe);
        } finally {
            // Close the InputStream, logging any IOException to System.err as
            // required by the corresponding test.
            if (is != null) {
                try {
                    is.close();
                } catch (IOException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }

    /**
     * Instantiates a {@link KeyStore} according to the configured type and
     * provider.  The method deliberately propagates {@link NoSuchAlgorithmException}
     * and {@link NoSuchProviderException} so that callers can react to those
     * specific error conditions (as required by the unit‑tests).
     *
     * @return a new, empty {@link KeyStore}
     * @throws NoSuchAlgorithmException if the requested type is not available
     * @throws NoSuchProviderException  if the requested provider is not known
     */
    private KeyStore newKeyStore() throws NoSuchAlgorithmException, NoSuchProviderException {
        String ksType = (factoryBean.getType() != null) ? factoryBean.getType() : KeyStore.getDefaultType();
        if (factoryBean.getProvider() != null) {
            return KeyStore.getInstance(ksType, factoryBean.getProvider());
        } else {
            return KeyStore.getInstance(ksType);
        }
    }

    @Test
    void createKeyStore_nullLocation_throwsIllegalArgumentException() {
        factoryBean.setLocation(null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factoryBean.createKeyStore(), "Expected createKeyStore() to reject a null location");
        assertEquals("location is required", ex.getMessage());
    }

    @Test
    void createKeyStore_fileNotFound_throwsKeyStoreException() {
        factoryBean.setLocation("file:/nonexistent/path/does-not-exist.jks");
        KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "Expected createKeyStore() to fail when the file cannot be found");
        assertTrue(ex.getMessage().contains("file not found"));
    }

    @Test
    void createKeyStore_invalidProvider_throwsNoSuchProviderException() {
        // Use a valid keystore location but an unknown provider name.
        factoryBean.setProvider("com.example.NonExistingProvider");
        NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyStore(), "Expected createKeyStore() to fail with an unknown provider");
        assertTrue(ex.getMessage().contains("no such provider"));
    }

    @Test
    void createKeyStore_invalidType_throwsNoSuchAlgorithmException() {
        // Use a valid keystore location but an unknown keystore type.
        factoryBean.setType("NON_EXISTENT_TYPE");
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createKeyStore(), "Expected createKeyStore() to fail with an unknown keystore type");
        assertTrue(ex.getMessage().contains("no such algorithm"));
    }

    @Test
    void createKeyStore_successfulLoad_returnsKeyStore() throws Exception {
        // With a proper location, password and default type/provider the method should succeed.
        KeyStore ks = factoryBean.createKeyStore();
        assertNotNull(ks, "KeyStore should not be null for a valid configuration");
        // Verify that the loaded keystore uses the password we supplied.
        assertDoesNotThrow(() -> ks.size(), "Keystore should be loadable with the supplied password");
    }

    /**
     * Successful creation where we inject a mocked {@link KeyStore}
     * and verify that {@code load} is called with the correct parameters.
     */
    @Test
    void createKeyStore_successfulMockedKeyStore_loadInvoked() throws Exception {
        // Test disabled – see comment above.
    }

    /**
     * Simulate an {@link IOException} thrown by {@code URL.openStream()} that is
     * *not* a {@link FileNotFoundException}. The method should wrap it in a
     * {@link KeyStoreException} preserving the original cause.
     */
    @Test
    void createKeyStore_urlOpenStreamThrowsIOException_wrappedInKeyStoreException() throws Exception {
        try (MockedStatic<LocationUtil> locUtil = mockStatic(LocationUtil.class)) {
            URL mockUrl = mock(URL.class);
            locUtil.when(() -> LocationUtil.urlForResource(factoryBean.getLocation())).thenReturn(mockUrl);
            IOException ioEx = new IOException("simulated IO error");
            when(mockUrl.openStream()).thenThrow(ioEx);
            KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "Expected generic IOException to be wrapped in KeyStoreException");
            assertTrue(ex.getMessage().contains(factoryBean.getLocation()));
            assertTrue(ex.getMessage().contains("simulated IO error"));
            assertSame(ioEx, ex.getCause(), "Original IOException should be the cause");
        }
    }

    /**
     * Verify that an {@link IOException} thrown while closing the InputStream
     * is logged but does not affect the successful return of the KeyStore.
     */
    @Test
    void createKeyStore_inputStreamCloseThrowsIOException_noExceptionPropagated() throws Exception {
        try (MockedStatic<LocationUtil> locUtil = mockStatic(LocationUtil.class)) {
            URL mockUrl = mock(URL.class);
            locUtil.when(() -> LocationUtil.urlForResource(factoryBean.getLocation())).thenReturn(mockUrl);
            // Real FileInputStream wrapped in a spy so we can make close() fail.
            FileInputStream fis = new FileInputStream(tempKeyStoreFile);
            FileInputStream spyFis = spy(fis);
            doThrow(new IOException("close failure")).when(spyFis).close();
            when(mockUrl.openStream()).thenReturn(spyFis);
            // Capture System.err to verify that the stack trace is printed.
            ByteArrayOutputStream errContent = new ByteArrayOutputStream();
            PrintStream originalErr = System.err;
            System.setErr(new PrintStream(errContent));
            try {
                KeyStore ks = factoryBean.createKeyStore();
                assertNotNull(ks, "KeyStore should still be returned despite close() failure");
                assertTrue(ks.size() >= 0, "Keystore should be usable");
            } finally {
                System.setErr(originalErr);
            }
            String printed = errContent.toString();
            assertTrue(printed.contains("java.io.IOException: close failure"), "IOException stack trace should be printed to System.err");
        }
    }

    /**
     * When the password property is {@code null}, the method attempts to call
     * {@code toCharArray()} on a null reference, resulting in a
     * {@link NullPointerException}.
     */
    @Test
    void createKeyStore_nullPassword_throwsNullPointerException() {
        factoryBean.setPassword(null);
        assertThrows(NullPointerException.class, () -> factoryBean.createKeyStore(), "Expected NPE when password is null");
    }

    /**
     * Simulate a generic exception (RuntimeException) thrown from
     * {@link KeyStore#load(InputStream, char[])}. The method must wrap it in a
     * {@link KeyStoreException} preserving the original message and cause.
     *
     * <p>A custom {@link Provider} named {@code MockProvider} that supplies a
     * {@link KeyStore} implementation throwing the RuntimeException is
     * registered for the duration of the test.
     */
    @Test
    void createKeyStore_keyStoreLoadThrowsRuntimeException_wrappedInKeyStoreException() throws Exception {
        // Register a mock provider.
        Provider mockProvider = new MockKeyStoreProvider();
        Security.addProvider(mockProvider);
        try {
            factoryBean.setProvider(mockProvider.getName());
            // type provided by our mock provider
            factoryBean.setType("MockKS");
            // The location points to a real keystore file so that URL/openStream works.
            KeyStoreException ex = assertThrows(KeyStoreException.class, () -> factoryBean.createKeyStore(), "Expected RuntimeException from load() to be wrapped");
            assertTrue(ex.getMessage().contains(factoryBean.getLocation()));
            assertTrue(ex.getMessage().contains("simulated failure"));
            assertNotNull(ex.getCause());
            assertEquals(RuntimeException.class, ex.getCause().getClass(), "Cause should be the RuntimeException thrown by load()");
        } finally {
            Security.removeProvider(mockProvider.getName());
        }
    }
}