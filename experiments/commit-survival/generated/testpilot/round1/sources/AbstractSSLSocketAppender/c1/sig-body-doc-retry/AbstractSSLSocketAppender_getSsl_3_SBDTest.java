package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSsl_3_SBDTest {

    @Test
    public void testGetSsl() {
        // Use the concrete SSLSocketAppender (a concrete subclass of AbstractSSLSocketAppender)
        // to avoid having to implement the abstract methods of AbstractSSLSocketAppender.
        AbstractSSLSocketAppender<?> appender = new ch.qos.logback.core.net.SSLSocketAppender();

        // First invocation should create a default SSLConfiguration instance.
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("The first call to getSsl() must not return null", firstCall);

        // Subsequent invocations must return the same instance (no new objects).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls to getSsl() must return the same instance",
                firstCall, secondCall);

        // Mutate the configuration and verify the mutation is retained,
        // confirming that the same object is being reused.
        KeyStoreFactoryBean ksfb = new KeyStoreFactoryBean(); // a minimal, empty keystore bean
        firstCall.setKeyStore(ksfb);

        SSLConfiguration thirdCall = appender.getSsl();
        assertSame("The SSLConfiguration instance should remain the same after mutation",
                firstCall, thirdCall);
        assertEquals("The mutated property must be retained",
                ksfb, thirdCall.getKeyStore());
    }
}
