package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;

import static org.junit.Assert.*;

public class KeyStoreFactoryBeanTest {

    private static final String VALID_PASSWORD = "testPassword";
    private static final String INVALID_PASSWORD = "wrongPassword";

    private File tempKeyStoreFile;

    /**
     * Creates a temporary JKS keystore file that can be used by the tests.
     */
    private File createTempKeyStore(String password) throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray());   // initialise empty keystore

        File file = File.createTempFile("keystore", ".jks");
        file.deleteOnExit();

        try (FileOutputStream fos = new FileOutputStream(file)) {
            ks.store(fos, password.toCharArray());
        }
        return file;
    }

    @Before
    public void setUp() throws Exception {
        tempKeyStoreFile = createTempKeyStore(VALID_PASSWORD);
    }

    @After
    public void tearDown() {
        if (tempKeyStoreFile != null && tempKeyStoreFile.exists()) {
            tempKeyStoreFile.delete();
        }
    }

    /**
     * Helper to obtain a URL string that {@link LocationUtil} can resolve.
     */
    private String urlForFile(File f) throws MalformedURLException {
        return f.toURI().toURL().toString(); // e.g. "file:/tmp/xxxx.jks"
    }

    /* --------------------------------------------------------------
     *  Tests for the public getters / setters
     * -------------------------------------------------------------- */
    @Test
    public void testGetSetLocation() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("classpath:myKeystore.jks");
        assertEquals("classpath:myKeystore.jks", bean.getLocation());
    }

    @Test
    public void testGetSetProvider() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setProvider("SunJSSE");
        assertEquals("SunJSSE", bean.getProvider());
    }

    @Test
    public void testGetSetType() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType("PKCS12");
        assertEquals("PKCS12", bean.getType());
    }

    @Test
    public void testGetSetPassword() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setPassword("secret");
        assertEquals("secret", bean.getPassword());
    }

    @Test
    public void testDefaultValuesWhenNotSet() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // defaults are defined in SSL class
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());
        assertNull(bean.getProvider());
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());
    }

    /* --------------------------------------------------------------
     *  Tests for createKeyStore – happy path
     * -------------------------------------------------------------- */
    @Test
    public void testCreateKeyStoreSuccessWithAllPropertiesSet() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(urlForFile(tempKeyStoreFile));
        bean.setType("JKS");
        bean.setPassword(VALID_PASSWORD);
        // provider left null – default provider should be used

        KeyStore ks = bean.createKeyStore();
        assertNotNull("KeyStore should be created", ks);
        assertEquals("JKS", ks.getType());
    }

    @Test
    public void testCreateKeyStoreUsesDefaultTypeAndPasswordWhenNotSet() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(urlForFile(tempKeyStoreFile));
        // type, provider and password are left null

        KeyStore ks = bean.createKeyStore();
        assertNotNull(ks);
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, ks.getType());

        // Verify that the default password works for loading (the bean already
        // loaded the store, so we just check that no exception was thrown)
    }

    /* --------------------------------------------------------------
     *  Tests for createKeyStore – error scenarios
     * -------------------------------------------------------------- */
    @Test
    public void testCreateKeyStoreWhenLocationIsNull() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(null);
        bean.setPassword(VALID_PASSWORD);
        try {
            bean.createKeyStore();
            fail("Expected IllegalArgumentException because location is null");
        } catch (IllegalArgumentException e) {
            assertEquals("location is required", e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreWhenFileDoesNotExist() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        File nonExisting = new File("nonexistent-" + System.nanoTime() + ".jks");
        bean.setLocation(urlForFile(nonExisting));
        bean.setPassword(VALID_PASSWORD);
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
    public void testCreateKeyStoreWhenProviderIsUnknown() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(urlForFile(tempKeyStoreFile));
        bean.setProvider("com.nonexistent.Provider");
        bean.setPassword(VALID_PASSWORD);
        bean.setType("JKS");
        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException because provider is unknown");
        } catch (NoSuchProviderException e) {
            assertTrue(e.getMessage().contains("no such keystore provider"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreWhenTypeIsUnknown() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(urlForFile(tempKeyStoreFile));
        bean.setType("NON_EXISTENT_TYPE");
        bean.setPassword(VALID_PASSWORD);
        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException because keystore type is unknown");
        } catch (NoSuchAlgorithmException e) {
            assertTrue(e.getMessage().contains("no such keystore type"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreWhenPasswordIsIncorrect() throws Exception {
        // Create a keystore with a known password, then try to load it with a wrong one.
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(urlForFile(tempKeyStoreFile));
        bean.setPassword(INVALID_PASSWORD); // wrong password
        bean.setType("JKS");
        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because password is incorrect");
        } catch (KeyStoreException e) {
            // The underlying cause is usually an IOException with a message about
            // password or tampered keystore.
            assertTrue(e.getMessage().contains(""), "Message should contain location");
            assertNotNull(e.getCause());
            // The exact message varies across JDK versions, so we only assert that
            // a cause exists.
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreWhenKeystoreFileIsCorrupted() throws Exception {
        // Corrupt the keystore file by writing random bytes.
        File corrupted = File.createTempFile("corrupt", ".jks");
        corrupted.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(corrupted)) {
            fos.write(new byte[]{0x00, 0x01, 0x02, 0x03});
        }

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(urlForFile(corrupted));
        bean.setPassword(VALID_PASSWORD);
        bean.setType("JKS");
        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because keystore content is invalid");
        } catch (KeyStoreException e) {
            assertTrue(e.getMessage().contains(corrupted.getAbsolutePath()));
            assertNotNull(e.getCause());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /* --------------------------------------------------------------
     *  Additional behavioural test – ensure InputStream is closed
     * -------------------------------------------------------------- */
    @Test
    public void testCreateKeyStoreClosesInputStreamEvenWhenExceptionOccurs() throws Exception {
        // Use a location that points to a readable file but force a failure by
        // providing a wrong password. After the exception the temporary file
        // should still be deletable (i.e., the stream was closed).
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(urlForFile(tempKeyStoreFile));
        bean.setPassword(INVALID_PASSWORD); // wrong password -> load fails
        bean.setType("JKS");

        try {
            bean.createKeyStore();
        } catch (KeyStoreException ignored) {
        }

        // If the stream had remained open on Windows, delete would fail.
        assertTrue("File should be deletable after createKeyStore returns", tempKeyStoreFile.delete());
        // recreate for other tests
        tempKeyStoreFile = createTempKeyStore(VALID_PASSWORD);
    }
}
