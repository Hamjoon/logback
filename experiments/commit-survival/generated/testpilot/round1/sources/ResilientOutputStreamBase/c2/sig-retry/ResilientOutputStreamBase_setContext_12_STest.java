package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_setContext_12_STest {

    /**
     * A minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that allows us to instantiate the abstract class for testing.
     */
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        /**
         * {@inheritDoc}
         * <p>
         * The current Logback version defines {@code openNewOutputStream()} as the
         * single abstract method that concrete subclasses must implement.  The
         * dummy simply returns an in‑memory {@link ByteArrayOutputStream}.
         */
        @Override
        protected OutputStream openNewOutputStream() throws IOException {
            return delegate;
        }
    }

    @Test
    public void testSetContext() throws Exception {
        // Create the test instance
        DummyResilientOutputStream ros = new DummyResilientOutputStream();

        // ---- First scenario: non‑null context ---------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // invoke the method under test
        ros.setContext(mockContext);

        // Use reflection to verify the private fields have been set correctly
        Field ctxField = ResilientOutputStreamBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object ctxValue = ctxField.get(ros);
        assertSame("Context field should be set to the supplied mock", mockContext, ctxValue);

        Field smField = ResilientOutputStreamBase.class.getDeclaredField("statusManager");
        smField.setAccessible(true);
        Object smValue = smField.get(ros);
        assertSame("StatusManager field should be set to the one obtained from the context",
                mockStatusManager, smValue);

        // ---- Second scenario: null context ------------------------------------
        ros.setContext(null);

        // After setting a null context both fields must be null
        assertNull("Context field should become null after passing null", ctxField.get(ros));
        assertNull("StatusManager field should become null after passing null", smField.get(ros));
    }
}
