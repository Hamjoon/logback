package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link KeyStoreFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour for all public properties.</li>
 *   <li>Normal creation of a {@link KeyStore} from a real temporary keystore file.</li>
 *   <li>Edge‑case handling and exception translation performed by {@code createKeyStore()}.</li>
 * </ul>
 *
 * No mocking frameworks are used – the tests work with real JCE objects and the
 * {@link LocationUtil} helper supplied by the library.
 */
public class KeyStoreFactoryBeanTest {

    private static final String TEST_PASSWORD = "testPassword";
    private static final String TEST_ALIAS = "mykey";
    private static final String KEYSTORE_TYPE = "JKS";

    private File tempKeystoreFile;
    private KeyStoreFactoryBean bean;

    /**
     * Creates a temporary JKS keystore containing a single self‑signed entry.
     */
    private File createTempKeystore() throws Exception {
        // Initialise an empty keystore
        KeyStore ks = KeyStore.getInstance(KEYSTORE_TYPE);
        ks.load(null, TEST_PASSWORD.toCharArray());

        // For the purpose of these tests we do NOT need a real key entry.
        // An empty keystore is sufficient because the test only verifies
        // loading, not usage of the keys.
        File f = File.createTempFile("keystore", ".jks");
        try (FileOutputStream fos = new FileOutputStream(f)) {
            ks.store(fos, TEST_PASSWORD.toCharArray());
        }
        f.deleteOnExit();
        return f;
    }

    @Before
    public void setUp() throws Exception {
        bean = new KeyStoreFactoryBean();
        tempKeystoreFile = createTempKeystore();
    }

    @After
    public void tearDown() {
        if (tempKeystoreFile != null && tempKeystoreFile.exists()) {
            tempKeystoreFile.delete();
        }
    }

    /* --------------------------------------------------------------
     *  Simple getter / setter tests
     * -------------------------------------------------------------- */

    @Test
    public void testSetAndGetLocation() {
        String loc = "file:" + tempKeystoreFile.getAbsolutePath();
        bean.setLocation(loc);
        assertEquals(loc, bean.getLocation());
    }

    @Test
    public void testGetLocationWhenNotSet() {
        assertNull(bean.getLocation());
    }

    @Test
    public void testGetTypeDefault() {
        // When type is not set the bean should return SSL.DEFAULT_KEYSTORE_TYPE
        assertThat(bean.getType(), notNullValue());
        // The exact value is defined in SSL, but we can at least verify it equals the default constant
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());
    }

    @Test
    public void testSetAndGetType() {
        bean.setType("PKCS12");
        assertEquals("PKCS12", bean.getType());
    }

    @Test
    public void testGetProviderDefault() {
        assertNull(bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        bean.setProvider("SUN");
        assertEquals("SUN", bean.getProvider());
    }

    @Test
    public void testGetPasswordDefault() {
        // Should return the default password defined in SSL
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());
    }

    @Test
    public void testSetAndGetPassword() {
        bean.setPassword("mySecret");
        assertEquals("mySecret", bean.getPassword());
    }

    /* --------------------------------------------------------------
     *  Normal successful creation of a KeyStore
     * -------------------------------------------------------------- */
    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        String location = "file:" + tempKeystoreFile.getAbsolutePath();
        bean.setLocation(location);
        bean.setType(KEYSTORE_TYPE);
        bean.setPassword(TEST_PASSWORD);
        // No provider is set – default provider should be used

        KeyStore ks = bean.createKeyStore();

        assertNotNull("KeyStore should be created", ks);
        assertEquals(KEYSTORE_TYPE, ks.getType());
        // The keystore we created is empty, size should be 0
        assertEquals(0, ks.size());
    }

    /* --------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreWithNullLocation() throws Exception {
        bean.setLocation(null);
        bean.createKeyStore(); // should throw IllegalArgumentException
    }

    @Test
    public void testCreateKeyStoreWithUnknownProvider() {
        bean.setLocation("file:" + tempKeystoreFile.getAbsolutePath());
        bean.setProvider("non.existent.provider");
        bean.setType(KEYSTORE_TYPE);
        bean.setPassword(TEST_PASSWORD);

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException ex) {
            assertThat(ex.getMessage(), containsString("no such keystore provider"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreWithUnknownType() {
        bean.setLocation("file:" + tempKeystoreFile.getAbsolutePath());
        bean.setType("UNKNOWN_TYPE");
        bean.setPassword(TEST_PASSWORD);

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException ex) {
            assertThat(ex.getMessage(), containsString("no such keystore type"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreFileNotFound() {
        bean.setLocation("file:/non/existent/keystore.jks");
        bean.setType(KEYSTORE_TYPE);
        bean.setPassword(TEST_PASSWORD);

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException due to missing file");
        } catch (KeyStoreException ex) {
            assertThat(ex.getMessage(), containsString("file not found"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreWrapsOtherExceptions() throws Exception {
        // Force a generic exception by using a malformed URL (LocationUtil will throw MalformedURLException)
        bean.setLocation("::::badurl");
        bean.setType(KEYSTORE_TYPE);
        bean.setPassword(TEST_PASSWORD);

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException wrapping the underlying cause");
        } catch (KeyStoreException ex) {
            // The message should contain the original exception message (MalformedURLException)
            assertThat(ex.getMessage(), containsString("badurl"));
            assertNotNull("Cause should be present", ex.getCause());
        }
    }
}
