package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBean_getTrustManagerFactory_10_SDTest {

    @Test
    public void testGetTrustManagerFactory() {
        // Create the bean under test.
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // 1. Verify that the default TrustManagerFactoryFactoryBean is non‑null.
        TrustManagerFactoryFactoryBean defaultFactory = bean.getTrustManagerFactory();
        assertThat("Default TrustManagerFactoryFactoryBean should not be null",
                defaultFactory, is(notNullValue()));

        // 2. Install a custom TrustManagerFactoryFactoryBean and verify that the getter returns it.
        TrustManagerFactoryFactoryBean customFactory = new TrustManagerFactoryFactoryBean();
        bean.setTrustManagerFactory(customFactory);

        TrustManagerFactoryFactoryBean retrievedFactory = bean.getTrustManagerFactory();
        assertSame("Getter should return the custom TrustManagerFactoryFactoryBean that was set",
                customFactory, retrievedFactory);
    }
}
