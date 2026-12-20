package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the behaviour of {@link ResilientOutputStreamBase#postIOFailure(IOException)}.
 */
public class ResilientOutputStreamBase_postIOFailure_6_SBTest {

    /**
     * Concrete subclass that supplies the minimal abstract contract of
     * {@link ResilientOutputStreamBase}. It also exposes a few protected members
     * for verification purposes.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        private final String description;
        private final OutputStream delegate = new ByteArrayOutputStream();

        TestResilientOutputStreamBase(String description) {
            this.description = description;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        protected OutputStream getOutputStream() {
            return delegate;
        }

        // the abstract method that the base class requires
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            // for the purpose of this test we simply return the same delegate
            return delegate;
        }

        // expose protected state for assertions
        boolean isPresumedClean() {
            return presumedClean;
        }
    }

    @Test
    public void testPostIOFailure() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create the test instance and inject the mocked context
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase("test-stream");
        ros.setContext(mockContext);               // registers the mock StatusManager
        assertTrue("presumedClean should start true", ros.isPresumedClean());

        // verify that the private recoveryCoordinator field is initially null
        Field rcField = ResilientOutputStreamBase.class.getDeclaredField("recoveryCoordinator");
        rcField.setAccessible(true);
        assertNull("recoveryCoordinator should start null", rcField.get(ros));

        // ----- create a mock RecoveryListener via a dynamic proxy -------------
        // the inner interface is package‑private, so we obtain it reflectively
        Class<?> listenerInterface = Class.forName(
                "ch.qos.logback.core.recovery.ResilientOutputStreamBase$RecoveryListener");

        final IOException[] capturedException = new IOException[1];
        Object proxyListener = Proxy.newProxyInstance(
                listenerInterface.getClassLoader(),
                new Class[]{listenerInterface},
                (proxy, method, args) -> {
                    if ("newFailure".equals(method.getName()) && args != null && args.length == 1) {
                        capturedException[0] = (IOException) args[0];
                    }
                    return null;
                });

        // invoke the protected addRecoveryListener method reflectively
        Method addListenerMethod = ResilientOutputStreamBase.class.getDeclaredMethod(
                "addRecoveryListener", listenerInterface);
        addListenerMethod.setAccessible(true);
        addListenerMethod.invoke(ros, proxyListener);

        IOException ioException = new IOException("boom");

        // ----- act -------------------------------------------------------------
        ros.postIOFailure(ioException);

        // ----- assert ----------------------------------------------------------
        // 1. presumedClean must be set to false
        assertFalse("presumedClean should be false after failure", ros.isPresumedClean());

        // 2. an ErrorStatus must have been added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", capturedStatus instanceof ErrorStatus);
        assertThat(capturedStatus.getMessage(),
                containsString("IO failure while writing to test-stream"));

        // 3. a RecoveryCoordinator must have been created
        Object rc = rcField.get(ros);
        assertNotNull("RecoveryCoordinator should be instantiated", rc);

        // 4. the listener must have been notified of the new failure
        assertSame("Listener should have received the same exception", ioException, capturedException[0]);
    }
}
