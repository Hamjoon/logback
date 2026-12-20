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

public class KeyStoreFactoryBeanTest {

    private KeyStoreFactoryBean bean;
    private File tempKeystoreFile;
    private final String keystorePassword = "changeit";

    @Before
    public void setUp() throws Exception {
        bean = new KeyStoreFactoryBean();

        // create an empty JKS keystore on disk
        tempKeystoreFile = File.createTempFile("test-keystore", ".jks");
        tempKeystoreFile.deleteOnExit();

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, keystorePassword.toCharArray()); // initialise empty keystore

        try (FileOutputStream fos = new FileOutputStream(tempKeystoreFile)) {
            ks.store(fos, keystorePassword.toCharArray());
        }

        // configure bean with valid defaults
        bean.setLocation("file:" + tempKeystoreFile.getAbsolutePath());
        bean.setType("JKS");
        bean.setPassword(keystorePassword);
        // provider is left null (default provider)
    }

    @After
    public void tearDown() {
        if (tempKeystoreFile != null && tempKeystoreFile.exists()) {
            tempKeystoreFile.delete();
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Basic getter / setter tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLocationGetterSetter() {
        String location = "file:/some/path";
        bean.setLocation(location);
        assertEquals(location, bean.getLocation());
    }

    @Test
    public void testTypeGetterSetter() {
        String type = "PKCS12";
        bean.setType(type);
        assertEquals(type, bean.getType());
    }

    @Test
    public void testTypeDefaultWhenNotSet() {
        // no explicit type set – expect default from SSL
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());
    }

    @Test
    public void testProviderGetterSetter() {
        String provider = "SUN";
        bean.setProvider(provider);
        assertEquals(provider, bean.getProvider());
    }

    @Test
    public void testPasswordGetterSetter() {
        String pwd = "mySecret";
        bean.setPassword(pwd);
        assertEquals(pwd, bean.getPassword());
    }

    @Test
    public void testPasswordDefaultWhenNotSet() {
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());
    }

    /* ---------------------------------------------------------------------- */
    /* createKeyStore – happy path                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        KeyStore ks = bean.createKeyStore();
        assertNotNull("KeyStore should not be null", ks);
        assertEquals("JKS", ks.getType());

        // verify that the keystore can be loaded again with the same password
        try (java.io.FileInputStream fis = new java.io.FileInputStream(tempKeystoreFile)) {
            KeyStore ks2 = KeyStore.getInstance("JKS");
            ks2.load(fis, keystorePassword.toCharArray());
            // the loaded keystore must be empty (no entries) – just a sanity check
            assertTrue(ks2.aliases().hasMoreElements() == false);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case / exception tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreNullLocation() throws Exception {
        bean.setLocation(null);
        bean.createKeyStore();
    }

    @Test
    public void testCreateKeyStoreFileNotFound() {
        bean.setLocation("file:/nonexistent/doesnotexist.jks");
        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because file does not exist");
        } catch (KeyStoreException e) {
            assertTrue(e.getMessage().contains("file not found"));
        } catch (Exception e) {
            fail("Expected KeyStoreException, got " + e);
        }
    }

    @Test
    public void testCreateKeyStoreInvalidType() {
        bean.setType("THIS_TYPE_DOES_NOT_EXIST");
        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException for unknown keystore type");
        } catch (NoSuchAlgorithmException e) {
            assertTrue(e.getMessage().contains("THIS_TYPE_DOES_NOT_EXIST"));
        } catch (Exception e) {
            fail("Expected NoSuchAlgorithmException, got " + e);
        }
    }

    @Test
    public void testCreateKeyStoreInvalidProvider() {
        bean.setProvider("com.fake.NonExistentProvider");
        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException for unknown provider");
        } catch (NoSuchProviderException e) {
            assertTrue(e.getMessage().contains("com.fake.NonExistentProvider"));
        } catch (Exception e) {
            fail("Expected NoSuchProviderException, got " + e);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Helper – ensure LocationUtil can resolve a file: URL                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLocationUtilResolvesFileUrl() throws Exception {
        URL url = LocationUtil.urlForResource(bean.getLocation());
        assertNotNull(url);
        assertTrue(url.getProtocol().equals("file"));
        assertEquals(new File(tempKeystoreFile.getAbsolutePath()).getAbsolutePath(),
                     new File(url.toURI()).getAbsolutePath());
    }
}
