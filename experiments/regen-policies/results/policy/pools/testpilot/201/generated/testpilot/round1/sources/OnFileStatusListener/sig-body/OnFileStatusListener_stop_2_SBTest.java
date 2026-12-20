package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnFileStatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OnFileStatusListener_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // ---------- scenario 1: listener is started, ps is non‑null ----------
        OnFileStatusListener listener = new OnFileStatusListener();

        // mock a PrintStream and inject it
        PrintStream mockPs = Mockito.mock(PrintStream.class);
        setField(listener, "ps", mockPs);

        // force the internal started flag to true
        setField(listener, "isStarted", true);

        // invoke stop()
        listener.stop();

        // verify that the PrintStream was closed and the listener is no longer started
        Mockito.verify(mockPs, Mockito.times(1)).close();
        assertThat(getField(listener, "isStarted"), is(false));

        // ---------- scenario 2: listener is NOT started ----------
        // reset mock interactions
        Mockito.reset(mockPs);

        // set the started flag to false again
        setField(listener, "isStarted", false);
        // (ps stays the same mock instance)

        // invoke stop() – nothing should happen
        listener.stop();

        // verify that close() was NOT called this time
        Mockito.verify(mockPs, Mockito.never()).close();
        // the started flag should remain false
        assertThat(getField(listener, "isStarted"), is(false));
    }

    /** Utility to set a (possibly private) field via reflection. */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Utility to read a (possibly private) field via reflection. */
    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Walk the class hierarchy to locate the declared field. */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
