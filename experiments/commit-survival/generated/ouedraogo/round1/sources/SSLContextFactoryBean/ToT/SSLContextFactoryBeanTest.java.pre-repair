package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLContextFactoryBean}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Default behaviour of getters (protocol, provider, factories, secure random).</li>
 *   <li>System‑property based key‑store discovery and location handling.</li>
 *   <li>Successful creation of an {@link SSLContext} with default configuration.</li>
 *   <li>Creation of an {@link SSLContext} when a valid provider and protocol are supplied.</li>
 *   <li>Error handling when an unknown provider is requested.</li>
 * </ul>
 * <p>
 * A tiny {@link SimpleContextAware} implementation is used instead of a mock,
 * because the task forbids mocking library interfaces.
 */
public class SSLContextFactoryBeanTest {

    private static final String KS_PROP = "javax.net.ssl.keyStore";
    private static final String KS_PROVIDER_PROP = KS_PROP + "Provider";
    private static final String KS_PASSWORD_PROP = KS_PROP + "Password";
    private static final String KS_TYPE_PROP = KS_PROP + "Type";

    private SSLContextFactoryBean factory;
    private SimpleContextAware context;

    @Before
    public void setUp() {
        factory = new SSLContextFactoryBean();
        context = new SimpleContextAware();
    }

    @After
    public void tearDown() {
        // clean up any system properties we may have set
        System.clearProperty(KS_PROP);
        System.clearProperty(KS_PROVIDER_PROP);
        System.clearProperty(KS_PASSWORD_PROP);
        System.clearProperty(KS_TYPE_PROP);
    }

