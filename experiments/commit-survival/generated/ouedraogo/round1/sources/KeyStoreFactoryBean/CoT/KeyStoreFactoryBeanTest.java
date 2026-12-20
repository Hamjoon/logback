/**
 * JUnit 4 test cases for {@link ch.qos.logback.core.net.ssl.KeyStoreFactoryBean}.
 *
 * <p>Public methods extracted from {@code KeyStoreFactoryBean}:</p>
 * <ul>
 *   <li>KeyStore createKeyStore() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException</li>
 *   <li>String getLocation()</li>
 *   <li>void setLocation(String location)</li>
 *   <li>String getType()</li>
 *   <li>void setType(String type)</li>
 *   <li>String getProvider()</li>
 *   <li>void setProvider(String provider)</li>
 *   <li>String getPassword()</li>
 *   <li>void setPassword(String password)</li>
 * </ul>
 *
 * <p>The test class below contains:</p>
 * <ol>
 *   <li>Basic “getter / setter” verification.</li>
 *   <li>A successful creation of a {@code KeyStore} from a real temporary file.</li>
 *   <li>Edge‑case tests that exercise the exception handling inside {@code createKeyStore()}:
 *       <ul>
 *         <li>null location → {@code IllegalArgumentException}</li>
 *         <li>non‑existent file → {@code KeyStoreException} with “file not found” message</li>
 *         <li>unknown keystore type → {@code NoSuchAlgorithmException}</li>
 *         <li>unknown provider → {@code NoSuchProviderException}</li>
 *       </ul>
 *   </li>
 * </ol>
 *
 * The tests use only the public API of the class and of the helper
 * {@code LocationUtil}. No mocking frameworks are employed – real
 * {@code KeyStore} instances are created on disk.
 */
package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.net.MalformedURLException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyStoreException;

import static org.junit.Assert.*;

public class KeyStoreFactoryBeanTest {

    // ---------------------------------------------------------------------
    // Helper methods
    // ---------------------------------------------------------------------

