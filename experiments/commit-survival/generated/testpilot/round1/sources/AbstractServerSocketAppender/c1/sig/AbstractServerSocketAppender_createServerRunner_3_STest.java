package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.ServerListener;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.Executor;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerRunner_3_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that supplies the abstract {@code getServerSocketFactory()} method.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Not used in this test – returning null is acceptable.
            return null;
        }

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Test
    public void testCreateServerRunner() throws Exception {
        // Arrange – mocks for the listener and executor that will be passed to the method.
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener = Mockito.mock(ServerListener.class);
        Executor mockExecutor = Mockito.mock(Executor.class);

        DummyAppender appender = new DummyAppender();

        // Use reflection to access the protected createServerRunner method.
        Method createRunnerMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("createServerRunner",
                        ServerListener.class,
                        Executor.class);
        createRunnerMethod.setAccessible(true);

        // Act – invoke the method.
        Object runner = createRunnerMethod.invoke(appender, mockListener, mockExecutor);

        // Assert – the runner is non‑null and of the expected inner type.
        assertNotNull("createServerRunner should not return null", runner);
        Class<?> runnerClass = runner.getClass();
        assertEquals("Runner should be an instance of AbstractServerSocketAppender$ServerRunner",
                AbstractServerSocketAppender.ServerRunner.class, runnerClass);

        // Verify that the private fields 'listener' and 'executor' hold the supplied instances.
        Field listenerField = runnerClass.getDeclaredField("listener");
        listenerField.setAccessible(true);
        Object listenerValue = listenerField.get(runner);
        assertSame("Listener field should contain the supplied listener", mockListener, listenerValue);

        Field executorField = runnerClass.getDeclaredField("executor");
        executorField.setAccessible(true);
        Object executorValue = executorField.get(runner);
        assertSame("Executor field should contain the supplied executor", mockExecutor, executorValue);
    }
}
