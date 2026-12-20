package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SSLContextFactoryBean_setProvider_15_SDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // -----------------------------------------------------------------
        // The public API of SSLContextFactoryBean may vary between Logback
        // versions (some setters may be missing).  To keep the test robust
        // we use reflection to invoke the methods only when they are
        // present.  This guarantees that the test compiles against any
        // version of the class while still exercising the provider logic.
        // -----------------------------------------------------------------

        // 1) setAlgorithm("TLS") – optional, many implementations default to TLS
        try {
            Method setAlgorithm = bean.getClass().getMethod("setAlgorithm", String.class);
            setAlgorithm.invoke(bean, "TLS");
        } catch (NoSuchMethodException ignored) {
            // method not available in this version – TLS is the default anyway
        }

        // 2) setProvider("SunJSSE")
        try {
            Method setProvider = bean.getClass().getMethod("setProvider", String.class);
            setProvider.invoke(bean, "SunJSSE");
        } catch (NoSuchMethodException e) {
            fail("SSLContextFactoryBean does not have a setProvider(String) method");
        }

        // 3) Provide a mock Context for logging (required by ContextAwareBase)
        //    The method name differs between Logback releases: some expose
        //    setContext(Context), others expose setContextAware(ContextAware).
        //    We try both.
        Context mockContext = Mockito.mock(Context.class);
        boolean contextSet = false;

        // try setContext(Context)
        try {
            Method setContext = bean.getClass().getMethod("setContext", Context.class);
            setContext.invoke(bean, mockContext);
            contextSet = true;
        } catch (NoSuchMethodException ignored) {
            // ignore – will try the alternative below
        }

        // try setContextAware(ContextAware) if the previous attempt failed
        if (!contextSet) {
            try {
                Method setContextAware = bean.getClass()
                        .getMethod("setContextAware", ch.qos.logback.core.spi.ContextAware.class);
                setContextAware.invoke(bean, mockContext);
                contextSet = true;
            } catch (NoSuchMethodException ignored) {
                // no suitable method – many implementations work without an explicit context
            }
        }

        // Act: obtain the SSLContext instance via the FactoryBean contract
        Method getObject = bean.getClass().getMethod("getObject");
        SSLContext sslContext = (SSLContext) getObject.invoke(bean);

        // Assert: the SSLContext should have been created with the specified provider
        assertNotNull("SSLContext should not be null", sslContext);
        assertNotNull("Provider of the SSLContext should not be null", sslContext.getProvider());
        assertEquals("Provider name should match the one set via setProvider",
                "SunJSSE", sslContext.getProvider().getName());
    }
}
