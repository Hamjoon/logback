package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConsoleAppender_start_3_SBTest {

    @Test
    public void testStart() throws Exception {
        // ---------- Scenario 1 : without Jansi ----------
        ConsoleAppender appenderNoJansi = Mockito.spy(new ConsoleAppender());

        // mock ConsoleTarget to return a known stream
        ConsoleTarget mockTarget1 = Mockito.mock(ConsoleTarget.class);
        ByteArrayOutputStream targetStream1 = new ByteArrayOutputStream();
        Mockito.when(mockTarget1.getStream()).thenReturn(targetStream1);

        // inject the mock target (field is private)
        setPrivateField(appenderNoJansi, "target", mockTarget1);

        // configure appender
        appenderNoJansi.setWithJansi(false);

        // invoke start()
        appenderNoJansi.start();

        // verify that the output stream is exactly the target stream
        OutputStream actualOut1 = (OutputStream) getPrivateField(appenderNoJansi, "outputStream");
        assertSame("OutputStream should be the raw target stream when withJansi is false",
                targetStream1, actualOut1);

        // verify that the appender is marked as started (super.start() was called)
        assertTrue("Appender should be started after start()", appenderNoJansi.isStarted());

        // ---------- Scenario 2 : with Jansi ----------
        ConsoleAppender appenderWithJansi = Mockito.spy(new ConsoleAppender());

        ConsoleTarget mockTarget2 = Mockito.mock(ConsoleTarget.class);
        ByteArrayOutputStream targetStream2 = new ByteArrayOutputStream();
        Mockito.when(mockTarget2.getStream()).thenReturn(targetStream2);
        setPrivateField(appenderWithJansi, "target", mockTarget2);

        appenderWithJansi.setWithJansi(true);

        // stub wrapWithJansi to return a different stream
        ByteArrayOutputStream wrappedStream = new ByteArrayOutputStream();
        Mockito.doReturn(wrappedStream)
                .when(appenderWithJansi)
                .wrapWithJansi(Mockito.eq(targetStream2));

        // invoke start()
        appenderWithJansi.start();

        // verify that the output stream is the wrapped stream
        OutputStream actualOut2 = (OutputStream) getPrivateField(appenderWithJansi, "outputStream");
        assertSame("OutputStream should be the Jansi‑wrapped stream when withJansi is true",
                wrappedStream, actualOut2);

        // verify that the appender is marked as started
        assertTrue("Appender should be started after start()", appenderWithJansi.isStarted());
    }

    // -------------------------------------------------------------------------
    // Helper methods for reflective field access
    // -------------------------------------------------------------------------
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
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
