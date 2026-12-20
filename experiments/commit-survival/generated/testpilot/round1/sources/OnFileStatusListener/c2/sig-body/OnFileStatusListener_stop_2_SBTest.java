package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests the {@code stop()} method of {@link OnFileStatusListener}.
 *
 * The test verifies two behaviours in a single test method:
 * <ul>
 *   <li>If the listener has not been started, {@code stop()} must not attempt to close the underlying {@link PrintStream}.</li>
 *   <li>If the listener is started, {@code stop()} must close the {@code PrintStream} and mark the listener as not started (the super class logic).</li>
 * </ul>
 */
public class OnFileStatusListener_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a listener with a mocked PrintStream
        // -----------------------------------------------------------------
        OnFileStatusListener listener = new OnFileStatusListener();
        PrintStream mockPs = Mockito.mock(PrintStream.class);

        // inject the mock PrintStream into the private field "ps"
        setField(listener, "ps", mockPs);

        // -----------------------------------------------------------------
        // 1) Listener NOT started – stop() should be a no‑op
        // -----------------------------------------------------------------
        setField(listener, "isStarted", false);
        listener.stop();

        // verify that close() was never invoked
        Mockito.verify(mockPs, Mockito.never()).close();

        // -----------------------------------------------------------------
        // 2) Listener started – stop() must close the stream and clear the flag
        // -----------------------------------------------------------------
        setField(listener, "isStarted", true);
        listener.stop();

        // the PrintStream should have been closed exactly once
        Mockito.verify(mockPs, Mockito.times(1)).close();

        // the super class should have cleared the started flag
        boolean stillStarted = (boolean) getField(listener, "isStarted");
        assertFalse("Listener should be marked as not started after stop()", stillStarted);
    }

    // -----------------------------------------------------------------
    // Reflection helpers
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
