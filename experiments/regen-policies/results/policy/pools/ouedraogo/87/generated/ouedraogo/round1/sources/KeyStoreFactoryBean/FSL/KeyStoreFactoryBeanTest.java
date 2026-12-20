package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;

public class KeyStoreFactoryBeanTest {

    /**
     * Helper that creates a temporary JKS keystore file containing no entries.
     * The file is deleted on JVM exit.
     */
    private File createEmptyJksFile(String password) throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray());

        File tmp = File.createTempFile("ksfactorybean-test", ".jks");
        tmp.deleteOnExit();

        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            ks.store(fos, password.toCharArray());
        }
        return tmp;
    }

    @Test
    public void testCreateKeyStoreSuccess() throws Exception {
        String password = "changeit";
        File ksFile = createEmptyJksFile(password);

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(ksFile.toURI().toURL().toString()); // e.g. file:/tmp/....
        bean.setType("JKS");
        bean.setPassword(password);
        // no provider – default provider will be used

        KeyStore ks = bean.createKeyStore();

        assertNotNull("KeyStore should be created", ks);
        assertEquals("Keystore type must match", "JKS", ks.getType());
        assertTrue("Keystore should be empty", ks.size() == 0);
    }

    @Test
    public void testCreateKeyStoreWithExplicitProvider() throws Exception {
        // Use the standard Sun provider which is guaranteed to be present on the JDK
        String provider = "SUN";
        String password = "changeit";
        File ksFile = createEmptyJksFile(password);

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(ksFile.toURI().toURL().toString());
        bean.setType("JKS");
        bean.setProvider(provider);
        bean.setPassword(password);

        KeyStore ks = bean.createKeyStore();

        assertNotNull("KeyStore should be created with provider", ks);
        assertEquals("Provider must be SUN", provider, ks.getProvider().getName());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateKeyStoreNullLocation() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(null);
        bean.setType("JKS");
        bean.setPassword("any");
        bean.createKeyStore(); // should throw IllegalArgumentException
    }

    @Test
    public void testCreateKeyStoreFileNotFound() throws Exception {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        // Point to a file that does not exist
        URL bogus = new URL("file:/nonexistent/keystore.jks");
        bean.setLocation(bogus.toString());
        bean.setType("JKS");
        bean.setPassword("any");

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException because the file does not exist");
        } catch (KeyStoreException ex) {
            assertTrue("Message must contain 'file not found'",
                    ex.getMessage().contains("file not found"));
        }
    }

    @Test
    public void testCreateKeyStoreNoSuchAlgorithm() throws Exception {
        String password = "changeit";
        File ksFile = createEmptyJksFile(password);

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(ksFile.toURI().toURL().toString());
        bean.setType("THIS_TYPE_DOES_NOT_EXIST");
        bean.setPassword(password);

        try {
            bean.createKeyStore();
            fail("Expected NoSuchAlgorithmException for unknown keystore type");
        } catch (NoSuchAlgorithmException ex) {
            assertTrue("Message must contain the unknown type",
                    ex.getMessage().contains("THIS_TYPE_DOES_NOT_EXIST"));
        }
    }

    @Test
    public void testCreateKeyStoreNoSuchProvider() throws Exception {
        String password = "changeit";
        File ksFile = createEmptyJksFile(password);

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(ksFile.toURI().toURL().toString());
        bean.setType("JKS");
        bean.setProvider("com.example.nonexistent.Provider");
        bean.setPassword(password);

        try {
            bean.createKeyStore();
            fail("Expected NoSuchProviderException for unknown provider");
        } catch (NoSuchProviderException ex) {
            assertTrue("Message must contain the unknown provider name",
                    ex.getMessage().contains("com.example.nonexistent.Provider"));
        }
    }

    @Test
    public void testCreateKeyStoreLoadFailure() throws Exception {
        // Create a file with random data – loading it as a keystore will fail with IOException
        File corrupt = File.createTempFile("ksfactorybean-corrupt", ".jks");
        corrupt.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(corrupt)) {
            fos.write(new byte[]{0, 1, 2, 3, 4, 5});
        }

        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        bean.setLocation(corrupt.toURI().toURL().toString());
        bean.setType("JKS");
        bean.setPassword("any");

        try {
            bean.createKeyStore();
            fail("Expected KeyStoreException caused by IOException while loading");
        } catch (KeyStoreException ex) {
            assertTrue("Root cause should be an IOException",
                    ex.getCause() instanceof IOException);
            assertTrue("Message should contain the location",
                    ex.getMessage().contains(corrupt.getAbsolutePath()));
        }
    }

    @Test
    public void testGettersAndDefaults() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Defaults – we cannot reference SSL directly, but we can assert that the
        // returned values are non‑null and non‑empty (the library guarantees defaults).
        assertNotNull("Default type must not be null", bean.getType());
        assertFalse("Default type must not be empty", bean.getType().isEmpty());

        assertNotNull("Default password must not be null", bean.getPassword());
        // The default password may be empty; we only check non‑null.

        assertNull("Provider defaults to null", bean.getProvider());
        assertNull("Location defaults to null", bean.getLocation());
    }

    @Test
    public void testSetAndGetProperties() {
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        bean.setLocation("classpath:mykeystore.jks");
        bean.setType("PKCS12");
        bean.setProvider("SUN");
        bean.setPassword("secret");

        assertEquals("classpath:mykeystore.jks", bean.getLocation());
        assertEquals("PKCS12", bean.getType());
        assertEquals("SUN", bean.getProvider());
        assertEquals("secret", bean.getPassword());
    }
}
