package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_setContext_12_STest {

    /**
     * A minimal concrete implementation of {@link ResilientOutputStreamBase}
     * that allows us to instantiate the abstract class for testing.
     */
    private static class DummyResilientOutputStream extends ResilientOutputStreamBase {
        /**
         * Returns a dummy {@link OutputStream}. The concrete implementation is
         * irrelevant for the {@code setContext} test – we only need a non‑null
         * stream so that the base class can be instantiated without throwing.
         */
        @Override
        protected OutputStream openNewOutputStream() {
            return new ByteArrayOutputStream();
        }
    }

    /**
     * Helper that walks the class hierarchy to fetch a (possibly private) field value.
     */
    private static Object getField(Object target, String name) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in hierarchy of " + target.getClass());
    }

    @Test
    public void testSetContext() throws Exception {
        // ----- arrange -------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        DummyResilientOutputStream ros = new DummyResilientOutputStream();

        // ----- pre‑condition checks -------------------------------------------
        assertNull("Context should be null before setContext()", getField(ros, "context"));
        assertNull("StatusManager should be null before setContext()", getField(ros, "statusManager"));

        // ----- act: set a non‑null context ----------------------------------
        ros.setContext(mockContext);

        // ----- assert: fields are correctly populated ------------------------
        assertSame("Context field must be the one supplied",
                mockContext, getField(ros, "context"));
        assertSame("StatusManager field must be the one returned by Context",
                mockStatusManager, getField(ros, "statusManager"));

        // ----- act: set a null context (clearing) ---------------------------
        ros.setContext(null);

        // ----- assert: fields are cleared ------------------------------------
        assertNull("Context should be cleared after setContext(null)", getField(ros, "context"));
        assertNull("StatusManager should be cleared after setContext(null)", getField(ros, "statusManager"));
    }
}
