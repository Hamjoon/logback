package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import java.io.File;
import java.io.FileOutputStream;
import java.security.KeyStore;

import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_STest {

    @Test
    public void testCreateKeyManagerFactory() throws Exception {
        // --------------------------------------------------------------
        // Arrange – configure the bean with a known algorithm and a
        //           temporary on‑disk KeyStore (the Logback bean does not
        //           expose a direct setKeyStore(KeyStore) method).
        // --------------------------------------------------------------
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        String algorithm = "SunX509";                     // always present
        bean.setAlgorithm(algorithm);

        // create an empty in‑memory keystore
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null);                              // initialise

        // store it to a temporary file so the bean can load it
        File ksFile = File.createTempFile("test-keystore", ".jks");
        ksFile.deleteOnExit();                           // clean‑up hint
        try (FileOutputStream fos = new FileOutputStream(ksFile)) {
            ks.store(fos, "changeit".toCharArray());
        }

        // configure the bean to use the temporary keystore file
        bean.setKeyStorePath(ksFile.getAbsolutePath());
        bean.setKeyStorePassword("changeit".toCharArray());
        bean.setKeyStoreType(KeyStore.getDefaultType());

        // --------------------------------------------------------------
        // Act – create the KeyManagerFactory
        // --------------------------------------------------------------
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // --------------------------------------------------------------
        // Assert – the factory is non‑null, uses the requested algorithm,
        //          and can produce key managers (i.e. it was correctly
        //          initialised with the supplied keystore).
        // --------------------------------------------------------------
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm of the created KeyManagerFactory should match the bean setting",
                algorithm, kmf.getAlgorithm());

        // sanity check – obtaining the key managers forces internal init if
        // it hasn't happened yet
        assertNotNull("Key managers should be obtainable after creation", kmf.getKeyManagers());
    }
}
