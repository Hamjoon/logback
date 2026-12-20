package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_close_7_SBTest {

    @Test
    public void testClose() throws Exception {
        // Create a concrete instance of the abstract ResilientOutputStreamBase
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            // Minimal implementation of the abstract method(s)
            @Override
            protected OutputStream getOutputStream() throws IOException {
                return null;
            }

            // The ContextAware interface requires a Context; we can return null for this test
            @Override
            public Context getContext() {
                return null;
            }

            @Override
            public void setContext(Context context) {
                // no‑op
            }

            @Override
            public void addStatus(Status status) {
                // no‑op
            }

            @Override
            public void addInfo(String msg) {
                // no‑op
            }

            @Override
            public void addInfo(String msg, Throwable ex) {
                // no‑op
            }

            @Override
            public void addWarn(String msg) {
                // no‑op
            }

            @Override
            public void addWarn(String msg, Throwable ex) {
                // no‑op
            }

            @Override
            public void addError(String msg) {
                // no‑op
            }

            @Override
            public void addError(String msg, Throwable ex) {
                // no‑op
            }

            @Override
            public void addStatus(Status status) {
                // no‑op
            }

            @Override
            public void addInfo(InfoStatus infoStatus) {
                // no‑op
            }

            @Override
            public void addWarn(InfoStatus warnStatus) {
                // no‑op
            }

            @Override
            public void addError(ErrorStatus errorStatus) {
                // no‑op
            }

            @Override
            public StatusManager getStatusManager() {
                return null;
            }
        };

        // Mock an OutputStream to verify close() delegation
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // Use reflection to inject the mock into the private 'os' field
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        osField.set(ros, mockOs);

        // Invoke close() – should delegate to the mock's close()
        ros.close();

        // Verify that the mock's close() was called exactly once
        Mockito.verify(mockOs, Mockito.times(1)).close();

        // Now set the internal os to null and ensure close() does not throw
        osField.set(ros, null);
        // No exception should be thrown
        ros.close();
    }
}
