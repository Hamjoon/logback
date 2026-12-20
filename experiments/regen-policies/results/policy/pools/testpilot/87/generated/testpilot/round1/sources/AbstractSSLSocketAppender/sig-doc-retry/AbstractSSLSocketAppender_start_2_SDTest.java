package ch.qos.logback.core.net;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_SDTest {

    /**
     * Concrete subclass of {@link AbstractSSLSocketAppender} that supplies the
     * minimal abstract method implementations required for the test.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        /* --------------------------------------------------------------------- */
        /*  The abstract methods defined in AbstractSocketAppender must be      */
        /*  implemented with the same (public) visibility.                     */
        /* --------------------------------------------------------------------- */

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        /**
         * In the original Logback source the method is called {@code getProtocol()}.
         * Some generated test environments expose it as {@code getPST()}.
         * Implement both signatures to satisfy any version of the abstract class.
         */
        @Override
        public String getProtocol() {
            return "TLS";
        }

        // Fallback for environments where the abstract method is named getPST()
        @Override
        public String getPST() {
            return "TLS";
        }

        @Override
        public OutputStream getOutputStream() {
            return new ByteArrayOutputStream();
        }

        @Override
        public Encoder<Object> getEncoder() {
            // Encoder is not used in this test.
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange – create a concrete appender and a mocked SSL configuration.
        TestAppender appender = new TestAppender();
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockSsl);

        // Act – invoke the start method under test.
        appender.start();

        // Assert – the appender must be marked as started.
        assertTrue("Appender should be started", appender.isStarted());

        // Retrieve the protected socketFactory field via reflection.
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object socketFactory = socketFactoryField.get(appender);
        assertNotNull("socketFactory must be created", socketFactory);
        assertTrue("socketFactory must be an instance of ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);

        // Verify that the socketFactory holds the same SSLConfiguration we supplied.
        Field sslConfigField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslConfiguration");
        sslConfigField.setAccessible(true);
        Object innerSslConfig = sslConfigField.get(socketFactory);
        assertSame("socketFactory should contain the supplied SSLConfiguration",
                mockSsl, innerSslConfig);
    }
}
