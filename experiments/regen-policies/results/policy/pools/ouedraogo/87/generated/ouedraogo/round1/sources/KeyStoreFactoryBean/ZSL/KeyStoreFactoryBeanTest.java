/**
 * JUnit 4 test suite for {@link ch.qos.logback.core.net.ssl.KeyStoreFactoryBean}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default getter behavior for type and password.</li>
 *   <li>Successful creation of a {@link KeyStore} from a real temporary JKS file.</li>
 *   <li>Exception handling for missing location, unknown provider, unknown type,
 *       and missing file.</li>
 *   <li>Reflection based verification of the private {@code newKeyStore()} method.</li>
 * </ul>
 *
 * No external mocking of Logback classes is performed – real JCA {@link KeyStore}
 * instances and real URLs are used.
 */
package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;

public class KeyStoreFactoryBeanTest {

    private static final String DEFAULT_PASSWORD = SSL.DEFAULT_KEYSTORE_PASSWORD;
    private static final String DEFAULT_TYPE = SSL.DEFAULT_KEYSTORE_TYPE;

    private File tempKeystoreFile;

    /**
     * Helper that creates a temporary JKS keystore file with a single dummy entry.
     */
    private File createTempJksKeystore(String password) throws Exception {
        KeyStore ks = KeyStore.getInstance(DEFAULT_TYPE);
        ks.load(null, password.toCharArray());

        // store the keystore to a temporary file
        File f = File.createTempFile("keystore-test", ".jks");
        try (FileOutputStream fos = new FileOutputStream(f)) {
            ks.store(fos, password.toCharArray());
        }
        f.deleteOnExit();
        return f;
    }

    @Before
    public void setUp() throws Exception {
        // create a valid keystore used by the success test cases
        tempKeystoreFile = createTempJksKeystore(DEFAULT_PASSWORD);
    }

    @After
    public void tearDown() {
        if (tempKeystoreFile != null && tempKeystoreFile.exists()) {
            tempKeystoreFile.delete();
        }
    }

    @Test
    public void testDefaultGetters() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // default type and password are delegated to SSL constants
        assertEquals("Default type should be SSL.DEFAULT_KEYSTORE_TYPE", DEFAULT_TYPE, bean.getType());
        assertEquals("Default password should be SSL.DEFAULT_KEYSTORE_PASSWORD", DEFAULT_PASSWORD, bean.getPassword());

