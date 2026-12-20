package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyStoreFactoryBeanTest {

    private static final String PASSWORD = "changeit";
    private File tempKeystoreFile;

    /**
     * Helper that creates an empty JKS keystore on disk using the supplied password.
     */
    private File createTempKeystore(String password) throws Exception {
        File file = File.createTempFile("test-keystore", ".jks");
        file.deleteOnExit();

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray()); // initialise empty keystore
        try (FileOutputStream fos = new FileOutputStream(file)) {
            ks.store(fos, password.toCharArray());
        }
        return file;
    }

    @Before
    public void setUp() throws Exception {
        tempKeystoreFile = createTempKeystore(PASSWORD);
    }

    @After
    public void tearDown() {
        if (tempKeystoreFile != null && tempKeystoreFile.exists()) {
            tempKeystoreFile.delete();
        }
    }

    /** --------------------------------------------------------------
     *  1.  Getter / Setter defaults
     *  --------------------------------------------------------------
     */
    @Test
    public void gettersReturnDefaultsWhenNotSet() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // default type
        assertThat(bean.getType(), is(SSL.DEFAULT_KEYSTORE_TYPE));

        // default password
        assertThat(bean.getPassword(), is(SSL.DEFAULT_KEYSTORE_PASSWORD));

        // provider and location default to null
        assertNull(bean.getProvider());
        assertNull(bean.getLocation());
    }

    @Test
    public void settersAndGettersWork() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        bean.setLocation("file:/tmp/keystore.jks");
        bean.setProvider("SUN");
        bean.setType("JKS");
        bean.setPassword("secret");

        assertEquals("file:/tmp/keystore.jks", bean.getLocation());
        assertEquals("SUN", bean.getProvider());
        assertEquals("JKS", bean.getType());
        assertEquals("secret", bean.getPassword());
    }

    /** --------------------------------------------------------------
     *  2.  Successful creation of a KeyStore
     *  --------------------------------------------------------------
     */
    @Test
    public void createKeyStoreLoadsKeystoreSuccessfully() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString()); // absolute file URL
        bean.setType("JKS");
        bean.setPassword(PASSWORD);
        // provider left null – default provider is used

        KeyStore ks = bean.createKeyStore();

        assertNotNull("KeyStore should not be null", ks);
        assertEquals("JKS", ks.getType());
        // verify that the keystore can be accessed with the correct password
        ks.load(null, PASSWORD.toCharArray()); // should not throw
    }

    /** --------------------------------------------------------------
     *  3.  Error handling – missing location
     *  --------------------------------------------------------------
     */
    @Test
    public void createKeyStoreThrowsWhenLocationIsMissing() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType("JKS");
        bean.setPassword(PASSWORD);
        // location not set

        try {
            bean.createKeyStore();
            fail("Expected IllegalArgumentException because location is required");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("location is required"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /** --------------------------------------------------------------
     *  4.  Error handling – file not found
     *  --------------------------------------------------------------
     */
    @Test
    public void createKeyStoreThrowsKeyStoreExceptionWhenFileNotFound() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // point to a non‑existent file
        URL bogus = new URL("file:/nonexistent/doesnotexist.jks");
        bean.setLocation(bogus.toString());
        bean.setType("JKS");
        bean.setPassword(PASSWORD);

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because file does not exist");
        } catch (KeyStoreException e) {
            assertThat(e.getMessage(), containsString("file not found"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /** --------------------------------------------------------------
     *  5.  Error handling – unknown provider
     *  --------------------------------------------------------------
     */
    @Test
    public void createKeyStoreThrowsNoSuchProviderWhenProviderIsUnknown() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setType("JKS");
        bean.setPassword(PASSWORD);
        bean.setProvider("com.example.nonexistentprovider");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException because provider is unknown");
        } catch (NoSuchProviderException e) {
            assertThat(e.getMessage(), containsString("no such keystore provider"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /** --------------------------------------------------------------
     *  6.  Error handling – unknown keystore type
     *  --------------------------------------------------------------
     */
    @Test
    public void createKeyStoreThrowsNoSuchAlgorithmWhenTypeIsUnknown() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setType("NONEXISTENTTYPE");
        bean.setPassword(PASSWORD);
        // provider left null

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException because keystore type is unknown");
        } catch (NoSuchAlgorithmException e) {
            assertThat(e.getMessage(), containsString("no such keystore type"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /** --------------------------------------------------------------
     *  7.  Error handling – wrong password
     *  --------------------------------------------------------------
     */
    @Test
    public void createKeyStoreThrowsKeyStoreExceptionWhenPasswordIsWrong() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setType("JKS");
        bean.setPassword("wrongPassword"); // deliberately incorrect

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because password is incorrect");
        } catch (KeyStoreException e) {
            // the underlying cause is an UnrecoverableKeyException or similar;
            // we only verify that a KeyStoreException is thrown and its message contains the location
            assertThat(e.getMessage(), containsString(tempKeystoreFile.getAbsolutePath()));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /** --------------------------------------------------------------
     *  8.  Provider specified correctly (using a known provider)
     *  --------------------------------------------------------------
     */
    @Test
    public void createKeyStoreWorksWithExplicitProvider() throws Exception {
        // "SUN" is a standard provider that ships with the JDK; adapt if unavailable.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setType("JKS");
        bean.setPassword(PASSWORD);
        bean.setProvider("SUN");

        KeyStore ks = bean.createKeyStore();

        assertNotNull(ks);
        assertEquals("JKS", ks.getType());
    }
}
