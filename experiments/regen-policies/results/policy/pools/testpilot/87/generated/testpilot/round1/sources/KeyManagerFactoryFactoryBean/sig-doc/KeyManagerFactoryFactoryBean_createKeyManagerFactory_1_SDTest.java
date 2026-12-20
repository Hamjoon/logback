package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import java.io.IOException;
import java.security.*;

import static org.junit.Assert.*;

public class KeyManagerFactoryFactoryBean_createKeyManagerFactory_1_SDTest {

    @Test
    public void testCreateKeyManagerFactory() throws NoSuchAlgorithmException,
            NoSuchProviderException, KeyStoreException, IOException, CertificateException {
        // Prepare an empty in‑memory keystore (type JKS is universally available)
        KeyStore ks = KeyStore.getInstance("JKS");
        char[] password = "changeit".toCharArray();
        ks.load(null, password); // creates an empty keystore

        // Configure the factory bean
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();
        bean.setKeyStore(ks);
        bean.setKeyStorePassword(new String(password));
        // Use a well‑known algorithm that is guaranteed to exist on the JDK
        String algorithm = "SunX509";
        bean.setAlgorithm(algorithm);

        // Exercise the method under test
        KeyManagerFactory kmf = bean.createKeyManagerFactory();

        // Verify the result
        assertNotNull("KeyManagerFactory should not be null", kmf);
        assertEquals("Algorithm of the created factory should match the bean configuration",
                algorithm, kmf.getAlgorithm());
        // Provider may be null if the default provider is used; ensure we have a provider name
        assertNotNull("Provider of the created factory should not be null", kmf.getProvider());
    }
}
