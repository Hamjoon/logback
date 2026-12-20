package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Serializable;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code append(E)} method of {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_append_5_SBTest {

    /**
     * Concrete implementation of {@link AbstractServerSocketAppender} used for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;
        private boolean postProcessCalled = false;

        TestAppender(PreSerializationTransformer<String> pst) {
            this.pst = pst;
        }

        @Override
        protected void postProcessEvent(String event) {
            postProcessCalled = true;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override
        protected Class<? extends RemoteReceiverClient> getRemoteReceiverClientClass() {
            // The concrete class is not used in the test – any subclass will do.
            return RemoteReceiverClient.class;
        }

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        boolean isPostProcessCalled() {
            return postProcessCalled;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // mock the transformer that serialises the event
        @SuppressWarnings("unchecked")
        PreSerializationTransformer<String> pstMock = mock(PreSerializationTransformer.class);
        Serializable serialized = "SERIALIZED";
        when(pstMock.transform("myEvent")).thenReturn(serialized);

        // mock a client that will receive the serialised event
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender.RemoteReceiverClient clientMock =
                mock(AbstractServerSocketAppender.RemoteReceiverClient.class);

        // mock the runner that accepts a ClientVisitor and forwards it to the client
        @SuppressWarnings("unchecked")
        ServerRunner<AbstractServerSocketAppender.RemoteReceiverClient> runnerMock =
                mock(ServerRunner.class);
        // when the runner receives a visitor, invoke the visitor with our client mock
        doAnswer(invocation -> {
            ClientVisitor<AbstractServerSocketAppender.RemoteReceiverClient> visitor =
                    invocation.getArgument(0);
            visitor.visit(clientMock);
            return null;
        }).when(runnerMock).accept(any());

        // create the test appender and inject the mocked runner via reflection
        TestAppender appender = new TestAppender(pstMock);
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, runnerMock);

        // ----- act & assert (non‑null event) -----------------------------------
        appender.append("myEvent");

        // verify that post‑processing was performed
        assertTrue("postProcessEvent should have been called", appender.isPostProcessCalled());

        // verify that the transformer was used
        verify(pstMock, times(1)).transform("myEvent");

        // verify that the client received the serialised event
        verify(clientMock, times(1)).offer(serialized);

        // ----- act & assert (null event) ---------------------------------------
        // reset interactions to isolate the null‑event case
        reset(pstMock, clientMock, runnerMock);
        // (postProcessCalled flag is reset by creating a fresh appender)
        appender = new TestAppender(pstMock);
        runnerField.set(appender, runnerMock);

        appender.append(null);

        // No interaction should have happened for a null event
        verifyNoInteractions(pstMock, clientMock, runnerMock);
    }
}
