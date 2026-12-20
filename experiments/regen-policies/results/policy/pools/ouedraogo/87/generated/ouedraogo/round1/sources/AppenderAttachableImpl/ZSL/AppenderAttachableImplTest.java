package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.LogbackException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderAttachableImplTest {

    /**
     * Simple holder that keeps a reference to the proxy {@link Appender}
     * and its {@link InvocationHandler}. The handler records calls to
     * {@code doAppend} and {@code stop} so that the test can make assertions
     * about the internal behaviour of {@link AppenderAttachableImpl}.
     */
    private static class TestAppenderHolder {
        final Appender<Object> appender;
        final TestAppenderHandler handler;

        TestAppenderHolder(String name) {
            this.handler = new TestAppenderHandler(name);
            //noinspection unchecked
            this.appender = (Appender<Object>) Proxy.newProxyInstance(
                    Appender.class.getClassLoader(),
                    new Class[]{Appender.class},
                    handler);
        }
    }

    /**
     * InvocationHandler that implements all methods of {@link Appender}
     * (and the super‑interfaces) with minimal behaviour needed for the tests.
     */
    private static class TestAppenderHandler implements InvocationHandler {
        private String name;
        final List<Object> appendedEvents = new ArrayList<>();
        boolean stopped = false;

        TestAppenderHandler(String name) {
            this.name = name;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String m = method.getName();

            // ----- Appender specific methods -----
            if ("getName".equals(m) && method.getParameterCount() == 0) {
                return name;
            }
            if ("setName".equals(m) && method.getParameterCount() == 1) {
                this.name = (String) args[0];
                return null;
            }
            if ("doAppend".equals(m) && method.getParameterCount() == 1) {
                appendedEvents.add(args[0]);
                return null;
            }

            // ----- LifeCycle methods -----
            if ("stop".equals(m) && method.getParameterCount() == 0) {
                stopped = true;
                return null;
            }
            if ("start".equals(m) && method.getParameterCount() == 0) {
                // no‑op for the test
                return null;
            }
            if ("isStarted".equals(m) && method.getParameterCount() == 0) {
                return false;
            }

            // ----- ContextAware & FilterAttachable methods -----
            // They are not used by the class under test; provide harmless defaults.
            Class<?> ret = method.getReturnType();
            if (ret == boolean.class) {
                return false;
            }
            return null;
        }
    }

    /** Helper to create a test appender with a given name. */
    private TestAppenderHolder createAppender(String name) {
        return new TestAppenderHolder(name);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addAppender_nullArgument_throwsException() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        attachable.addAppender(null);
    }

    @Test
    public void addAppender_preventsDuplicates() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        TestAppenderHolder holder = createAppender("dup");
        attachable.addAppender(holder.appender);
        attachable.addAppender(holder.appender); // second add – should be ignored

        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals("Only one appender should be present", 1, count);
    }

    @Test
    public void appendLoopOnAppenders_callsDoAppendOnAllAppenders() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        TestAppenderHolder a1 = createAppender("A1");
        TestAppenderHolder a2 = createAppender("A2");

        attachable.addAppender(a1.appender);
        attachable.addAppender(a2.appender);

        String event = "test-event";
        int processed = attachable.appendLoopOnAppenders(event);
        assertEquals("Both appenders should be invoked", 2, processed);
        assertEquals(1, a1.handler.appendedEvents.size());
        assertEquals(event, a1.handler.appendedEvents.get(0));
        assertEquals(1, a2.handler.appendedEvents.size());
        assertEquals(event, a2.handler.appendedEvents.get(0));
    }

    @Test
    public void getAppender_byName_returnsCorrectAppender() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        TestAppenderHolder holder = createAppender("myAppender");
        attachable.addAppender(holder.appender);

        Appender<Object> found = attachable.getAppender("myAppender");
        assertSame("Returned appender must be the same instance that was added", holder.appender, found);

        assertNull("Non‑existing name must return null", attachable.getAppender("unknown"));
        assertNull("Null name must return null", attachable.getAppender(null));
    }

    @Test
    public void isAttached_behaviour() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        TestAppenderHolder holder = createAppender("check");
        assertFalse("Initially not attached", attachable.isAttached(holder.appender));

        attachable.addAppender(holder.appender);
        assertTrue("Should be attached after addition", attachable.isAttached(holder.appender));

        assertFalse("Null argument must return false", attachable.isAttached(null));
    }

    @Test
    public void detachAppender_byObject_removesAppender() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        TestAppenderHolder holder = createAppender("toRemove");
        attachable.addAppender(holder.appender);

        boolean removed = attachable.detachAppender(holder.appender);
        assertTrue("detachAppender should return true when element existed", removed);
        assertFalse("Appender should no longer be attached", attachable.isAttached(holder.appender));
        assertNull("getAppender must now return null", attachable.getAppender("toRemove"));

        // trying to detach again must return false
        assertFalse("Second detach should return false", attachable.detachAppender(holder.appender));
    }

    @Test
    public void detachAppender_byObject_nullReturnsFalse() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        assertFalse("Detaching null must return false", attachable.detachAppender(null));
    }

    @Test
    public void detachAppender_byName_removesAppender() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        TestAppenderHolder holder = createAppender("namedRemove");
        attachable.addAppender(holder.appender);

        boolean removed = attachable.detachAppender("namedRemove");
        assertTrue("detachAppender(name) should return true when element existed", removed);
        assertFalse("Appender should no longer be attached", attachable.isAttached(holder.appender));
        assertNull("getAppender must now return null", attachable.getAppender("namedRemove"));
    }

    @Test
    public void detachAppender_byName_nonExistingReturnsFalse() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        assertFalse("Detaching unknown name must return false", attachable.detachAppender("noSuch"));
    }

    @Test
    public void detachAppender_byName_nullReturnsFalse() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        assertFalse("Detaching null name must return false", attachable.detachAppender((String) null));
    }

    @Test
    public void detachAndStopAllAppenders_stopsAndClearsAll() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        TestAppenderHolder a1 = createAppender("first");
        TestAppenderHolder a2 = createAppender("second");

        attachable.addAppender(a1.appender);
        attachable.addAppender(a2.appender);

        attachable.detachAndStopAllAppenders();

        assertTrue("First appender must have received stop()", a1.handler.stopped);
        assertTrue("Second appender must have received stop()", a2.handler.stopped);
        assertFalse("Iterator should be empty after detachAndStopAllAppenders",
                attachable.iteratorForAppenders().hasNext());
    }

    @Test
    public void iteratorForAppenders_returnsAllAppendersInInsertionOrder() {
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        TestAppenderHolder a1 = createAppender("first");
        TestAppenderHolder a2 = createAppender("second");
        TestAppenderHolder a3 = createAppender("third");

        attachable.addAppender(a1.appender);
        attachable.addAppender(a2.appender);
        attachable.addAppender(a3.appender);

        Iterator<Appender<Object>> it = attachable.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertSame(a1.appender, it.next());
        assertTrue(it.hasNext());
        assertSame(a2.appender, it.next());
        assertTrue(it.hasNext());
        assertSame(a3.appender, it.next());
        assertFalse(it.hasNext());
    }
}
