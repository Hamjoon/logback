package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link ResilientOutputStreamBase#setContext(Context)}.
 */
public class ResilientOutputStreamBase_setContext_12_STest {

    /**
     * Concrete subclass that supplies the abstract {@code openNewOutputStream()}
     * method and provides reflective access to the private {@code context} and
     * {@code statusManager} fields.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        @Override
        public void write(int b) {
            // no‑op – we are only interested in the context handling
        }

        @Override
        protected OutputStream openNewOutputStream() {
            // a harmless dummy stream; it will never be used in this test
            return new ByteArrayOutputStream();
        }

        /** Returns the private {@code context} field via reflection. */
        Context getContextField() {
            try {
                Field f = ResilientOutputStreamBase.class.getDeclaredField("context");
                f.setAccessible(true);
                return (Context) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Returns the private {@code statusManager} field via reflection. */
        StatusManager getStatusManagerField() {
            try {
                Field f = ResilientOutputStreamBase.class.getDeclaredField("statusManager");
                f.setAccessible(true);
                return (StatusManager) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Verifies that {@code setContext} stores the supplied {@link Context}
     * and extracts its {@link StatusManager}. Also checks that passing
     * {@code null} clears both fields.
     */
    @Test
    public void testSetContext() {
        // ----- arrange -------------------------------------------------------
        TestResilientOutputStream ros = new TestResilientOutputStream();

        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ----- act & assert (non‑null context) --------------------------------
        ros.setContext(mockContext);
        assertSame("Context should be stored unchanged", mockContext, ros.getContextField());
        assertSame("StatusManager should be taken from the Context", mockStatusManager,
                ros.getStatusManagerField());

        // ----- act & assert (null context) ------------------------------------
        ros.setContext(null);
        assertNull("Context should be cleared when null is passed", ros.getContextField());
        assertNull("StatusManager should be cleared when null Context is passed",
                ros.getStatusManagerField());
    }
}
