package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Comprehensive unit tests for {@link KeyStoreFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default values of getters</li>
 *   <li>Setter / getter contracts</li>
 *   <li>Successful creation of a KeyStore from a real file</li>
 *   <li>Exception handling for missing location, unknown provider, unknown type,
 *       file‑not‑found and generic load failures.</li>
 * </ul>
 *
 * No external mocking frameworks are used for the static {@link LocationUtil}
 * call; instead real temporary files and URLs are employed.
 */
public class KeyStoreFactoryBeanTest {

    // ----------------------------------------------------------------------
    // Helper methods
    // ----------------------------------------------------------------------

    /**
     * Creates a temporary JKS keystore file on disk, stores it with the supplied
     * password and returns the corresponding {@link File}.
     */
    private File createTempJksFile(String password) throws Exception {
        // Create an empty JKS keystore
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray());

        // Write it to a temporary file
        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password.toCharArray());
        }
        return tempFile;
    }

    /**
     * Returns a {@code file:} URL string for the given {@link File}.
     */
    private String fileUrl(File f) {
        return f.toURI().toString();
    }

    // ----------------------------------------------------------------------
    // Getter / Setter tests
    // ----------------------------------------------------------------------

    @Test
    public void testDefaultValues() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // location has no default
        assertNull(bean.getLocation());

        // type defaults to SSL.DEFAULT_KEYSTORE_TYPE
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, bean.getType());

        // provider defaults to null
        assertNull(bean.getProvider());

        // password defaults to SSL.DEFAULT_KEYSTORE_PASSWORD
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, bean.getPassword());
    }

    @Test
    public void testSetAndGetLocation() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation("classpath:mykeystore.jks");
        assertEquals("classpath:mykeystore.jks", bean.getLocation());
    }

    @Test
    public void testSetAndGetType() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setType("PKCS12");
        assertEquals("PKCS12", bean.getType());
    }

    @Test
    public void testSetAndGetProvider() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setProvider("SUN");
        assertEquals("SUN", bean.getProvider());
    }

    @Test
    public void testSetAndGetPassword() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setPassword("secret");
        assertEquals("secret", bean.getPassword());
    }

    // ----------------------------------------------------------------------
    // Successful creation test
    // ----------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreSuccessfully() throws Exception {
        final String pwd = "changeit";
        File ksFile = createTempJksFile(pwd);

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(fileUrl(ksFile));
        bean.setType("JKS");
        bean.setPassword(pwd);
        // No provider is set – default provider will be used.

        KeyStore ks = bean.createKeyStore();

        assertNotNull(ks);
        assertEquals("JKS", ks.getType());

        // Verify that the keystore can be queried (should be empty)
        assertTrue(ks.aliases().hasMoreElements() == false);
    }

    // ----------------------------------------------------------------------
    // Exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreLocationRequired() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // No location set – should throw IllegalArgumentException
        bean.createKeyStore();
    }

    @Test
    public void testCreateKeyStoreNoSuchProvider() throws Exception {
        final String pwd = "changeit";
        File ksFile = createTempJksFile(pwd);

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(fileUrl(ksFile));
        bean.setType("JKS");
        bean.setProvider("NON_EXISTENT_PROVIDER"); // deliberately wrong
        bean.setPassword(pwd);

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException ex) {
            assertThat(ex.getMessage(), containsString("no such keystore provider"));
            assertThat(ex.getMessage(), containsString("NON_EXISTENT_PROVIDER"));
        }
    }

    @Test
    public void testCreateKeyStoreNoSuchAlgorithm() throws Exception {
        final String pwd = "changeit";
        File ksFile = createTempJksFile(pwd);

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(fileUrl(ksFile));
        bean.setType("NON_EXISTENT_TYPE"); // deliberately wrong
        bean.setPassword(pwd);

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException ex) {
            assertThat(ex.getMessage(), containsString("no such keystore type"));
            assertThat(ex.getMessage(), containsString("NON_EXISTENT_TYPE"));
        }
    }

    @Test
    public void testCreateKeyStoreFileNotFound() throws Exception {
        // Create a temporary file and delete it to guarantee non‑existence
        File temp = File.createTempFile("nonexistent", ".jks");
        String url = fileUrl(temp);
        assertTrue(temp.delete());

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(url);
        bean.setType("JKS");
        bean.setPassword("any");

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException due to missing file");
        } catch (KeyStoreException ex) {
            assertThat(ex.getMessage(), containsString(url));
            assertThat(ex.getMessage(), containsString("file not found"));
        }
    }

    @Test
    public void testCreateKeyStoreGenericExceptionWrapped() throws Exception {
        // Create a plain text file (not a keystore) to trigger a generic load failure
        File badFile = File.createTempFile("bad-keystore", ".txt");
        badFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(badFile)) {
            fos.write("this is not a keystore".getBytes("UTF-8"));
        }

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(fileUrl(badFile));
        bean.setType("JKS");
        bean.setPassword("any"); // password irrelevant – load will fail

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException due to load failure");
        } catch (KeyStoreException ex) {
            // The message should contain the location and the underlying cause message
            assertThat(ex.getMessage(), containsString(fileUrl(badFile)));
            assertThat(ex.getCause(), notNullValue());
            // The underlying cause is typically an IOException; we just verify it exists
            assertThat(ex.getCause().getMessage(), not(isEmptyOrNullString()));
        }
    }
}
