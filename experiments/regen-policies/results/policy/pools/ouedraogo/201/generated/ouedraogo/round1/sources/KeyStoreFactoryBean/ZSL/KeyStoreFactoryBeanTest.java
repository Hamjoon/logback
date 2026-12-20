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
import static org.hamcrest.Matchers.*;

public class KeyStoreFactoryBeanTest {

    private static final String KEYSTORE_TYPE = "JKS";
    private static final String KEYSTORE_PASSWORD = "changeit";

    private File tempKeyStoreFile;

    /**
     * Creates an *empty* JKS keystore on disk that can be used by the tests.
     */
    private File createTempKeyStore(String password) throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE_TYPE);
        ks.load(null, password.toCharArray());

        File f = File.createTempFile("test-keystore", ".jks");
        try (FileOutputStream fos = new FileOutputStream(f)) {
            ks.store(fos, password.toCharArray());
        }
        return f;
    }

    @Before
    public void setUp() throws Exception {
        tempKeyStoreFile = createTempKeyStore(KEYSTORE_PASSWORD);
    }

    @After
    public void tearDown() {
        if (tempKeyStoreFile != null && tempKeyStoreFile.exists()) {
            tempKeyStoreFile.delete();
        }
    }

    /**
     * Helper to build a location string that {@link LocationUtil} can resolve.
     */
    private String fileLocation(File f) {
        // Use an absolute file URL – LocationUtil supports the "file:" scheme.
        return "file:" + f.getAbsolutePath();
    }

    @Test
    public void testCreateKeyStore_SuccessfulLoad() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(fileLocation(tempKeyStoreFile));
        bean.setType(KEYSTORE_TYPE);
        bean.setPassword(KEYSTORE_PASSWORD);
        // provider left null -> default provider

        KeyStore ks = bean.createKeyStore();

        assertNotNull("Keystore should be created", ks);
        assertEquals("Keystore type must match", KEYSTORE_TYPE, ks.getType());
        // Verify that the keystore can be accessed with the supplied password
        // (an empty keystore should load without throwing)
        ks.load(null, KEYSTORE_PASSWORD.toCharArray());
    }

    @Test
    public void testCreateKeyStore_MissingLocation() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType(KEYSTORE_TYPE);
        bean.setPassword(KEYSTORE_PASSWORD);

        try {
            bean.createKeyStore();
            fail("Expected IllegalArgumentException when location is null");
        } catch (IllegalArgumentException ex) {
            assertEquals("location is required", ex.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStore_UnknownProvider() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(fileLocation(tempKeyStoreFile));
        bean.setType(KEYSTORE_TYPE);
        bean.setPassword(KEYSTORE_PASSWORD);
        bean.setProvider("com.nonexistent.provider");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException for unknown provider");
        } catch (NoSuchProviderException ex) {
            assertThat(ex.getMessage(), containsString("no such keystore provider"));
            assertThat(ex.getMessage(), containsString("com.nonexistent.provider"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStore_UnknownType() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(fileLocation(tempKeyStoreFile));
        bean.setPassword(KEYSTORE_PASSWORD);
        bean.setType("NON_EXISTENT_TYPE");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException for unknown type");
        } catch (NoSuchAlgorithmException ex) {
            assertThat(ex.getMessage(), containsString("no such keystore type"));
            assertThat(ex.getMessage(), containsString("NON_EXISTENT_TYPE"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStore_FileNotFound() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // Point to a non‑existent file
        bean.setLocation("file:/nonexistent/path/doesnotexist.jks");
        bean.setType(KEYSTORE_TYPE);
        bean.setPassword(KEYSTORE_PASSWORD);

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException for missing file");
        } catch (KeyStoreException ex) {
            assertThat(ex.getMessage(), containsString("file not found"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStore_WrongPasswordProducesKeyStoreException() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(fileLocation(tempKeyStoreFile));
        bean.setType(KEYSTORE_TYPE);
        // Intentionally use a wrong password
        bean.setPassword("wrongPassword");

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException due to bad password");
        } catch (KeyStoreException ex) {
            // The underlying message varies across JDK versions, but it must contain the location
            // and indicate a problem loading the keystore.
            assertThat(ex.getMessage(), containsString(tempKeyStoreFile.getAbsolutePath()));
            assertThat(ex.getMessage().toLowerCase(), anyOf(containsString("keystore password"), containsString("password"), containsString("cannot be recovered")));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testGettersAndSetters() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // location
        bean.setLocation("classpath:mykeystore.jks");
        assertEquals("classpath:mykeystore.jks", bean.getLocation());

        // type (null -> default, but we set explicitly)
        bean.setType("PKCS12");
        assertEquals("PKCS12", bean.getType());

        // provider
        bean.setProvider("SUN");
        assertEquals("SUN", bean.getProvider());

        // password
        bean.setPassword("mySecret");
        assertEquals("mySecret", bean.getPassword());

        // Reset type to null and verify default fallback (SSL.DEFAULT_KEYSTORE_TYPE)
        bean.setType(null);
        // We cannot assert the exact default value because SSL is external,
        // but we can assert that the method does not return null.
        assertNotNull("Default keystore type must not be null", bean.getType());
    }

    @Test
    public void testNewKeyStore_UsesProviderWhenSet() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType(KEYSTORE_TYPE);
        // Use a known provider that ships with the JDK. "SUN" is a typical provider.
        bean.setProvider("SUN");

        // Access the private newKeyStore method via reflection
        java.lang.reflect.Method m = KeyStoreFactoryBean.class.getDeclaredMethod("newKeyStore");
        m.setAccessible(true);
        KeyStore ks = (KeyStore) m.invoke(bean);

        assertNotNull(ks);
        assertEquals(KEYSTORE_TYPE, ks.getType());
    }

    @Test
    public void testNewKeyStore_UsesDefaultProviderWhenNoneSet() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType(KEYSTORE_TYPE);
        bean.setProvider(null);

        java.lang.reflect.Method m = KeyStoreFactoryBean.class.getDeclaredMethod("newKeyStore");
        m.setAccessible(true);
        KeyStore ks = (KeyStore) m.invoke(bean);

        assertNotNull(ks);
        assertEquals(KEYSTORE_TYPE, ks.getType());
    }
}
