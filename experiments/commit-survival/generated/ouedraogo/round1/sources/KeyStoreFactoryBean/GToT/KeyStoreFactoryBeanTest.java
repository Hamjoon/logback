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
import java.security.KeyStoreException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class KeyStoreFactoryBeanTest {

    private static final char[] DEFAULT_PASSWORD = SSL.DEFAULT_KEYSTORE_PASSWORD.toCharArray();
    private File tempKeystoreFile;

    /** Helper: creates a temporary JKS keystore file with the default password. */
    private File createTempJksKeystore() throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, DEFAULT_PASSWORD);
        File tmp = File.createTempFile("test-keystore", ".jks");
        try (OutputStream os = new FileOutputStream(tmp)) {
            ks.store(os, DEFAULT_PASSWORD);
        }
        tmp.deleteOnExit();
        return tmp;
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
    //  Getter / Setter tests (basic use‑cases)
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetLocation() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("classpath:mykeystore.jks");
        assertEquals("classpath:mykeystore.jks", bean.getLocation());
    }

    @Test
    public void testGetTypeReturnsDefaultWhenNotSet() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());
    }

    @Test
    public void testSetAndGetType() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType("PKCS12");
        assertEquals("PKCS12", bean.getType());
    }

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull(bean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setProvider("SunJSSE");
        assertEquals("SunJSSE", bean.getProvider());
    }

    @Test
    public void testGetPasswordReturnsDefaultWhenNotSet() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());
    }

    @Test
    public void testSetAndGetPassword() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setPassword("s3cr3t");
        assertEquals("s3cr3t", bean.getPassword());
    }

    // -------------------------------------------------------------------------
    //  Successful creation of a KeyStore
    // -------------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString()); // file URL
        bean.setType("JKS"); // explicit, matches the file we created
        bean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD); // use default password

        KeyStore ks = bean.createKeyStore();

        assertNotNull("KeyStore should not be null", ks);
        assertEquals("JKS", ks.getType());
        // The keystore is empty – just verify we can query it without exception
        assertEquals(0, ks.size());
    }

    // -------------------------------------------------------------------------
    //  Edge‑case & exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreWithNullLocation() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(null);
        bean.createKeyStore(); // should throw IllegalArgumentException
    }

    @Test
    public void testCreateKeyStoreWithUnknownProvider() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setProvider("non.existent.Provider");
        bean.setType("JKS");
        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException ex) {
            assertThat(ex.getMessage(), containsString("no such keystore provider"));
        }
    }

    @Test
    public void testCreateKeyStoreWithUnknownType() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(tempKeystoreFile.toURI().toURL().toString());
        bean.setType("NONEXISTENTTYPE");
        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException ex) {
            assertThat(ex.getMessage(), containsString("no such keystore type"));
        }
    }

    @Test
    public void testCreateKeyStoreFileNotFound() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // Use a location that does not exist
        bean.setLocation("file:/nonexistent/path/doesnotexist.jks");
        bean.setType("JKS");
        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException for missing file");
        } catch (KeyStoreException ex) {
            assertThat(ex.getMessage(), containsString("file not found"));
        }
    }

    @Test
    public void testCreateKeyStoreLoadFailureWithCorruptFile() throws Exception {
        // Create a plain‑text file that is *not* a valid keystore
        File corruptFile = File.createTempFile("corrupt", ".jks");
        try (FileOutputStream fos = new FileOutputStream(corruptFile)) {
            fos.write("this is not a keystore".getBytes("UTF-8"));
        }
        corruptFile.deleteOnExit();

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(corruptFile.toURI().toURL().toString());
        bean.setType("JKS");
        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException due to load failure");
        } catch (KeyStoreException ex) {
            // The message should contain the location and the underlying cause message
            assertThat(ex.getMessage(), containsString(corruptFile.getAbsolutePath()));
            assertNotNull("Cause should be present", ex.getCause());
        }
    }

    // -------------------------------------------------------------------------
    //  Additional sanity checks for LocationUtil interaction
    // -------------------------------------------------------------------------

    @Test
    public void testLocationUtilHandlesClasspathScheme() throws Exception {
        // Place a copy of the temporary keystore on the classpath (in target/test-classes)
        // For simplicity we reuse the already‑created file and refer to it via a
        // "classpath:" URL – LocationUtil will resolve it relative to the classpath.
        String classpathLocation = "classpath:" + tempKeystoreFile.getName();

        // Ensure the file is reachable via the system classloader
        // (In a real build the file would be copied to test‑resources; here we just verify that
        // an invalid classpath resolves to a FileNotFoundException which is wrapped as KeyStoreException.)
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(classpathLocation);
        bean.setType("JKS");
        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because classpath resource does not exist");
        } catch (KeyStoreException ex) {
            assertThat(ex.getMessage(), containsString("file not found"));
        }
    }
}
