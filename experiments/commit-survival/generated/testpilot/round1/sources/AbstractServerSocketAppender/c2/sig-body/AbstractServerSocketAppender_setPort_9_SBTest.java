package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to instantiate the abstract class and inspect the
     * {@code port} field after invoking {@code setPort(int)}.
     */
    private static class ConcreteServerSocketAppender<E> extends AbstractServerSocketAppender<E> {

        // The abstract class requires a transformer; we can provide a dummy one.
        public ConcreteServerSocketAppender() {
            setEncoder(new ch.qos.logback.core.encoder.LayoutWrappingEncoder<E>());
        }

        @Override
        protected void startServer() {
            // No‑op for testing
        }

        @Override
        protected void stopServer() {
            // No‑op for testing
        }

        @Override
        protected String getRemoteHost() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        protected String getRemoteHostName() {
            return null;
        }

        @Override
        protected void append(E eventObject) {
            // No‑op for testing
        }

        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // No‑op for testing
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // No‑op for testing
        }

        @Override
        public void addInfo(String msg) {
            // No‑op for testing
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // No‑op for testing
        }

        @Override
        public void addWarn(String msg) {
            // No‑op for testing
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // No‑op for testing
        }

        @Override
        public void addError(String msg) {
            // No‑op for testing
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // No‑op for testing
        }

        @Override
        public void setName(String name) {
            // No‑op for testing
        }

        @Override
        public String getName() {
            return "ConcreteServerSocketAppender";
        }

        @Override
        public void setLayout(ch.qos.logback.core.Layout<E> layout) {
            // No‑op for testing
        }

        @Override
        public ch.qos.logback.core.Layout<E> getLayout() {
            return null;
        }

        @Override
        public void setEncoder(ch.qos.logback.core.encoder.Encoder<E> encoder) {
            // No‑op for testing
        }

        @Override
        public ch.qos.logback.core.encoder.Encoder<E> getEncoder() {
            return null;
        }

        @Override
        public void setContextName(String contextName) {
            // No‑op for testing
        }

        @Override
        public String getContextName() {
            return null;
        }

        @Override
        public void setPreSerializationTransformer(PreSerializationTransformer<E> pst) {
            // No‑op for testing
        }

        @Override
        public PreSerializationTransformer<E> getPreSerializationTransformer() {
            return null;
        }
    }

    @Test
    public void testSetPort() throws Exception {
        ConcreteServerSocketAppender<Object> appender = new ConcreteServerSocketAppender<>();

        // Choose an arbitrary, non‑negative port number for testing.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Use reflection to access the protected 'port' field defined in AbstractServerSocketAppender.
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
