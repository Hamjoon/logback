package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.net.MalformedURLException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;

public class KeyStoreFactoryBeanTest {

    private KeyStoreFactoryBean factoryBean;
    private File tempKeystoreFile;

    /**
     * Helper that creates a temporary JKS keystore on disk.
     *
     * @param type     the keystore type (e.g. "JKS")
     * @param password the password to protect the keystore
     * @return the {@link File} pointing to the written keystore
     * @throws Exception if something goes wrong while creating the keystore
     */
    private File createTempKeystore(String type, String password) throws Exception {
        KeyStore ks = KeyStore.getInstance(type);
        ks.load(null, password.toCharArray()); // initialise empty keystore

        File tmp = File.createTempFile("keystore", ".jks");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            ks.store(fos, password.toCharArray());
        }
        // make sure the file is deleted on JVM exit (in case a test forgets to clean up)
        tmp.deleteOnExit();
        return tmp;
    }

    @Before
    public void setUp() {
        factoryBean = new KeyStoreFactoryBean();
    }

    @After
    public void tearDown() {
        if (tempKeystoreFile != null && tempKeystoreFile.exists()) {
            tempKeystoreFile.delete();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for simple getters / setters                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLocationGetterSetter() {
        String loc = "classpath:/some/where";
        factoryBean.setLocation(loc);
        assertEquals(loc, factoryBean.getLocation());
    }

    @Test
    public void testTypeGetterSetter() {
        String type = "PKCS12";
        factoryBean.setType(type);
        assertEquals(type, factoryBean.getType());
    }

    @Test
    public void testProviderGetterSetter() {
        String provider = "SUN";
        factoryBean.setProvider(provider);
        assertEquals(provider, factoryBean.getProvider());
    }

    @Test
    public void testPasswordGetterSetter() {
        String pwd = "mySecretPwd";
        factoryBean.setPassword(pwd);
        assertEquals(pwd, factoryBean.getPassword());
    }

    /* ---------------------------------------------------------------------- */
    /*  Positive test – successful creation of a KeyStore                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        String type = "JKS";
        String password = "changeit";

        // create a temporary keystore file on disk
        tempKeystoreFile = createTempKeystore(type, password);

        // configure the factory bean
        factoryBean.setLocation(tempKeystoreFile.toURI().toURL().toString()); // e.g. file:/tmp/...
        factoryBean.setType(type);
        factoryBean.setPassword(password);
        // provider left null – default provider will be used

        // exercise
        KeyStore ks = factoryBean.createKeyStore();

        // verify
        assertNotNull("KeyStore should not be null", ks);
        assertEquals("Keystore type should match", type, ks.getType());

        // sanity check: the keystore must be empty (we created it empty)
        assertEquals("Keystore should contain no entries", 0, ks.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case – location not set                                            */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreNullLocation() throws Exception {
        factoryBean.setLocation(null);
        factoryBean.setType("JKS");
        factoryBean.setPassword("any");
        factoryBean.createKeyStore(); // should throw IllegalArgumentException
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case – file not found                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateKeyStoreFileNotFound() throws Exception {
        // a URL that points to a non‑existent file
        String bogusUrl = new File("non_existent_keystore.jks").toURI().toURL().toString();

        factoryBean.setLocation(bogusUrl);
        factoryBean.setType("JKS");
        factoryBean.setPassword("any");

        try {
            factoryBean.createKeyStore();
            fail("Expected KeyStoreException because the file does not exist");
        } catch (KeyStoreException e) {
            assertTrue(e.getMessage().contains("file not found"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case – unknown keystore type                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateKeyStoreUnknownType() throws Exception {
        // create a valid keystore file first (type JKS)
        tempKeystoreFile = createTempKeystore("JKS", "pwd");

        factoryBean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        factoryBean.setType("UNKNOWN_TYPE"); // deliberately wrong
        factoryBean.setPassword("pwd");

        try {
            factoryBean.createKeyStore();
            fail("Expected NoSuchAlgorithmException because the type is unknown");
        } catch (NoSuchAlgorithmException e) {
            assertTrue(e.getMessage().contains("UNKNOWN_TYPE"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case – unknown provider                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateKeyStoreUnknownProvider() throws Exception {
        // create a valid keystore file first (type JKS)
        tempKeystoreFile = createTempKeystore("JKS", "pwd");

        factoryBean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        factoryBean.setType("JKS");
        factoryBean.setProvider("non.existent.Provider");
        factoryBean.setPassword("pwd");

        try {
            factoryBean.createKeyStore();
            fail("Expected NoSuchProviderException because the provider does not exist");
        } catch (NoSuchProviderException e) {
            assertTrue(e.getMessage().contains("non.existent.Provider"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge case – password is null (default password)                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateKeyStoreWithNullPasswordUsesDefault() throws Exception {
        // Use the default password defined in SSL (we cannot reference it directly,
        // so we mimic the behaviour by explicitly setting the bean's password to null
        // and creating a keystore with the same password value).
        // For the purpose of this test we assume the default password is "default".
        // If the library changes the constant, this test will need to be updated
        // accordingly.

        String defaultPwd = SSL.DEFAULT_KEYSTORE_PASSWORD; // rely on the constant
        tempKeystoreFile = createTempKeystore("JKS", defaultPwd);

        factoryBean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        factoryBean.setType("JKS");
        factoryBean.setPassword(null); // trigger default password logic

        // No provider set – default provider will be used
        KeyStore ks = factoryBean.createKeyStore();
        assertNotNull(ks);
        assertEquals("JKS", ks.getType());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity test – getPassword returns default when unset       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetPasswordReturnsDefaultWhenUnset() {
        // Do not set a password; the bean should return SSL.DEFAULT_KEYSTORE_PASSWORD
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, factoryBean.getPassword());
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity test – getType returns default when unset           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetTypeReturnsDefaultWhenUnset() {
        // Do not set a type; the bean should return SSL.DEFAULT_KEYSTORE_TYPE
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, factoryBean.getType());
    }
}