    /**
     * Creates a temporary keystore file of the given {@code type} using the
     * supplied {@code password}. The keystore is empty (no entries). The file
     * is marked {@code deleteOnExit()} and the absolute {@code file:} URL is
     * returned.
     */
    private String createTempKeystoreFile(String type, String password) throws Exception {
        // Initialise an empty keystore
        KeyStore ks = KeyStore.getInstance(type);
        ks.load(null, password.toCharArray());

        // Write it to a temporary file
        File tempFile = File.createTempFile("keystore-", "." + type.toLowerCase());
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password.toCharArray());
        }

        // Return a URL string that LocationUtil can resolve (e.g. file:/tmp/xyz.jks)
        return tempFile.toURI().toURL().toString();
    }

    // ---------------------------------------------------------------------
    // Basic getter / setter tests
    // ---------------------------------------------------------------------

    @Test
    public void testLocationGetterSetter() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull(bean.getLocation());

        bean.setLocation("classpath:mykeystore.jks");
        assertEquals("classpath:mykeystore.jks", bean.getLocation());
    }

    @Test
    public void testTypeGetterSetter_andDefault() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // default type should be SSL.DEFAULT_KEYSTORE_TYPE
        assertNotNull(bean.getType());

        String customType = "PKCS12";
        bean.setType(customType);
        assertEquals(customType, bean.getType());
    }

    @Test
    public void testProviderGetterSetter() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        assertNull(bean.getProvider());

        bean.setProvider("SUN");
        assertEquals("SUN", bean.getProvider());
    }

    @Test
    public void testPasswordGetterSetter_andDefault() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // default password should be SSL.DEFAULT_KEYSTORE_PASSWORD (non‑null)
        assertNotNull(bean.getPassword());

        String customPwd = "s3cr3t";
        bean.setPassword(customPwd);
        assertEquals(customPwd, bean.getPassword());
    }

    // ---------------------------------------------------------------------
    // Successful keystore creation
    // ---------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        // Use the default type and password from SSL (they are guaranteed to exist)
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        String type = bean.getType();                // e.g. "JKS"
        String password = bean.getPassword();        // e.g. "changeit"

        // Create a temporary keystore file with the same type / password
        String locationUrl = createTempKeystoreFile(type, password);
        bean.setLocation(locationUrl);

        // No provider is set – we rely on the platform default
        KeyStore ks = bean.createKeyStore();

        assertNotNull("KeyStore should be created", ks);
        assertEquals("Keystore type should match the configured type", type, ks.getType());
    }

    // ---------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ---------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreNullLocation() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // location is not set → should throw IllegalArgumentException
        try {
            bean.createKeyStore();
            fail("Expected IllegalArgumentException when location is null");
        } catch (IllegalArgumentException ex) {
            assertEquals("location is required", ex.getMessage());
        } catch (Exception unexpected) {
            fail("Unexpected exception: " + unexpected);
        }
    }

    @Test
    public void testCreateKeyStoreFileNotFound() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // Point to a non‑existent file
        String bogusUrl = new File("nonexistent_keystore.jks").toURI().toURL().toString();
        bean.setLocation(bogusUrl);

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException for missing file");
        } catch (KeyStoreException ex) {
            assertTrue("Message should mention file not found",
                    ex.getMessage().contains("file not found"));
        } catch (Exception unexpected) {
            fail("Unexpected exception: " + unexpected);
        }
    }

    @Test
    public void testCreateKeyStoreInvalidType() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Create a valid keystore file using a known good type (e.g. JKS)
        String goodType = bean.getType();
        String password = bean.getPassword();
        String locationUrl = createTempKeystoreFile(goodType, password);
        bean.setLocation(locationUrl);

        // Now set an unknown keystore type
        bean.setType("THIS_TYPE_DOES_NOT_EXIST");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException for unknown keystore type");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue(ex.getMessage().contains("no such keystore type"));
        } catch (Exception unexpected) {
            fail("Unexpected exception: " + unexpected);
        }
    }

    @Test
    public void testCreateKeyStoreInvalidProvider() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Create a valid keystore file using the default type/password
        String type = bean.getType();
        String password = bean.getPassword();
        String locationUrl = createTempKeystoreFile(type, password);
        bean.setLocation(locationUrl);

        // Set a provider that does not exist
        bean.setProvider("com.fake.NonExistentProvider");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException for unknown provider");
        } catch (NoSuchProviderException ex) {
            assertTrue(ex.getMessage().contains("no such keystore provider"));
        } catch (Exception unexpected) {
            fail("Unexpected exception: " + unexpected);
        }
    }

    // ---------------------------------------------------------------------
    // Additional sanity checks (resource handling)
    // ---------------------------------------------------------------------

    @Test
    public void testCreateKeyStoreWithClasspathResource() throws Exception {
        // This test verifies that a classpath resource (prefixed with "classpath:")
        // is correctly resolved by LocationUtil.
        // We place a keystore file on the test classpath using the temporary folder.
        // JUnit's default test‑resources directory is on the classpath, so we copy
        // the temporary keystore into it.

        // 1. Create a keystore file on the filesystem
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String type = bean.getType();
        String password = bean.getPassword();
        String fileUrl = createTempKeystoreFile(type, password);

        // 2. Copy the file into the target/classes directory (the runtime classpath)
        //    The copy is performed only for the duration of this test.
        java.net.URL classpathRoot = this.getClass().getClassLoader().getResource("");
        assertNotNull("Classpath root should be resolvable", classpathRoot);
        File dest = new File(classpathRoot.getPath(), "test_keystore." + type.toLowerCase());
        java.nio.file.Files.copy(new java.net.URI(fileUrl).toURL().openStream(),
                dest.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        dest.deleteOnExit();

        // 3. Use the classpath scheme
        bean.setLocation("classpath:test_keystore." + type.toLowerCase());

        // 4. Load the keystore – should succeed
        KeyStore ks = bean.createKeyStore();
        assertNotNull("Keystore loaded from classpath resource", ks);
        assertEquals(type, ks.getType());
    }
}
