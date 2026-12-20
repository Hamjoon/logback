package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#stop()}.
 */
public class AsyncAppenderBase_stop_4_SBTest {

    /**
     * Verifies that {@code stop()} interrupts the worker thread, joins it,
     * and logs the appropriate message depending on whether the worker is still
     * alive after the join.
     */
    @Test
    public void testStop() throws Exception {
        // ---------- Scenario 1 : worker still alive after join -> warning ----------
        TestAsyncAppender appender1 = new TestAsyncAppender();
        // mock context (not used by our overrides)
        appender1.setContext(Mockito.mock(ch.qos.logback.core.Context.class));

        // force the appender to be in the "started" state
        setPrivateField(appender1, "started", true);

        // set maxFlushTime to a known value
        setPrivateField(appender1, "maxFlushTime", 100L);

        // populate the queue with two dummy events
        BlockingQueue<Object> queue1 = new LinkedBlockingQueue<>();
        queue1.add(new Object());
        queue1.add(new Object());
        setPrivateField(appender1, "blockingQueue", queue1);

        // custom worker that pretends to stay alive after join
        MockWorker worker1 = new MockWorker(true);
        setPrivateField(appender1, "worker", worker1);
        worker1.start(); // must be alive when stop() is invoked

        // invoke stop()
        appender1.stop();

        // verify interrupt was issued
        assertTrue("Worker should have been interrupted", worker1.interrupted);
        // verify a warning was logged containing the timeout and queue size
        assertEquals(1, appender1.warnings.size());
        String warnMsg = appender1.warnings.get(0);
        assertThat(warnMsg, Matchers.containsString("Max queue flush timeout (100 ms) exceeded"));
        assertThat(warnMsg, Matchers.containsString("2 queued events were possibly discarded"));
        // no info or error should be logged
        assertTrue(appender1.infos.isEmpty());
        assertTrue(appender1.errors.isEmpty());

        // ---------- Scenario 2 : worker terminates before timeout -> info ----------
        TestAsyncAppender appender2 = new TestAsyncAppender();
        appender2.setContext(Mockito.mock(ch.qos.logback.core.Context.class));
        setPrivateField(appender2, "started", true);
        setPrivateField(appender2, "maxFlushTime", 200L);
        BlockingQueue<Object> queue2 = new LinkedBlockingQueue<>();
        setPrivateField(appender2, "blockingQueue", queue2); // empty queue
        MockWorker worker2 = new MockWorker(false); // will finish quickly
        setPrivateField(appender2, "worker", worker2);
        worker2.start(); // start and let it finish immediately

        // give the quick worker a chance to terminate before we call stop()
        Thread.sleep(10);

        appender2.stop();

        // verify interrupt was issued
        assertTrue("Worker should have been interrupted", worker2.interrupted);
        // verify an info message was logged
        assertEquals(1, appender2.infos.size());
        String infoMsg = appender2.infos.get(0);
        assertThat(infoMsg, Matchers.containsString("Queue flush finished successfully within timeout"));
        // no warnings or errors should be logged
        assertTrue(appender2.warnings.isEmpty());
        assertTrue(appender2.errors.isEmpty());
    }

    /** Helper to set a private field via reflection. */
    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = null;
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                f = cls.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException("Field " + name + " not found in hierarchy of " + target.getClass());
        }
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Minimal concrete AsyncAppenderBase that records status messages. */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        final List<String> infos = new ArrayList<>();
        final List<String> warnings = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override
        protected void append(Object eventObject) {
            // no‑op for this test
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " : " + ex);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " : " + ex);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex);
        }
    }

    /**
     * Mock worker thread that records whether {@code interrupt()} was called
     * and can be configured to stay alive after {@code join()} (by looping forever)
     * or to terminate immediately.
     */
    private static class MockWorker extends Thread {
        /** If true the thread will keep running forever, otherwise it terminates quickly. */
        private final boolean stayAliveAfterJoin;
        /** Records whether {@code interrupt()} has been invoked. */
        volatile boolean interrupted = false;

        MockWorker(boolean stayAliveAfterJoin) {
            this.stayAliveAfterJoin = stayAliveAfterJoin;
        }

        @Override
        public void interrupt() {
            interrupted = true;
            super.interrupt();
        }

        @Override
        public void run() {
            if (stayAliveAfterJoin) {
                // Loop forever, ignoring interruption, to stay alive after join().
                while (true) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ignored) {
                        // deliberately ignore to keep the thread alive
                    }
                }
            } else {
                // Terminate immediately – nothing to do.
            }
        }
    }
}
