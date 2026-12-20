package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_write_4_STest {

    @Test
    public void testWrite() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the underlying OutputStream, Context and StatusManager
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Concrete implementation of the abstract class that returns the mock OutputStream
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                return mockOut;
            }
        };
        ros.setContext(mockContext);

        // Initialise the ResilientOutputStreamBase.
        // The current version of the class does not expose a public start() method,
        // so we invoke it reflectively if it exists; otherwise we set the internal
        // output stream field directly.
        try {
            Method startMethod = ros.getClass().getMethod("start");
            startMethod.invoke(ros);
        } catch (NoSuchMethodException ignored) {
            // Fallback – directly inject the mock OutputStream into the private field.
            Field outField = ResilientOutputStreamBase.class.getDeclaredField("outputStream");
            outField.setAccessible(true);
            outField.set(ros, mockOut);
        }

        // ----- act & assert (normal write) ------------------------------------
        ros.write(0x41); // write the character 'A'
        Mockito.verify(mockOut).write(0x41);

        // ----- act & assert (exception handling) -----------------------------
        // Make the mock throw an IOException on the next write
        Mockito.doThrow(new IOException("simulated failure")).when(mockOut).write(0x42);
        // The write method must swallow the exception and report it via the StatusManager
        ros.write(0x42); // should not propagate the IOException

        // Verify that an ErrorStatus was added to the StatusManager
        Mockito.verify(mockStatusManager).add(Mockito.argThat(new ArgumentMatcher<Status>() {
            @Override
            public boolean matches(Status status) {
                if (!(status instanceof ErrorStatus)) {
                    return false;
                }
                String msg = ((ErrorStatus) status).getMessage();
                return msg != null && msg.contains("IO failure");
            }
        }));
    }
}
