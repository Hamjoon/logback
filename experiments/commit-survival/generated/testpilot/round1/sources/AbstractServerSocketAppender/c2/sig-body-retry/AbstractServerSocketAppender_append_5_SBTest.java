package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_append_5_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to inject mocks for the PST and to observe the
     * {@code postProcessEvent} call.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        private final PreSerializationTransformer<Object> pst;
        private boolean postProcessed = false;

        TestAppender(PreSerializationTransformer<Object> pst) {
            this.pst = pst;
        }

        boolean wasPostProcessed() {
            return postProcessed;
        }

        // The following methods are required by the abstract base class.
        // They are not used by the {@code append()} logic we are testing,
        // so we provide simple stub implementations.

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return pst;
        }

        // This method exists in the real class, but we keep the @Override
        // only if the method is present. If it is not, the annotation is
        // ignored by the compiler because the method is declared in the
        // superclass. (In the current Logback version it is declared,
        // so we keep the annotation.)
        @Override
        protected void postProcessEvent(Object event) {
            postProcessed = true; // just record that it was invoked
        }

        @Override
        protected void startServer() {
            // no‑op for the test
        }

        @Override
        protected void stopServer() {
            // no‑op for the test
        }

        @Override
        protected Class<? extends RemoteReceiverClient> getRemoteReceiverClientClass() {
            return RemoteReceiverClient.class;
        }

        @Override
        protected ServerSocket getServerSocket() {
            return null;
        }

        @Override
        public String getName() {
            return "test-appender";
        }
    }

    @Test
    public void testAppend() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare mocks
        // -----------------------------------------------------------------
        Object event = new Object();

        @SuppressWarnings("unchecked")
        PreSerializationTransformer<Object> pst = Mockito.mock(PreSerializationTransformer.class);
        Mockito.when(pst.transform(event)).thenReturn("SERIALIZED");

        RemoteReceiverClient client = Mockito.mock(RemoteReceiverClient.class);

        // -----------------------------------------------------------------
        // 2. Create the appender and inject a mocked runner that will
        //    forward the visitor to our mocked client.
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender(pst);

        // Obtain the private 'runner' field from the abstract class
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        Class<?> runnerClass = runnerField.getType();

        // Create a mock of the concrete runner type
        Object runnerMock = Mockito.mock(runnerClass);

        // When runner.accept(visitor) is called, invoke visitor.visit(client)
        Mockito.doAnswer(invocation -> {
            Object visitor = invocation.getArgument(0);
            Method visitMethod = visitor.getClass().getMethod("visit", RemoteReceiverClient.class);
            visitMethod.invoke(visitor, client);
            return null;
        }).when(runnerMock).accept(Mockito.any());

        // Inject the mocked runner into the appender
        runnerField.set(appender, runnerMock);

        // -----------------------------------------------------------------
        // 3. Invoke append(event) and verify the expected interactions
        // -----------------------------------------------------------------
        appender.append(event);

        // postProcessEvent must have been called
        assertTrue("postProcessEvent should have been invoked", appender.wasPostProcessed());

        // PST.transform must have been called with the original event
        Mockito.verify(pst, Mockito.times(1)).transform(event);

        // The client must have received the transformed (serializable) object
        Mockito.verify(client, Mockito.times(1)).offer(Mockito.eq("SERIALIZED"));

        // -----------------------------------------------------------------
        // 4. Reset interactions and test the null‑event shortcut
        // -----------------------------------------------------------------
        Mockito.reset(pst, client, runnerMock);
        appender.append(null);

        // No further interactions should have happened
        Mockito.verifyNoInteractions(pst, client, runnerMock);
    }
}
