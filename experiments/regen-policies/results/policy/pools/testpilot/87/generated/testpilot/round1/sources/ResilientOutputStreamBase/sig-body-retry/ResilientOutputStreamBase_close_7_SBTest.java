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

        /**
         * The real {@code ResilientOutputStreamBase} requires subclasses to provide a
         * method that creates a new underlying {@link OutputStream}.  For the purpose
         * of this test the method is never called, so we simply return {@code null}.
         */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            return null;
        }

        /**
         * Called by the base class when the stream is (re)opened.  No‑op for the test.
         */
        @Override
        protected void openFile() throws IOException {
            // No‑op for the test.
        }

        /**
         * {@link OutputStream#write(int)} in the base class does **not** declare
         * {@code throws IOException}, therefore the overriding method must match
         * that signature.
         */
        @Override
        public void write(int b) {
            if (os != null) {
                try {
                    os.write(b);
                } catch (IOException ignored) {
                    // Ignored – not relevant for the close() tests.
                }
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
