package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

import static org.junit.Assert.*;

public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_STest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // ---- Scenario 1: algorithm + explicit provider ----
        TrustManagerFactoryFactoryBean beanWithProvider = new TrustManagerFactoryFactoryBean();
        beanWithProvider.setAlgorithm("SunX509");
        beanWithProvider.setProvider("SunJSSE");

        TrustManagerFactory tmfWithProvider = beanWithProvider.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is set", tmfWithProvider);
        assertEquals("Algorithm should match the one set on the bean", "SunX509", tmfWithProvider.getAlgorithm());
        assertNotNull("Provider should be resolved for the given name", tmfWithProvider.getProvider());
        assertEquals("Provider name should match the one set on the bean", "SunJSSE", tmfWithProvider.getProvider().getName());

        // ---- Scenario 2: algorithm only (no provider) ----
        TrustManagerFactoryFactoryBean beanWithoutProvider = new TrustManagerFactoryFactoryBean();
        beanWithoutProvider.setAlgorithm("SunX509");
        // No provider is set here

        TrustManagerFactory tmfWithoutProvider = beanWithoutProvider.createTrustManagerFactory();

        assertNotNull("TrustManagerFactory should not be null when provider is omitted", tmfWithoutProvider);
        assertEquals("Algorithm should match the one set on the bean", "SunX509", tmfWithoutProvider.getAlgorithm());
        // When no provider is specified, the JDK picks a default provider; we only verify that a provider is present.
        assertNotNull("A default provider should be selected when none is specified", tmfWithoutProvider.getProvider());
    }
}
