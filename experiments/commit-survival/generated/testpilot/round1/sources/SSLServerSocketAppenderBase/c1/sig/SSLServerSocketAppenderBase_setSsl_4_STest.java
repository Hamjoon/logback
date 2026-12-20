package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 */
public class SSLServerSocketAppenderBase_setSsl_4_STest {

    /**
     * A minimal concrete subclass that exposes the protected fields for verification.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {
        // expose the protected ssl field
        SSLConfiguration getSslField() {
            return this.ssl;
        }

        // expose the protected ssf field
        ConfigurableSSLServerSocketFactory getFactory() {
            return this.ssf;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testSetSsl() {
        // arrange
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);
        TestAppender appender = new TestAppender();

        // pre‑conditions: fields are null
        assertThat(appender.getSslField(), is(nullValue()));
        assertThat(appender.getFactory().getSsl(), is(nullValue()));

        // act – set a non‑null SSL configuration
        appender.setSsl(mockConfig);

        // assert – both the appender's ssl field and the factory's ssl are set
        assertThat(appender.getSslField(), sameInstance(mockConfig));
        assertThat(appender.getFactory().getSsl(), sameInstance(mockConfig));

        // act – clear the SSL configuration by passing null
        appender.setSsl(null);

        // assert – both fields are cleared again
        assertThat(appender.getSslField(), is(nullValue()));
        assertThat(appender.getFactory().getSsl(), is(nullValue()));
    }
}
