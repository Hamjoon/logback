package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class ConcurrentServerRunner_run_5_SDTest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real (but mock‑backed) instance of the class under test.
        //    ConcurrentServerRunner is abstract, so we let Mockito create a
        //    mock that calls real methods (CALLS_REAL_METHODS).
        // -----------------------------------------------------------------
        ConcurrentServerRunner runner = mock(ConcurrentServerRunner.class, CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 2. Prepare mocks for the collaborators that the runner uses
        // -----------------------------------------------------------------
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);
        ServerListener mockListener = mock(ServerListener.class);

        // -----------------------------------------------------------------
        // 3. Program the ServerSocket mock:
        //    - first call to accept() returns a socket
        //    - second call throws IOException to break the loop
        // -----------------------------------------------------------------
        when(mockServerSocket.accept())
                .thenReturn(mockSocket)                     // first iteration
                .thenThrow(new IOException("stop"));        // second iteration – forces exit

        // -----------------------------------------------------------------
        // 4. Inject the mocks into the private fields of the runner using
        //    reflection (the fields are package‑private in the original code)
        // -----------------------------------------------------------------
        setPrivateField(runner, "serverSocket", mockServerSocket);
        setPrivateField(runner, "executor", mockExecutor);
        setPrivateField(runner, "listener", mockListener);
        // the runner uses a volatile boolean “running” flag; make sure it is true
        setPrivateField(runner, "running", true);

        // -----------------------------------------------------------------
        // 5. Execute the method under test
        // -----------------------------------------------------------------
        runner.run();

        // -----------------------------------------------------------------
        // 6. Verify that the executor was asked to execute exactly one task
        // -----------------------------------------------------------------
        verify(mockExecutor, times(1)).execute(any(Runnable.class));

        // -----------------------------------------------------------------
        // 7. Capture the Runnable that was submitted and run it to ensure it
        //    interacts with the listener as expected
        // -----------------------------------------------------------------
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutor).execute(runnableCaptor.capture());
        Runnable submittedTask = runnableCaptor.getValue();

        // The task should invoke the listener with the socket we supplied.
        // Run the task and verify the interaction.
        submittedTask.run();
        verify(mockListener, times(1)).onMessage(eq((Object) mockSocket));
    }

    /**
     * Helper that sets a private (or package‑private) field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = null;
        Class<?> cls = target.getClass();
        // walk the hierarchy in case the field is declared in a superclass
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new IllegalStateException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        f.setAccessible(true);
        f.set(target, value);
    }
}
