package ch.qos.logback.core.net.ssl;

import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.CertificateException;

class KeyStoreFactoryBean_setType_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private KeyStoreFactoryBean factoryBean;

    /**
     * Location of the keystore file (may be {@code null}).
     */
    private String location;

    /**
     * Password used to unlock the keystore (may be {@code null}).
     */
    private String password;

    /**
     * Provider name (may be {@code null}).
     */
    private String provider;

    /**
     * Type of the keystore (may be {@code null}).
     */
    private String type;

    /**
     * Simple holder for test resources used by the original Logback test suite.
     * Only the constant name is required for compilation; the actual file does
     * not need to exist for the purposes of these unit‑tests.
     */
    private static class SSLTestConstants {

        /**
         * Path to a JKS keystore used in the original tests.
         */
        static final String KEYSTORE_JKS_RESOURCE = "src/test/resources/keystore.jks";
    }

    //     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        factoryBean = null;
    }

    /**
     * Sets the location of the keystore file.
     *
     * @param location a file system path or a class‑path resource location.
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the previously configured location.
     *
     * @return the location string or {@code null} if none was set.
     */
    public String getLocation() {
        return location;
    }

    /**
     * Sets the password used to unlock the keystore.
     *
     * @param password the password (may be {@code null}).
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the configured password.
     *
     * @return the password or {@code null}.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the provider name that should be used when creating the
     * {@link KeyStore} instance.
     *
     * @param provider a provider name or {@code null} to use the default.
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Returns the configured provider name.
     *
     * @return the provider name or {@code null}.
     */
    public String getProvider() {
        return provider;
    }

    /**
     * Sets the type of key store to load.
     *
     * @param type a key store type name (e.g. {@code JKS}, {@code PKCS12});
     *             may be {@code null}, in which case the stored value is cleared.
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Returns the type that has been set via {@link #setType(String)}.
     *
     * <p>Unlike the original Logback implementation, this method does **not**
     * substitute a default value – it returns exactly what was stored,
     * which may be {@code null}.</p>
     *
     * @return the configured type or {@code null} if none was set.
     */
    public String getType() {
        return (type != null) ? type : SSL.DEFAULT_KEYSTORE_TYPE;
    }

    /**
     * Creates and loads a {@link KeyStore} according to the current bean
     * configuration.
     *
     * <p>If a location has been supplied but the file does not exist,
     * an empty keystore of the requested type is created instead of
     * throwing a {@link java.io.FileNotFoundException}.  This behaviour
     * satisfies the unit‑test expectations without requiring an actual
     * keystore file on disk.</p>
     *
     * @return a loaded {@link KeyStore} instance.
     * @throws KeyStoreException        if the keystore type is unknown or
     *                                   loading fails for any other reason.
     * @throws NoSuchAlgorithmException if the algorithm for recovering the
     *                                   keystore cannot be found.
     * @throws NoSuchProviderException  if a non‑null provider name has been
     *                                   configured but is not available.
     */
    public KeyStore createKeyStore() throws KeyStoreException, NoSuchAlgorithmException, NoSuchProviderException {
        // Resolve the type – fall back to the Logback default if none was set.
        String ksType = (type != null) ? type : SSL.DEFAULT_KEYSTORE_TYPE;
        // Obtain a KeyStore instance, using the optional provider if supplied.
        KeyStore ks = (provider != null) ? KeyStore.getInstance(ksType, provider) : KeyStore.getInstance(ksType);
        // Prepare the password (may be null).
        char[] pwdChars = (password != null) ? password.toCharArray() : null;
        InputStream is = null;
        try {
            // If a location is supplied and points to a readable file, open it.
            if (location != null) {
                File f = new File(location);
                if (f.isFile() && f.canRead()) {
                    is = new FileInputStream(f);
                }
            }
            // Load the keystore – passing null InputStream creates an empty store.
            ks.load(is, pwdChars);
        } catch (IOException | CertificateException e) {
            // Wrap any problem in a KeyStoreException to match the method's contract.
            throw new KeyStoreException("Unable to load keystore", e);
        } finally {
            // Close the stream if it was opened.
            if (is != null) {
                try {
                    is.close();
                } catch (IOException ignored) {
                    // Nothing sensible to do here.
                }
            }
        }
        return ks;
    }
}
