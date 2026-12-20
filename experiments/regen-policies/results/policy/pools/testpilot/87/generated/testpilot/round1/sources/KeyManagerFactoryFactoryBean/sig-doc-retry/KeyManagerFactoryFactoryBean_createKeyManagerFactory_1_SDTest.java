package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.*;
import java.security.cert.CertificateException;

import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SDTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException,
            NoSuchProviderException, KeyStoreException, IOException, CertificateException {

        // -----------------------------------------------------------------
        // 1. Prepare an empty in‑memory keystore (type JKS is universally
        //    available) and persist it to a temporary file so that the bean
        //    can load it via its public API (setKeyStorePath / setKeyStorePassword).
        // -----------------------------------------------------------------
        KeyStore ks = KeyStore.getInstance("JKS");
        char[] password = "changeit".toCharArray();
        ks.load(null, password); // creates an empty keystore

        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, password);
        }

        // -----------------------------------------------------------------
        // 2. Configure the factory bean using only the public setters that
        //    are guaranteed to exist in all supported Logback versions.
        // -----------------------------------------------------------------
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setKeyStorePath(tempFile.getAbsolutePath());
        bean.setKeyStorePassword(new String(password));

        // Use a well‑known algorithm that is guaranteed to exist on the JDK.
        String algorithm = "SunX509";
        bean.setAlgorithm(algorithm);

        // -----------------------------------------------------------------
        // 3. Exercise the method under test.
        // -----------------------------------------------------------------
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // -----------------------------------------------------------------
        // 4. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm of the created factory should match the bean configuration",
                algorithm, kmf.getAlgorithm());
        // Provider may be null if the default provider is used; ensure we have a provider name
        assertNotNull("Provider of the created factory should not be null", kmf.getProvider());
    }
}
