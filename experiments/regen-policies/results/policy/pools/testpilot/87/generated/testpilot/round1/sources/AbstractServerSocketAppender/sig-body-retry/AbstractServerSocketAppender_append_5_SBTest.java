package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.ThreadFactory;

import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code append(E)} method of {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_append_5_SBTest {

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        final Object event = new Object();

        // mock the transformer that turns the event into a Serializable
        @SuppressWarnings("unchecked")
        final PreSerializationTransformer<Object> pst = Mockito.mock(PreSerializationTransformer.class);
        Mockito.when(pst.transform(event)).thenReturn("SERIALIZED");

        // mock a client that will receive the serialized event
        final RemoteReceiverClient mockClient = Mockito.mock(RemoteReceiverClient.class);

        // a dummy runner that simply forwards the visitor to the mocked client
        class DummyRunner {
            void accept(ClientVisitor<RemoteReceiverClient> visitor) {
                visitor.visit(mockClient);
            }
        }

        // flag that records whether postProcessEvent was invoked
        final boolean[] postProcessed = new boolean[1];

        // concrete subclass that supplies the required abstract members
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected PreSerializationTransformer<Object> getPST() {
                return pst;
            }

            @Override
            protected void postProcessEvent(Object event) {
                postProcessed[0] = true;
            }

            // -----------------------------------------------------------------
            // The following abstract methods are not relevant for this test.
            // They are overridden with harmless stubs.
            // -----------------------------------------------------------------
            @Override
            protected Class<RemoteReceiverClient> getRemoteReceiverClientClass() {
                return RemoteReceiverClient.class;
            }

            @Override
            protected AbstractServerSocketAppender.RemoteReceiverClientFactory getRemoteReceiverClientFactory() {
                // not needed for this test
                return null;
            }

            @Override
            protected ThreadFactory getRemoteReceiverClientThreadFactory() {
                // not needed for this test
                return null;
            }

            @Override
            protected String getRemoteReceiverClientThreadName() {
                // not needed for this test
                return null;
            }

            @Override
            protected int getRemoteReceiverClientThreadPriority() {
                // not needed for this test
                return Thread.NORM_PRIORITY;
            }

            @Override
            protected boolean getRemoteReceiverClientThreadDaemon() {
                // not needed for this test
                return false;
            }

            @Override
            protected ThreadGroup getRemoteReceiverClientThreadGroup() {
                // not needed for this test
                return null;
            }

            @Override
            protected ClassLoader getRemoteReceiverClientThreadContextClassLoader() {
                // not needed for this test
                return null;
            }
        };

        // inject the dummy runner into the appender (the field is package‑private)
        java.lang.reflect.Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, new DummyRunner());

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        appender.append(event);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // postProcessEvent must have been called
        assertTrue("postProcessEvent should have been invoked", postProcessed[0]);

        // the transformer must have been used
        Mockito.verify(pst).transform(event);

        // the client must have received the serialized event
        Mockito.verify(mockClient).offer("SERIALIZED");
    }
}
