package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ResilientOutputStreamBase_write_4_STest {

    @Test
    public void testWrite() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal operation – the byte must be written to the underlying
        //    OutputStream.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // concrete implementation that writes to a ByteArrayOutputStream
        class NormalResilientOS extends ResilientOutputStreamBase {
            final ByteArrayOutputStream baos = new ByteArrayOutputStream();

            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // simply return the in‑memory stream
                return baos;
            }

            @Override
            protected void closeOutputStream() throws IOException {
                baos.close();
            }

            @Override
            protected String getFileName() {
                return "normal-test";
            }

            // expose the protected error‑free flag for the test
            public boolean isErrorFreePublic() {
                return super.isErrorFree();
            }
        }

        NormalResilientOS normal = new NormalResilientOS();
        normal.setContext(mockContext);
        normal.start();                     // initialise the component
        normal.write('A');                  // write a single byte
        normal.flush();

        // the underlying ByteArrayOutputStream must contain exactly the byte we wrote
        byte[] data = normal.baos.toByteArray();
        assertEquals("Exactly one byte should have been written", 1, data.length);
        assertEquals("The written byte must be 'A'", (byte) 'A', data[0]);

        // -----------------------------------------------------------------
        // 2. Error handling – an IOException should be caught, the stream
        //    marked as not error‑free and an ErrorStatus must be added to
        //    the StatusManager.
        // -----------------------------------------------------------------
        OutputStream failingOs = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("simulated failure"))
               .when(failingOs).write(Mockito.anyInt());

        class FailingResilientOS extends ResilientOutputStreamBase {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                return failingOs;
            }

            @Override
            protected void closeOutputStream() throws IOException {
                // nothing to close
            }

            @Override
            protected String getFileName() {
                return "failing-test";
            }

            // expose the protected error‑free flag for the test
            public boolean isErrorFreePublic() {
                return super.isErrorFree();
            }
        }

        FailingResilientOS failing = new FailingResilientOS();
        failing.setContext(mockContext);
        failing.start();

        // invoke write – the IOException is swallowed internally
        failing.write('B');

        // after the failure the stream must be marked as not error‑free
        assertFalse("Stream should be marked as not error‑free after IOException",
                failing.isErrorFreePublic());

        // an ErrorStatus must have been added to the StatusManager
        ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
        Mockito.verify(mockStatusManager).add(captor.capture());
        ErrorStatus capturedStatus = captor.getValue();

        // the origin (file name) must contain the failing file name
        assertThat("ErrorStatus should contain the failing file name",
                capturedStatus.getOrigin(), containsString("failing-test"));
        // the throwable message must contain our simulated message
        assertThat("ErrorStatus should contain the exception message",
                capturedStatus.getThrowable().getMessage(), containsString("simulated failure"));
    }
}