    /**
     * Simple concrete implementation of {@link ContextAware} that records
     * informational messages in a list for later verification.
     */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> infos = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        List<String> getInfos() {
            return infos;
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 1. Default getters                                                       **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testDefaultProtocol() {
        // No protocol set → should return SSL.DEFAULT_PROTOCOL
        assertEquals("SSL.DEFAULT_PROTOCOL should be used when none is set",
                SSL.DEFAULT_PROTOCOL, factory.getProtocol());
    }

    @Test
    public void testDefaultProviderIsNull() {
        assertNull("Provider defaults to null", factory.getProvider());
    }

    @Test
    public void testDefaultSecureRandomFactoryBean() {
        SecureRandomFactoryBean srfb = factory.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean must be non‑null", srfb);
        // The bean itself does not expose the algorithm until createSecureRandom() is called,
        // but we can at least verify that the created SecureRandom is not null.
        try {
            assertNotNull("SecureRandom created by default bean must be non‑null",
                    srfb.createSecureRandom());
        } catch (Exception e) {
            fail("Unexpected exception while creating SecureRandom: " + e);
        }
    }

    @Test
    public void testDefaultKeyManagerFactoryBean() {
        assertNotNull("Default KeyManagerFactoryFactoryBean must be non‑null",
                factory.getKeyManagerFactory());
    }

    @Test
    public void testDefaultTrustManagerFactoryBean() {
        assertNotNull("Default TrustManagerFactoryFactoryBean must be non‑null",
                factory.getTrustManagerFactory());
    }

    /** --------------------------------------------------------------------- **/
    /** 2. System‑property based key‑store handling                               **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testKeyStoreFromSystemPropertiesWhenNotSet() {
        // No system property → getKeyStore() should return null
        assertNull("When no system property is defined, keyStore should be null",
                factory.getKeyStore());
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenSet() {
        // Arrange system properties
        System.setProperty(KS_PROP, "/tmp/keystore.jks");
        System.setProperty(KS_PROVIDER_PROP, "FakeProvider");
        System.setProperty(KS_PASSWORD_PROP, "secret");
        System.setProperty(KS_TYPE_PROP, "JKS");

        // Act
        KeyStoreFactoryBean ksBean = factory.getKeyStore();

        // Assert
        assertNotNull("KeyStoreFactoryBean must be created from system properties", ksBean);
        assertEquals("file:/tmp/keystore.jks", ksBean.getLocation()); // locationFromSystemProperty adds file:
        assertEquals("FakeProvider", ksBean.getProvider());
        assertEquals("secret", ksBean.getPassword());
        assertEquals("JKS", ksBean.getType());
    }

    /** --------------------------------------------------------------------- **/
    /** 3. SSLContext creation – default configuration                           **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testCreateContextWithDefaults() throws Exception {
        // No keyStore / trustStore / custom provider → should succeed
        SSLContext ctx = factory.createContext(context);
        assertNotNull("SSLContext must be created", ctx);
        // Verify that an informational message about the protocol/provider was logged
        assertFalse("Info messages should contain protocol information",
                context.getInfos().isEmpty());
        assertTrue("Info message should contain protocol name",
                context.getInfos().get(0).contains(ctx.getProtocol()));
    }

    /** --------------------------------------------------------------------- **/
    /** 4. SSLContext creation – custom protocol and provider                     **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testCreateContextWithExplicitProtocolAndProvider() throws Exception {
        // Use a protocol that is guaranteed to exist on the JDK
        factory.setProtocol("TLS");
        // Use the default SunJSSE provider which is always present
        factory.setProvider("SunJSSE");

        SSLContext ctx = factory.createContext(context);
        assertNotNull("SSLContext must be created", ctx);
        assertEquals("TLS", ctx.getProtocol());
        assertEquals("SunJSSE", ctx.getProvider().getName());

        // Verify that the info log contains both protocol and provider
        String info = context.getInfos().get(0);
        assertTrue(info.contains("TLS"));
        assertTrue(info.contains("SunJSSE"));
    }

    /** --------------------------------------------------------------------- **/
    /** 5. SSLContext creation – unknown provider should raise exception          **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testCreateContextWithUnknownProviderThrows() {
        factory.setProvider("com.fake.NoSuchProvider");
        try {
            factory.createContext(context);
            fail("Expected NoSuchProviderException because the provider does not exist");
        } catch (NoSuchProviderException e) {
            // Expected path
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 6. Location handling – ensure file: prefix logic                         **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testLocationFromSystemPropertyAddsFilePrefix() throws Exception {
        // Directly invoke the private method via reflection
        java.lang.reflect.Method m = SSLContextFactoryBean.class
                .getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);

        // Property without prefix
        System.setProperty("test.prop", "/tmp/somefile");
        String result = (String) m.invoke(factory, "test.prop");
        assertEquals("file:/tmp/somefile", result);

        // Property already with file: prefix
        System.setProperty("test.prop", "file:/already/prefixed");
        result = (String) m.invoke(factory, "test.prop");
        assertEquals("file:/already/prefixed", result);
    }

    /** --------------------------------------------------------------------- **/
    /** 7. getKeyStore / getTrustStore lazily initialise from system props     **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testGetTrustStoreUsesSystemProperty() {
        // Set trust store system property only
        System.setProperty("javax.net.ssl.trustStore", "/tmp/truststore.jks");
        // No provider/password/type set → they stay null
        KeyStoreFactoryBean tsBean = factory.getTrustStore();
        assertNotNull("TrustStore bean should be created from system property", tsBean);
        assertEquals("file:/tmp/truststore.jks", tsBean.getLocation());
        assertNull(tsBean.getProvider());
        assertNull(tsBean.getPassword());
        assertNull(tsBean.getType());
    }

    /** --------------------------------------------------------------------- **/
    /** 8. verify that createSecureRandom returns a non‑null SecureRandom       **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testCreateSecureRandomReturnsSecureRandom() throws Exception {
        // Use reflection to call the private method
        java.lang.reflect.Method m = SSLContextFactoryBean.class
                .getDeclaredMethod("createSecureRandom", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(factory, context);
        assertNotNull("SecureRandom must be created", result);
        assertTrue(result instanceof java.security.SecureRandom);
    }

    /** --------------------------------------------------------------------- **/
    /** 9. Ensure that when no keyStore is configured, createKeyManagers returns null **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testCreateKeyManagersReturnsNullWhenNoKeyStore() throws Exception {
        java.lang.reflect.Method m = SSLContextFactoryBean.class
                .getDeclaredMethod("createKeyManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(factory, context);
        assertNull("When no keyStore is configured, key managers should be null", result);
    }

    /** --------------------------------------------------------------------- **/
    /** 10. Ensure that when no trustStore is configured, createTrustManagers returns null **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testCreateTrustManagersReturnsNullWhenNoTrustStore() throws Exception {
        java.lang.reflect.Method m = SSLContextFactoryBean.class
                .getDeclaredMethod("createTrustManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(factory, context);
        assertNull("When no trustStore is configured, trust managers should be null", result);
    }

    /** --------------------------------------------------------------------- **/
    /** 11. Verify that getKeyStore caches the result (does not re‑read system props) **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testGetKeyStoreCachesResult() {
        System.setProperty(KS_PROP, "/tmp/keystore.jks");
        KeyStoreFactoryBean first = factory.getKeyStore();
        // Change the system property after first call
        System.setProperty(KS_PROP, "/tmp/other.jks");
        KeyStoreFactoryBean second = factory.getKeyStore();

        // Should be the same instance (cached) and still contain the original location
        assertSame("KeyStoreFactoryBean should be cached", first, second);
        assertEquals("file:/tmp/keystore.jks", first.getLocation());
    }

    /** --------------------------------------------------------------------- **/
    /** 12. Verify that getSecureRandom returns a new instance each call when explicitly set **/
    /** --------------------------------------------------------------------- **/

    @Test
    public void testSetAndGetSecureRandom() {
        SecureRandomFactoryBean custom = new SecureRandomFactoryBean();
        factory.setSecureRandom(custom);
        assertSame("Getter should return the bean we set", custom, factory.getSecureRandom());
    }

}
