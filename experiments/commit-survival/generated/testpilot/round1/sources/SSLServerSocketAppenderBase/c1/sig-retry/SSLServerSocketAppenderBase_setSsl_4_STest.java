package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 */
public class SSLServerSocketAppenderBase_setSsl_4_STest {

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link SSLServerSocketAppenderBase}.  The abstract {@code getPST()} method is
     * not used in this test, so it simply returns {@code null}.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected ConfigurableSSLServerSocketFactory getPST() {
            // Not required for the current test scenario.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }
    }

    /** Helper – obtain the private {@code ssl} field from the base class. */
    private static SSLConfiguration getSslField(SSLServerSocketAppenderBase<?> appender) {
        try {
            Field f = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
            f.setAccessible(true);
            return (SSLConfiguration) f.get(appender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper – obtain the private {@code ssf} field from the base class. */
    private static ConfigurableSSLServerSocketFactory getFactoryField(SSLServerSocketAppenderBase<?> appender) {
        try {
            Field f = SSLServerSocketAppenderBase.class.getDeclaredField("ssf");
            f.setAccessible(true);
            return (ConfigurableSSLServerSocketFactory) f.get(appender);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper – obtain the private {@code ssl} field from the factory (if present). */
    private static SSLConfiguration getFactorySsl(ConfigurableSSLServerSocketFactory factory) {
        if (factory == null) {
            return null;
        }
        try {
            Field f = ConfigurableSSLServerSocketFactory.class.getDeclaredField("ssl");
            f.setAccessible(true);
            return (SSLConfiguration) f.get(factory);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testSetSsl() {
        // arrange
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);
        TestAppender appender = new TestAppender();

        // pre‑conditions: both fields are null
        assertThat(getSslField(appender), is(nullValue()));
        assertThat(getFactoryField(appender), is(nullValue()));

        // act – set a non‑null SSL configuration
        appender.setSsl(mockConfig);

        // assert – the appender's ssl field is set
        assertThat(getSslField(appender), sameInstance(mockConfig));

        // assert – the factory is created and its ssl field is set
        ConfigurableSSLServerSocketFactory factory = getFactoryField(appender);
        assertThat(factory, is(notNullValue()));
        assertThat(getFactorySsl(factory), sameInstance(mockConfig));

        // act – clear the SSL configuration by passing null
        appender.setSsl(null);

        // assert – both fields are cleared again
        assertThat(getSslField(appender), is(nullValue()));
        ConfigurableSSLServerSocketFactory factoryAfterClear = getFactoryField(appender);
        // the factory may stay non‑null, but its internal ssl must be cleared
        assertThat(getFactorySsl(factoryAfterClear), is(nullValue()));
    }
}
