package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;

import static org.junit.Assert.*;

public class KeyStoreFactoryBeanTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    // -------------------------------------------------------------------------
    //  Simple getter / setter behaviour
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultValues() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        assertNull("provider should be null by default", bean.getProvider());
        assertEquals("type should default to SSL.DEFAULT_KEYSTORE_TYPE",
                SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());
        assertEquals("password should default to SSL.DEFAULT_KEYSTORE_PASSWORD",
                SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());
        assertNull("location should be null by default", bean.getLocation());
    }

    @Test
    public void testSetAndGetProperties() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        bean.setProvider("MyProvider");
        bean.setType("JKS");
        bean.setPassword("secret");
        bean.setLocation("classpath:mykeystore.jks");

        assertEquals("MyProvider", bean.getProvider());
        assertEquals("JKS", bean.getType());
        assertEquals("secret", bean.getPassword());
        assertEquals("classpath:mykeystore.jks", bean.getLocation());
    }

    // -------------------------------------------------------------------------
    //  Successful keystore creation
    // -------------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        // create a temporary JKS keystore file
        File ksFile = folder.newFile("test.jks");
        String ksPassword = "changeit";

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, ksPassword.toCharArray()); // empty keystore
        try (FileOutputStream fos = new FileOutputStream(ksFile)) {
            ks.store(fos, ksPassword.toCharArray());
        }

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(ksFile.toURI().toString()); // file:/...
        bean.setType("JKS");
        bean.setPassword(ksPassword);
        // provider left null – default provider will be used

        KeyStore created = bean.createKeyStore();

        assertNotNull("created keystore must not be null", created);
        assertEquals("keystore type must match", "JKS", created.getType());
        // the keystore should be empty (no entries)
        assertTrue("keystore should be empty", created.aliases().hasMoreElements() == false);
    }

    // -------------------------------------------------------------------------
    //  Illegal arguments / configuration errors
    // -------------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreLocationMissing() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType("JKS");
        bean.setPassword("pwd"); // location is never set

        try {
            bean.createKeyStore();
            fail("Expected IllegalArgumentException when location is null");
        } catch (IllegalArgumentException e) {
            assertEquals("location is required", e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreUnknownProvider() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("file:/does/not/matter"); // location will not be reached because provider fails first
        bean.setProvider("NON_EXISTENT_PROVIDER");
        bean.setType("JKS");
        bean.setPassword("pwd");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException e) {
            assertTrue(e.getMessage().contains("NON_EXISTENT_PROVIDER"));
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreUnknownType() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("file:/does/not/matter");
        bean.setType("NON_EXISTENT_TYPE");
        bean.setPassword("pwd"); // provider left null

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException e) {
            assertTrue(e.getMessage().contains("NON_EXISTENT_TYPE"));
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    @Test
    public void testCreateKeyStoreFileNotFound() throws Exception {
        // point to a file that does not exist
        File nonExisting = new File(folder.getRoot(), "missing.jks");
        assertFalse("File must not exist", nonExisting.exists());

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(nonExisting.toURI().toString());
        bean.setType("JKS");
        bean.setPassword("pwd");

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException due to missing file");
        } catch (KeyStoreException e) {
            assertTrue(e.getMessage().contains("file not found"));
        } catch (Exception e) {
            fail("Unexpected exception: " + e);
        }
    }

    // -------------------------------------------------------------------------
    //  Generic exception path (e.g., wrong password)
    // -------------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreWrongPasswordLeadsToKeyStoreException() throws Exception {
        // create a valid keystore with a known password
        File ksFile = folder.newFile("protected.jks");
        String correctPassword = "correctPwd";

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, correctPassword.toCharArray());
        try (FileOutputStream fos = new FileOutputStream(ksFile)) {
            ks.store(fos, correctPassword.toCharArray());
        }

        // configure bean with a *wrong* password
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(ksFile.toURI().toString());
        bean.setType("JKS");
        bean.setPassword("wrongPwd");

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because password is incorrect");
        } catch (KeyStoreException e) {
            // the message should contain the location and the underlying cause message
            assertTrue(e.getMessage().contains(ksFile.toURI().toString()));
            assertNotNull(e.getCause());
            // the cause is typically an IOException with a message about password being incorrect
            assertTrue(e.getCause().getMessage().toLowerCase().contains("password"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -------------------------------------------------------------------------
    //  Verify that the private newKeyStore() respects provider configuration
    //  (indirectly by exercising a successful creation with a known provider)
    // -------------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreWithExplicitProvider() throws Exception {
        // Use the default Sun provider which is guaranteed to exist on the JDK
        String provider = "SUN";

        // create a temporary keystore
        File ksFile = folder.newFile("provider.jks");
        String pwd = "pwd123";

        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, pwd.toCharArray());
        try (FileOutputStream fos = new FileOutputStream(ksFile)) {
            ks.store(fos, pwd.toCharArray());
        }

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(ksFile.toURI().toString());
        bean.setType("JKS");
        bean.setPassword(pwd);
        bean.setProvider(provider);

        KeyStore created = bean.createKeyStore();

        assertNotNull(created);
        assertEquals("JKS", created.getType());
    }
}
