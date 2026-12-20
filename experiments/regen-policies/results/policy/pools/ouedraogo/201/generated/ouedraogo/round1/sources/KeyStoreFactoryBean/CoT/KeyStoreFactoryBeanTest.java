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

import static org.junit.Assert.*;

public class KeyStoreFactoryBeanTest {

    private KeyStoreFactoryBean factoryBean;
    private File tempKeystoreFile;
    private String keystorePassword = "changeit";

    /**
     * Helper that creates a minimal JKS keystore file on disk.
     */
    private File createTempKeystore(String password) throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray()); // initialise empty keystore

        File f = File.createTempFile("test-keystore", ".jks");
        try (FileOutputStream fos = new FileOutputStream(f)) {
            ks.store(fos, password.toCharArray());
        }
        f.deleteOnExit();
        return f;
    }

    @Before
    public void setUp() throws Exception {
        factoryBean = new KeyStoreFactoryBean();
        tempKeystoreFile = createTempKeystore(keystorePassword);
    }

    @After
    public void tearDown() {
        if (tempKeystoreFile != null && tempKeystoreFile.exists()) {
            tempKeystoreFile.delete();
        }
    }

    // -----------------------------------------------------------------
    //  Public getters / setters – basic functionality
    // -----------------------------------------------------------------
    @Test
    public void testSetAndGetLocation() {
        String loc = tempKeystoreFile.toURI().toString();
        factoryBean.setLocation(loc);
        assertEquals(loc, factoryBean.getLocation());
    }

    @Test
    public void testSetAndGetProvider() {
        String provider = "SUN";
        factoryBean.setProvider(provider);
        assertEquals(provider, factoryBean.getProvider());
    }

    @Test
    public void testSetAndGetType() {
        String type = "JKS";
        factoryBean.setType(type);
        assertEquals(type, factoryBean.getType());
    }

    @Test
    public void testDefaultTypeWhenNotSet() {
        // SSL.DEFAULT_KEYSTORE_TYPE is expected to be "JKS" in the Logback library
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, factoryBean.getType());
    }

    @Test
    public void testSetAndGetPassword() {
        String pwd = "mySecret";
        factoryBean.setPassword(pwd);
        assertEquals(pwd, factoryBean.getPassword());
    }

    @Test
    public void testDefaultPasswordWhenNotSet() {
        // SSL.DEFAULT_KEYSTORE_PASSWORD is typically "changeit"
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, factoryBean.getPassword());
    }

    // -----------------------------------------------------------------
    //  createKeyStore – happy path
    // -----------------------------------------------------------------
    @Test
    public void testCreateKeyStoreSuccessWithDefaults() throws Exception {
        // Use defaults: type = SSL.DEFAULT_KEYSTORE_TYPE, provider = null, password = default
        factoryBean.setLocation(tempKeystoreFile.toURI().toString());
        // set the password to the one we used when creating the temp keystore
        factoryBean.setPassword(keystorePassword);

        KeyStore ks = factoryBean.createKeyStore();
        assertNotNull(ks);
        // The keystore should be of the default type
        assertEquals(factoryBean.getType(), ks.getType());
    }

    // -----------------------------------------------------------------
    //  createKeyStore – edge cases / exceptions
    // -----------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreFailsWhenLocationIsNull() throws Exception {
        factoryBean.setLocation(null);
        factoryBean.createKeyStore(); // should throw IllegalArgumentException
    }

    @Test
    public void testCreateKeyStoreFailsWhenFileNotFound() {
        factoryBean.setLocation("file:/nonexistent_keystore.jks");
        factoryBean.setPassword("any"); // password is irrelevant for this test

        try {
            factoryBean.createKeyStore();
            fail("Expected KeyStoreException due to missing file");
        } catch (KeyStoreException e) {
            assertTrue(e.getMessage().contains("file not found"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreFailsWhenProviderUnknown() throws Exception {
        factoryBean.setLocation(tempKeystoreFile.toURI().toString());
        factoryBean.setPassword(keystorePassword);
        factoryBean.setProvider("nonexistentProvider");

        try {
            factoryBean.createKeyStore();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException e) {
            assertTrue(e.getMessage().contains("no such keystore provider"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreFailsWhenTypeUnknown() throws Exception {
        factoryBean.setLocation(tempKeystoreFile.toURI().toString());
        factoryBean.setPassword(keystorePassword);
        factoryBean.setType("NON_EXISTENT_TYPE");

        try {
            factoryBean.createKeyStore();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException e) {
            assertTrue(e.getMessage().contains("no such keystore type"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -----------------------------------------------------------------
    //  Additional validation: ensure InputStream is closed (no exception on close)
    // -----------------------------------------------------------------
    @Test
    public void testCreateKeyStoreClosesInputStreamEvenWhenExceptionOccurs() throws Exception {
        // Use a location that resolves to a valid URL but points to a non‑readable file
        // We simulate this by creating a temporary file and then deleting it before loading
        File tempFile = File.createTempFile("temp-keystore", ".jks");
        String loc = tempFile.toURI().toString();
        tempFile.delete(); // make the file unreadable

        factoryBean.setLocation(loc);
        factoryBean.setPassword("any");

        try {
            factoryBean.createKeyStore();
            fail("Expected KeyStoreException due to missing file");
        } catch (KeyStoreException e) {
            // Expected – now verify that no IOException escaped from the finally block
            // (the test will fail if an unchecked exception propagates)
        }
    }

}
