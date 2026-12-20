import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.PreSerializationTransformer;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_stop_Test {

    private TestAppender appender;

    @Mock
    private Socket mockSocket;

    @Mock
    private Future<?> mockTask;

    /**
     * Concrete implementation used only for testing the stop() behaviour.
     */
//     private static class TestAppender extends AbstractSocketAppender<String> {

//         @Override
//         protected PreSerializationTransformer<String> getPST() {
//             // Dummy transformer – not needed for stop().
//             return event -> event;
//         }

//         @Override
//         protected void postProcessEvent(String event) {
//             // No‑op.
//         }

        /**
         * Expose the protected start() from {@link ch.qos.logback.core.AppenderBase}
         * without executing the networking logic that {@link AbstractSocketAppender#start()}
         * would perform.
         */
//         void forceStart() {
//             // AppenderBase.start() simply sets the started flag.
//             super.start();
//         }
    }

    /**
     * Subclass that throws after the normal stop() cleanup to verify
     * that cleanup still occurs.
     */
    private static class ThrowingAppender extends TestAppender {

//         @Override
//         public void stop() {
//             // invoke the real AbstractSocketAppender.stop()
//             super.stop();
//             // now simulate failure in the superclass stop()
//             throw new RuntimeException("super.stop failure");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender and inject the mocked resources.
        appender = new TestAppender();
        setPrivateField(appender, "started", true);
        setPrivateField(appender, "socket", mockSocket);
        setPrivateField(appender, "task", mockTask);
    }

    @AfterEach
    void teardownAfterEach() {
        appender = null;
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            // Walk the class hierarchy to find the field
            Class<?> cls = target.getClass();
            Field f = null;
            while (cls != null) {
                try {
                    f = cls.getDeclaredField(fieldName);
                    break;
                } catch (NoSuchFieldException e) {
                    cls = cls.getSuperclass();
                }
            }
            if (f == null) {
                throw new NoSuchFieldException(fieldName);
            }
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------
     1. stop_when_not_started
    --------------------------------------------------------------
     */
//     @Test
//     void stop_whenNotStarted_shouldReturnImmediately() {
//         // Arrange
//         setPrivateField(appender, "started", false);
//         setPrivateField(appender, "socket", mockSocket);
//         setPrivateField(appender, "task", mockTask);
//         // Act
//         appender.stop();
//         // Assert
//         verifyNoInteractions(mockSocket, mockTask);
//         assertFalse(appender.isStarted(), "Appender should remain not started");
//     }

//     @Test
//     void stop_whenStartedAndSocketIsNull_shouldCloseQuietlyAndCancelTask() {
//         setPrivateField(appender, "socket", null);
//         // Act
//         appender.stop();
//         // No socket interaction expected
//         verifyNoInteractions(mockSocket);
//         // Task must still be cancelled
//         verify(mockTask, times(1)).cancel(eq(true));
//         assertFalse(appender.isStarted());
//     }

//     @Test
//     void stop_whenStartedAndBothNull_shouldCloseQuietlyOnly() {
//         setPrivateField(appender, "socket", null);
//         setPrivateField(appender, "task", null);
//         // Act
//         appender.stop();
//         // No socket interaction
//         verifyNoInteractions(mockSocket);
//         // No task interaction
//         verifyNoInteractions(mockTask);
//         assertFalse(appender.isStarted());
//     }

    /* --------------------------------------------------------------
     3. stop_idempotent_behavior
    --------------------------------------------------------------
     */
//     @Test
//     void stop_idempotentBehavior_secondCallIsNoOp() {
//         // First call – normal cleanup
//         appender.stop();
//         // Reset mocks to capture any further interaction
//         reset(mockSocket, mockTask);
//         // Second call – should be a no‑op because started == false
//         appender.stop();
//         verifyNoInteractions(mockSocket, mockTask);
//         assertFalse(appender.isStarted(), "Appender remains stopped after second stop()");
//     }

    /* --------------------------------------------------------------
     6. stop_when_socket_close_throws_ioexception
    --------------------------------------------------------------
     */
//     @Test
//     void stop_socketCloseThrowsIOException_shouldSuppressAndContinue() throws IOException {
//         // Arrange: socket.close() throws checked IOException
//         doThrow(new IOException("boom")).when(mockSocket).close();
//         // Act (no exception should escape)
//         assertDoesNotThrow(() -> appender.stop());
//         // Verify that task cancellation still occurred
//         verify(mockTask, times(1)).cancel(eq(true));
//         // Appender must be stopped
//         assertFalse(appender.isStarted());
//     }

    /* --------------------------------------------------------------
     8. stop_when_super_stop_throws_exception
    --------------------------------------------------------------
     */
//     @Test
//     void stop_superStopThrowsRuntimeException_propagatesAfterCleanup() throws Exception {
//         // Use the ThrowingAppender which throws after the normal cleanup.
//         ThrowingAppender throwingAppender = new ThrowingAppender();
//         setPrivateField(throwingAppender, "started", true);
//         setPrivateField(throwingAppender, "socket", mockSocket);
//         setPrivateField(throwingAppender, "task", mockTask);
//         // Act & Assert
//         RuntimeException ex = assertThrows(RuntimeException.class, throwingAppender::stop);
//         assertEquals("super.stop failure", ex.getMessage());
//         // Verify that cleanup happened before the exception
//         verify(mockSocket, times(1)).close();
//         verify(mockTask, times(1)).cancel(eq(true));
//         // After the exception the appender is considered stopped (started flag cleared)
//         assertFalse(throwingAppender.isStarted(), "Appender should be marked as stopped even though super.stop threw");
//     }
}