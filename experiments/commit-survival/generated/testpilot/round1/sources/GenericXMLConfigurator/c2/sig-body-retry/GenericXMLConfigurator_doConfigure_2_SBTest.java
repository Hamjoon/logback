package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_2_SBTest {

    /**
     * Verifies that {@link GenericXMLConfigurator#doConfigure(java.net.URL)} correctly
     * disables caching on the {@link URLConnection}, obtains the {@link InputStream},
     * and closes it after configuration.  The test uses a custom {@link URLStreamHandler}
     * that supplies a controllable {@link URLConnection} so that we can inspect the
     * interactions.
     */
    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a URL that uses a custom protocol handler returning a
        //    test URLConnection.
        // -----------------------------------------------------------------
        TestURLStreamHandler handler = new TestURLStreamHandler();
        URL url = new URL(null, "test://dummy/config.xml", handler);

        // -----------------------------------------------------------------
        // 2. Create a concrete GenericXMLConfigurator (the class is abstract
        //    because it requires an implicit‑rule supplier).  We provide a
        //    no‑op implementation.
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
                // no implicit rules needed for this test
            }
        };
        configurator.setContext(new ContextBase());

        // -----------------------------------------------------------------
        // 3. Execute the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(url);

        // -----------------------------------------------------------------
        // 4. Verify that caching was disabled on the connection.
        // -----------------------------------------------------------------
        TestURLConnection conn = handler.getConnection();
        assertNotNull("The custom URLConnection should have been created", conn);
        assertFalse("Caching must be disabled (setUseCaches(false) called)",
                conn.isUseCaches());

        // -----------------------------------------------------------------
        // 5. Verify that the InputStream supplied by the connection was
        //    closed by GenericXMLConfigurator.doConfigure(URL).
        // -----------------------------------------------------------------
        assertTrue("The InputStream must be closed after configuration",
                conn.getTrackingStream().isClosed());
    }

    // -----------------------------------------------------------------
    // Helper classes
    // -----------------------------------------------------------------

    /**
     * A {@link URLConnection} that records whether {@code setUseCaches(false)}
     * was called and provides a tracking {@link InputStream}.
     */
    private static class TestURLConnection extends URLConnection {

        private final TrackingInputStream trackingStream;

        protected TestURLConnection(URL url) {
            super(url);
            // Minimal XML expected by Logback
            byte[] data = "<configuration></configuration>"
                    .getBytes(StandardCharsets.UTF_8);
            this.trackingStream = new TrackingInputStream(
                    new ByteArrayInputStream(data));
        }

        @Override
        public void connect() throws IOException {
            // No real connection needed.
        }

        @Override
        public void setUseCaches(boolean usecaches) {
            super.setUseCaches(usecaches);
            // The flag is stored in the superclass; we expose it via isUseCaches().
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return trackingStream;
        }

        TrackingInputStream getTrackingStream() {
            return trackingStream;
        }
    }

    /**
     * A {@link URLStreamHandler} that creates a {@link TestURLConnection}.
     */
    private static class TestURLStreamHandler extends URLStreamHandler {

        private TestURLConnection connection;

        @Override
        protected URLConnection openConnection(URL u) throws IOException {
            connection = new TestURLConnection(u);
            return connection;
        }

        TestURLConnection getConnection() {
            return connection;
        }
    }

    /**
     * An {@link InputStream} wrapper that records whether {@code close()}
     * has been invoked.
     */
    private static class TrackingInputStream extends InputStream {

        private final InputStream delegate;
        private boolean closed = false;

        TrackingInputStream(InputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }

        @Override
        public int read(byte[] b) throws IOException {
            return delegate.read(b);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return delegate.read(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        boolean isClosed() {
            return closed;
        }
    }
}
