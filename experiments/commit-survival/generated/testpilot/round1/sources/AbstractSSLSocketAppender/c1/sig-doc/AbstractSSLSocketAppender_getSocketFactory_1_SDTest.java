package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.net.SocketFactory;

/**
 * Unit test for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 *
 * The test creates a concrete subclass of the abstract appender, injects a mocked
 * {@link SSLConfiguration} and invokes the protected {@code getSocketFactory()}
 * method via reflection.  It then verifies that:
 *
 * <ul>
 *   <li>The returned object is a {@link ConfigurableSSLSocketFactory}.</li>
 *   <li>The factory holds the same {@link SSLConfiguration} instance that was
 *       supplied to the appender.</li>
 *   <li>The factory is not {@code null}.</li>
 * </ul>
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing the protected {@code getSocketFactory()} method.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        // AbstractSSLSocketAppender requires a concrete implementation of the
        // abstract method {@code append(Object)} – we provide a no‑op version.
        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testGetSocketFactory() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete appender and inject a mocked SSL config
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Mock the SSLConfiguration – we only need identity equality checks.
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        // The abstract appender provides a public setter for the configuration.
        appender.setSslConfiguration(mockSslConfig);

        // --------------------------------------------------------------------
        // Act – invoke the protected getSocketFactory() via reflection
        // --------------------------------------------------------------------
        Method getSocketFactoryMethod = AbstractSSLSocketAppender.class
                .getDeclaredMethod("getSocketFactory");
        getSocketFactoryMethod.setAccessible(true);
        SocketFactory socketFactory = (SocketFactory) getSocketFactoryMethod.invoke(appender);

        // --------------------------------------------------------------------
        // Assert – verify the returned factory and its internal state
        // --------------------------------------------------------------------
        assertNotNull("SocketFactory must not be null", socketFactory);
        assertThat(socketFactory, instanceOf(ConfigurableSSLSocketFactory.class));

        ConfigurableSSLSocketFactory configurableFactory = (ConfigurableSSLSocketFactory) socketFactory;
        // The factory should expose the same SSLConfiguration instance we set.
        SSLConfiguration returnedConfig = configurableFactory.getSslConfiguration();
        assertSame("The SSLConfiguration inside the factory must be the one supplied to the appender",
                mockSslConfig, returnedConfig);
    }
}
