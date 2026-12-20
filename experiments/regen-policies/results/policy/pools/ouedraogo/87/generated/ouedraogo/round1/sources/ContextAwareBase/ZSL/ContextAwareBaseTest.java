package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ContextAwareBaseTest {

    /** Simple in‑memory StatusManager used only for test verification. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statuses);
        }

        @Override
        public int getCount() {
            return statuses.size();
        }

        // The remaining methods are not needed for the tests – provide no‑op / dummy implementations.
        @Override public boolean add(StatusListener listener) { return false; }
        @Override public void remove(StatusListener listener) { }
        @Override public void clear() { statuses.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(); }
    }

    /** Helper that creates a Context proxy returning the supplied StatusManager. */
    private static Context createContextProxy(final StatusManager sm) {
        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String name = method.getName();
                if ("getStatusManager".equals(name)) {
                    return sm;
                }
                // Return sensible defaults for primitive return types.
                Class<?> ret = method.getReturnType();
                if (ret.isPrimitive()) {
                    if (ret == boolean.class) return false;
                    if (ret == int.class) return 0;
                    if (ret == long.class) return 0L;
                    if (ret == double.class) return 0.0d;
                    if (ret == float.class) return 0.0f;
                    if (ret == short.class) return (short)0;
                    if (ret == byte.class) return (byte)0;
                    if (ret == char.class) return '\0';
                }
                return null;
            }
        };
        return (Context) Proxy.newProxyInstance(
                Context.class.getClassLoader(),
                new Class[]{Context.class},
                handler);
    }

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @Before
    public void setUpStreams() {
        originalOut = System.out;
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    @Test
    public void testSetContextAndGetContext() {
        ContextAwareBase ca = new ContextAwareBase();
        SimpleStatusManager sm = new SimpleStatusManager();
        Context ctx = createContextProxy(sm);

        // first set – should succeed
        ca.setContext(ctx);
        assertSame("Context should be the one that was set", ctx, ca.getContext());

        // setting the *same* instance again must be a no‑op, not an exception
        ca.setContext(ctx);
        assertSame("Context should remain unchanged after setting the same instance", ctx, ca.getContext());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetContextDifferentInstanceThrows() {
        ContextAwareBase ca = new ContextAwareBase();
        SimpleStatusManager sm1 = new SimpleStatusManager();
        SimpleStatusManager sm2 = new SimpleStatusManager();

        Context ctx1 = createContextProxy(sm1);
        Context ctx2 = createContextProxy(sm2);

        ca.setContext(ctx1);
        // Different instance – should throw IllegalStateException
        ca.setContext(ctx2);
    }

    @Test
    public void testAddInfoCreatesInfoStatusWithCorrectOriginAndMessage() {
        SimpleStatusManager sm = new SimpleStatusManager();
        Context ctx = createContextProxy(sm);
        ContextAwareBase ca = new ContextAwareBase();
        ca.setContext(ctx);

        String msg = "test info message";
        ca.addInfo(msg);

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals("Exactly one status should have been added", 1, list.size());

        Status status = list.get(0);
        assertTrue("Status should be an instance of InfoStatus", status instanceof InfoStatus);
        assertEquals("Message must match", msg, status.getMessage());
        assertSame("Origin must be the ContextAwareBase instance (default declared origin)", ca, status.getOrigin());
        assertNull("Throwable should be null when not supplied", status.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowable() {
        SimpleStatusManager sm = new SimpleStatusManager();
        Context ctx = createContextProxy(sm);
        ContextAwareBase ca = new ContextAwareBase();
        ca.setContext(ctx);

        String msg = "info with exception";
        RuntimeException ex = new RuntimeException("boom");
        ca.addInfo(msg, ex);

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());

        Status status = list.get(0);
        assertTrue(status instanceof InfoStatus);
        assertEquals(msg, status.getMessage());
        assertSame(ca, status.getOrigin());
        assertSame(ex, status.getThrowable());
    }

    @Test
    public void testAddWarnAndAddErrorPropagation() {
        SimpleStatusManager sm = new SimpleStatusManager();
        Context ctx = createContextProxy(sm);
        ContextAwareBase ca = new ContextAwareBase();
        ca.setContext(ctx);

        ca.addWarn("warn message");
        ca.addError("error message", new IllegalArgumentException("bad"));

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals("Two statuses should have been recorded", 2, list.size());

        Status warn = list.get(0);
        assertTrue(warn instanceof WarnStatus);
        assertEquals("warn message", warn.getMessage());
        assertSame(ca, warn.getOrigin());
        assertNull(warn.getThrowable());

        Status error = list.get(1);
        assertTrue(error instanceof ErrorStatus);
        assertEquals("error message", error.getMessage());
        assertSame(ca, error.getOrigin());
        assertTrue(error.getThrowable() instanceof IllegalArgumentException);
        assertEquals("bad", error.getThrowable().getMessage());
    }

    @Test
    public void testDeclaredOriginWhenUsingConstructor() {
        Object customOrigin = new Object();
        ContextAwareBase ca = new ContextAwareBase((ContextAware) customOrigin); // using the constructor that accepts a ContextAware
        SimpleStatusManager sm = new SimpleStatusManager();
        Context ctx = createContextProxy(sm);
        ca.setContext(ctx);

        ca.addInfo("msg");

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(1, list.size());
        Status status = list.get(0);
        assertSame("Origin should be the object supplied to the constructor", customOrigin, status.getOrigin());
    }

    @Test
    public void testNoContextWarningPrintedOnlyOnce() {
        ContextAwareBase ca = new ContextAwareBase();

        // No context set – first call should print a warning
        ca.addInfo("first");
        String firstOut = outContent.toString().trim();
        assertTrue("Warning should be printed on first call when no context", firstOut.contains("LOGBACK: No context given for"));

        // Reset captured output
        outContent.reset();

        // Subsequent calls must not print the warning again
        ca.addWarn("second");
        ca.addError("third");
        assertEquals("No further warning should be printed after the first one", 0, outContent.size());
    }
}
