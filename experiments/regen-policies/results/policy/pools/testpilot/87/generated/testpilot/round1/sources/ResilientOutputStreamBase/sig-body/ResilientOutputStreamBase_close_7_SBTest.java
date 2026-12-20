package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientOutputStreamBase;
import java.io.IOException;
import java.io.OutputStream;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ResilientOutputStreamBase#close()}.
 */
public class ResilientOutputStreamBase_close_7_SBTest {

    /**
     * Minimal concrete subclass that allows us to inject a mock {@link OutputStream}
     * into the protected {@code os} field.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {
        TestResilientOutputStream(OutputStream os) {
            this.os = os;
        }

        @Override
        protected void openFile() throws IOException {
            // No‑op for the test.
        }

        @Override
        public void write(int b) throws IOException {
            // Delegate to the underlying stream if present.
            if (os != null) {
                os.write(b);
            }
        }
    }

    @Test
    public void testClose() throws IOException {
        // -------------------------------------------------
        // 1. When the underlying OutputStream is non‑null,
        //    close() must delegate to it.
        // -------------------------------------------------
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        TestResilientOutputStream rosWithOs = new TestResilientOutputStream(mockOs);
        rosWithOs.close();
        Mockito.verify(mockOs, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2. When the underlying OutputStream is null,
        //    close() should be a no‑op and must not throw.
        // -------------------------------------------------
        TestResilientOutputStream rosWithoutOs = new TestResilientOutputStream(null);
        rosWithoutOs.close(); // should complete without exception
    }
}
