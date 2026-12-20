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

    private static final String DUMMY_PASSWORD = "changeit";
    private File tempKeystoreFile;

    /**
     * Creates a temporary JKS keystore file that contains a single dummy entry.
     */
    private File createTempJksKeystore() throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, DUMMY_PASSWORD.toCharArray());

        // store to temp file
        File f = File.createTempFile("test-keystore", ".jks");
        try (FileOutputStream out = new FileOutputStream(f)) {
            ks.store(out, DUMMY_PASSWORD.toCharArray());
        }
        f.deleteOnExit();
        return f;
    }

    @Before
    public void setUp() throws Exception {
        tempKeystoreFile = createTempJksKeystore();
    }

    @After
    public void tearDown() {
        if (tempKeystoreFile != null && tempKeystoreFile.exists()) {
            tempKeystoreFile.delete();
        }
    }

    // -------------------------------------------------------------------------
    // Getter / Setter behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testLocationGetterSetter() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("classpath:mykeystore.jks");
        assertEquals("classpath:mykeystore.jks", bean.getLocation());
    }

    @Test
    public void testProviderGetterSetter() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setProvider("SUN");
        assertEquals("SUN", bean.getProvider());
    }

    @Test
    public void testTypeGetterSetterAndDefault() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // default
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        bean.setType("PKCS12");
        assertEquals("PKCS12", bean.getType());
    }

    @Test
    public void testPasswordGetterSetterAndDefault() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // default
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());

        bean.setPassword("mySecret");
        assertEquals("mySecret", bean.getPassword());
    }

    // -------------------------------------------------------------------------
    // createKeyStore happy path (no provider, default type)
    // -------------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreSuccessWithDefaults() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        // use default type and password
        bean.setPassword(DUMMY_PASSWORD);

        KeyStore ks = bean.createKeyStore();
        assertNotNull(ks);
        // The keystore should be of the default type
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, ks.getType());
    }

    @Test
    public void testCreateKeyStoreSuccessWithExplicitProviderAndType() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setPassword(DUMMY_PASSWORD);
        bean.setProvider("SUN");               // common JCE provider
        bean.setType("JKS");                   // explicit type

        KeyStore ks = bean.createKeyStore();
        assertNotNull(ks);
        assertEquals("JKS", ks.getType());
    }

    // -------------------------------------------------------------------------
    // createKeyStore error handling
    // -------------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreLocationRequired() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // location not set
        bean.createKeyStore();
    }

    @Test
    public void testCreateKeyStoreNoSuchProvider() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setPassword(DUMMY_PASSWORD);
        bean.setProvider("NON_EXISTENT_PROVIDER");
        bean.setType("JKS");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException ex) {
            assertTrue(ex.getMessage().contains("NON_EXISTENT_PROVIDER"));
        }
    }

    @Test
    public void testCreateKeyStoreNoSuchAlgorithm() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setPassword(DUMMY_PASSWORD);
        // bogus type, provider left null to use default provider
        bean.setType("NON_EXISTENT_TYPE");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue(ex.getMessage().contains("NON_EXISTENT_TYPE"));
        }
    }

    @Test
    public void testCreateKeyStoreFileNotFound() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // point to a non‑existent file
        bean.setLocation(new File("nonexistent-file.jks").toURI().toURL().toString());
        bean.setPassword(DUMMY_PASSWORD);
        bean.setType("JKS");

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException");
        } catch (KeyStoreException ex) {
            assertTrue(ex.getMessage().contains("file not found"));
        }
    }

    @Test
    public void testCreateKeyStoreOtherExceptionWrapped() throws Exception {
        // Create a plain text file (not a keystore) to provoke a generic exception during load
        File txtFile = File.createTempFile("not-a-keystore", ".txt");
        txtFile.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(txtFile)) {
            out.write("just some text".getBytes("UTF-8"));
        }

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(txtFile.toURI().toURL().toString());
        bean.setPassword(DUMMY_PASSWORD);
        bean.setType("JKS");

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException");
        } catch (KeyStoreException ex) {
            // The message should contain the original IOException message
            assertTrue(ex.getMessage().contains(txtFile.getAbsolutePath()));
            assertNotNull(ex.getCause());
        }
    }

    // -------------------------------------------------------------------------
    // Helper to verify that LocationUtil.urlForResource is used correctly
    // -------------------------------------------------------------------------

    @Test
    public void testLocationUtilUrlResolution() throws Exception {
        // Use a classpath resource (the temporary keystore file is on the filesystem,
        // but we can also test a classpath location by copying it to the test resources
        // folder. For simplicity we verify that a well‑formed URL is returned.)
        String location = tempKeystoreFile.toURI().toURL().toString();
        URL url = LocationUtil.urlForResource(location);
        assertNotNull(url);
        assertEquals(location, url.toString());
    }
}
