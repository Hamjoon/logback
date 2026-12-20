package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.security.KeyStore;
import javax.net.ssl.KeyManagerFactory;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyManagerFactory()}.
 */
public class SSLContextFactoryBean_getKeyManagerFactory_8_STest {

    @Test
    public void testGetKeyManagerFactory() throws Exception {
        // -----------------------------------------------------------------
        // Prepare an SSLContextFactoryBean with a minimal (empty) keystore.
        // -----------------------------------------------------------------
        SSLContextFactoryBean sslBean = new SSLContextFactoryBean();

        // SSLContextFactoryBean extends ContextAwareBase, which needs a Context.
        // A mock is sufficient for the purpose of this unit test.
        sslBean.setContext(Mockito.mock(ch.qos.logback.core.Context.class));

        // Create an empty in‑memory keystore.
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null); // initialise empty keystore

        // Configure the bean with the empty keystore and a dummy password.
        char[] password = "changeit".toCharArray();
        sslBean.setKeyStore(ks);
        sslBean.setKeyStorePassword(password);

        // Initialise the bean – this will also initialise the inner
        // KeyManagerFactoryFactoryBean.
        sslBean.afterPropertiesSet();

        // -----------------------------------------------------------------
        // Retrieve the KeyManagerFactoryFactoryBean and verify its state.
        // -----------------------------------------------------------------
        SSLContextFactoryBean.KeyManagerFactoryFactoryBean kmfBean = sslBean.getKeyManagerFactory();
        assertNotNull("The KeyManagerFactoryFactoryBean should not be null", kmfBean);

        // The factory bean should produce a non‑null KeyManagerFactory.
        KeyManagerFactory kmf = kmfBean.getObject();
        assertNotNull("The produced KeyManagerFactory should not be null", kmf);

        // With an empty keystore we expect no key managers to be available.
        assertThat("KeyManagerFactory should contain zero key managers for an empty keystore",
                kmf.getKeyManagers().length, Matchers.is(0));
    }
}
