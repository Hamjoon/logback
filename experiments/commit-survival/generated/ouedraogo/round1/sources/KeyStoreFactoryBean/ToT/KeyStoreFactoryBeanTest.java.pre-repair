package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;

public class KeyStoreFactoryBeanTest {

    private static final String TEST_KEYSTORE_TYPE = "JKS";
    private static final String TEST_PROVIDER = null; // default provider
    private static final String TEST_PASSWORD = "changeit";

    private File tempKeyStoreFile;

    /**
     * Helper that creates a temporary, empty JKS keystore file on disk.
     */
    private File createTempKeyStoreFile(String password) throws Exception {
        KeyStore ks = KeyStore.getInstance(TEST_KEYSTORE_TYPE);
        ks.load(null, password.toCharArray()); // initialise empty keystore

        File f = File.createTempFile("test-keystore", ".jks");
        f.deleteOnExit();
        try (OutputStream out = new FileOutputStream(f)) {
            ks.store(out, password.toCharArray());
        }
        return f;
    }

    @Before
    public void setUp() throws Exception {
        tempKeyStoreFile = createTempKeyStoreFile(TEST_PASSWORD);
    }

    @After
    public void tearDown() {
        if (tempKeyStoreFile != null && tempKeyStoreFile.exists()) {
            tempKeyStoreFile.delete();
        }
    }

    /* --------------------------------------------------------------
     *  Simple getter / setter / default value tests
     * -------------------------------------------------------------- */

    @Test
    public void testLocationSetterGetter() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String loc = "classpath:mykeystore.jks";
        bean.setLocation(loc);
        assertEquals(loc, bean.getLocation());
    }

    @Test
    public void testTypeDefaultWhenNotSet() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());
    }

    @Test
    public void testPasswordDefaultWhenNotSet() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());
    }

    @Test
    public void testProviderGetterSetter() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String prov = "SUN";
        bean.setProvider(prov);
        assertEquals(prov, bean.getProvider());
    }

    @Test
    public void testPasswordSetterGetter() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setPassword(TEST_PASSWORD);
        assertEquals(TEST_PASSWORD, bean.getPassword());
    }

    @Test
    public void testTypeSetterGetter() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType(TEST_KEYSTORE_TYPE);
        assertEquals(TEST_KEYSTORE_TYPE, bean.getType());
    }

    /* --------------------------------------------------------------
     *  createKeyStore() successful path
     * -------------------------------------------------------------- */

    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // Use absolute file URL – LocationUtil supports "file:" scheme
        String locationUrl = new URL("file", null, tempKeyStoreFile.getAbsolutePath()).toString();
        bean.setLocation(locationUrl);
        bean.setType(TEST_KEYSTORE_TYPE);
        bean.setPassword(TEST_PASSWORD); // matches stored password
        bean.setProvider(TEST_PROVIDER); // null → default provider

        KeyStore ks = bean.createKeyStore();

        assertNotNull("KeyStore should be created", ks);
        assertEquals(TEST_KEYSTORE_TYPE, ks.getType());
        // The keystore we stored was empty, so size should be 0
        assertEquals(0, ks.size());
    }

    /* --------------------------------------------------------------
     *  createKeyStore() error handling
     * -------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreFailsWhenLocationMissing() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType(TEST_KEYSTORE_TYPE);
        bean.setPassword(TEST_PASSWORD);
        // location is never set → should throw IllegalArgumentException
        bean.createKeyStore();
    }

    @Test
    public void testCreateKeyStoreFileNotFound() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("file:/nonexistent/does-not-exist.jks");
        bean.setType(TEST_KEYSTORE_TYPE);
        bean.setPassword(TEST_PASSWORD);
        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because file does not exist");
        } catch (KeyStoreException e) {
            assertTrue(e.getMessage().contains("file not found"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreNoSuchProvider() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("file:" + tempKeyStoreFile.getAbsolutePath());
        bean.setType(TEST_KEYSTORE_TYPE);
        bean.setPassword(TEST_PASSWORD);
        bean.setProvider("NON_EXISTENT_PROVIDER");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException e) {
            assertTrue(e.getMessage().contains("no such keystore provider"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreNoSuchAlgorithm() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("file:" + tempKeyStoreFile.getAbsolutePath());
        bean.setPassword(TEST_PASSWORD);
        bean.setType("NON_EXISTENT_TYPE"); // invalid keystore type

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException e) {
            assertTrue(e.getMessage().contains("no such keystore type"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /* --------------------------------------------------------------
     *  newKeyStore() private method via reflection (covers provider logic)
     * -------------------------------------------------------------- */

    @Test
    public void testNewKeyStoreWithProvider() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType(TEST_KEYSTORE_TYPE);
        bean.setProvider("SUN"); // Sun provider is guaranteed on Oracle/OpenJDK

        // Use reflection to invoke the private newKeyStore() method
        java.lang.reflect.Method m = KeyStoreFactoryBean.class.getDeclaredMethod("newKeyStore");
        m.setAccessible(true);
        KeyStore ks = (KeyStore) m.invoke(bean);

        assertNotNull(ks);
        assertEquals(TEST_KEYSTORE_TYPE, ks.getType());
    }

    @Test
    public void testNewKeyStoreWithoutProvider() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType(TEST_KEYSTORE_TYPE);
        // provider left null

        java.lang.reflect.Method m = KeyStoreFactoryBean.class.getDeclaredMethod("newKeyStore");
        m.setAccessible(true);
        KeyStore ks = (KeyStore) m.invoke(bean);

        assertNotNull(ks);
        assertEquals(TEST_KEYSTORE_TYPE, ks.getType());
    }
}
