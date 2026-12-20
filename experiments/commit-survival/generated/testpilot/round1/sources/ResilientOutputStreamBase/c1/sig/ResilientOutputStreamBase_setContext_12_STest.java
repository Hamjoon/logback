package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ResilientOutputStreamBase#setContext(Context)}.
 */
public class ResilientOutputStreamBase_setContext_12_STest {

    /**
     * Verifies that {@code setContext} stores the supplied {@link Context}
     * and extracts its {@link StatusManager}. Also checks that passing
     * {@code null} clears both fields.
     */
    @Test
    public void testSetContext() {
        // ----- arrange -------------------------------------------------------
        // concrete subclass exposing the protected fields via getters
        class TestResilientOutputStream extends ResilientOutputStreamBase {
            @Override public void write(int b) { /* no‑op */ }
            public Context getContextField() { return this.context; }
            public StatusManager getStatusManagerField() { return this.statusManager; }
        }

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
