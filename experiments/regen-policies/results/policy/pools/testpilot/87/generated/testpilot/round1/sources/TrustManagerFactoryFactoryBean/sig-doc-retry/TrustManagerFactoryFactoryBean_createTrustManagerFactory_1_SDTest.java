package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

/**
 * Tests for {@link TrustManagerFactoryFactoryBean#createTrustManagerFactory()}.
 */
public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SDTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // --------------------------------------------------------------------
        // Scenario 1: explicit algorithm and provider
        // --------------------------------------------------------------------
        TrustManagerFactoryFactoryBean beanWithProvider = new TrustManagerFactoryFactoryBean();
        beanWithProvider.setAlgorithm("PKIX");          // a standard algorithm present on the JDK
        // The correct provider that supplies the PKIX TrustManagerFactory algorithm is "SunJSSE"
        beanWithProvider.setProvider("SunJSSE");       // a standard provider present on the JDK

        TrustManagerFactory tmfWithProvider = beanWithProvider.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is set", tmfWithProvider);
        assertThat("Algorithm should match the one set on the bean", tmfWithProvider.getAlgorithm(), is("PKIX"));
        assertThat("Provider name should match the one set on the bean", tmfWithProvider.getProvider().getName(), is("SunJSSE"));

        // --------------------------------------------------------------------
        // Scenario 2: explicit algorithm, default provider (null)
        // --------------------------------------------------------------------
        TrustManagerFactoryFactoryBean beanDefaultProvider = new TrustManagerFactoryFactoryBean();
        beanDefaultProvider.setAlgorithm("PKIX");      // same algorithm, no provider set

        TrustManagerFactory tmfDefaultProvider = beanDefaultProvider.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is not set", tmfDefaultProvider);
        assertThat("Algorithm should match the one set on the bean", tmfDefaultProvider.getAlgorithm(), is("PKIX"));
        assertNotNull("Provider should be the platform default and therefore not null", tmfDefaultProvider.getProvider());
    }
}