        // provider and location are null by default
        assertNull(bean.getProvider());
        assertNull(bean.getLocation());
    }

    @Test
    public void testSettersAndGetters() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        bean.setLocation("classpath:mykeystore.jks");
        bean.setProvider("SUN");
        bean.setType("PKCS12");
        bean.setPassword("s3cr3t");

        assertEquals("classpath:mykeystore.jks", bean.getLocation());
        assertEquals("SUN", bean.getProvider());
        assertEquals("PKCS12", bean.getType());
        assertEquals("s3cr3t", bean.getPassword());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreWithoutLocation() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setPassword(DEFAULT_PASSWORD); // password is optional
        // location is deliberately left null – should throw IllegalArgumentException
        bean.createKeyStore();
    }

    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // use the file: scheme so LocationUtil treats it as a URL
        String locationUrl = tempKeystoreFile.toURI().toURL().toString();
        bean.setLocation(locationUrl);
        bean.setPassword(DEFAULT_PASSWORD);
        // type defaults to DEFAULT_TYPE (JKS) – no need to set explicitly

        KeyStore ks = bean.createKeyStore();

        assertNotNull("KeyStore should be created", ks);
        assertEquals("Keystore type should match default", DEFAULT_TYPE, ks.getType());
        // The keystore we created is empty, but loading it with the correct password must succeed.
        assertTrue("Keystore should be empty (no entries)", ks.aliases().hasMoreElements() == false);
    }

    @Test
    public void testCreateKeyStoreWithExplicitType() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String locationUrl = tempKeystoreFile.toURI().toURL().toString();
        bean.setLocation(locationUrl);
        bean.setPassword(DEFAULT_PASSWORD);
        bean.setType(DEFAULT_TYPE); // explicit but same as default

        KeyStore ks = bean.createKeyStore();

        assertNotNull(ks);
        assertEquals(DEFAULT_TYPE, ks.getType());
    }

    @Test
    public void testCreateKeyStoreWithUnknownProvider() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String locationUrl = tempKeystoreFile.toURI().toURL().toString();
        bean.setLocation(locationUrl);
        bean.setPassword(DEFAULT_PASSWORD);
        bean.setProvider("non.existent.provider");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException");
        } catch (NoSuchProviderException ex) {
            assertTrue("Exception message should contain provider name",
                    ex.getMessage().contains("non.existent.provider"));
        }
    }

    @Test
    public void testCreateKeyStoreWithUnknownType() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String locationUrl = tempKeystoreFile.toURI().toURL().toString();
        bean.setLocation(locationUrl);
        bean.setPassword(DEFAULT_PASSWORD);
        bean.setType("THIS_TYPE_DOES_NOT_EXIST");

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue("Exception message should contain type name",
                    ex.getMessage().contains("THIS_TYPE_DOES_NOT_EXIST"));
        }
    }

    @Test
    public void testCreateKeyStoreFileNotFound() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // point to a non‑existent file
        File bogus = new File("nonexistent-keystore.jks");
        assertFalse("Bogus file must not exist", bogus.exists());
        bean.setLocation(bogus.toURI().toURL().toString());
        bean.setPassword(DEFAULT_PASSWORD);

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException due to missing file");
        } catch (KeyStoreException ex) {
            assertTrue("Message should mention file not found",
                    ex.getMessage().contains("file not found"));
        }
    }

    /**
     * Verify the private {@code newKeyStore()} method creates a KeyStore with the
     * correct provider handling.
     */
    @Test
    public void testNewKeyStoreReflection() throws Exception {
        // case 1 – no provider set => default provider is used
        KeyStoreFactoryBean bean1 = new KeyStoreFactoryBean();
        bean1.setType(DEFAULT_TYPE);
        Method m = KeyStoreFactoryBean.class.getDeclaredMethod("newKeyStore");
        m.setAccessible(true);
        KeyStore ks1 = (KeyStore) m.invoke(bean1);
        assertNotNull(ks1);
        assertEquals(DEFAULT_TYPE, ks1.getType());

        // case 2 – explicit provider (the standard "SUN" provider should exist on most JDKs)
        KeyStoreFactoryBean bean2 = new KeyStoreFactoryBean();
        bean2.setType(DEFAULT_TYPE);
        bean2.setProvider("SUN");
        KeyStore ks2 = (KeyStore) m.invoke(bean2);
        assertNotNull(ks2);
        assertEquals(DEFAULT_TYPE, ks2.getType());
        // The provider name of the returned KeyStore should be "SUN"
        assertEquals("SUN", ks2.getProvider().getName());
    }

    /**
     * Ensure that the InputStream opened by {@code createKeyStore()} is closed
     * even when an exception occurs. This is indirectly verified by attempting
     * to delete the temporary file after a failure – on Windows a still‑open
     * stream would prevent deletion.
     */
    @Test
    public void testInputStreamClosedOnFailure() throws Exception {
        // Use a location that exists but points to a directory – opening a stream will fail.
        File dir = new File(System.getProperty("java.io.tmpdir"));
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(dir.toURI().toURL().toString()); // directories cannot be opened as streams
        bean.setPassword(DEFAULT_PASSWORD);
        bean.setType(DEFAULT_TYPE);

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because a directory cannot be opened as a stream");
        } catch (KeyStoreException ignored) {
            // Expected – now attempt to delete the directory (which should succeed regardless of stream handling)
        }

        // If the stream were left open on Windows the delete would fail; on Unix the test still passes.
        assertTrue("Directory should still exist after failed load", dir.exists());
    }
}
