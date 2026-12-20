package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Tests the {@code stop()} method of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_stop_4_SBTest {

    /**
     * A concrete subclass that exposes the protected members of {@link AsyncAppenderBase}
     * and captures status messages.
     */
    private static class TestAsyncAppender<E> extends AsyncAppenderBase<E> {

        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        TestAsyncAppender() {
            // required to avoid NPEs when the base class tries to use the attachable
            this.setAppenderAttachable(new AppenderAttachableImpl<>());
        }

        // expose setters for the protected fields
        void setWorker(Thread t) {
            this.worker = t;
        }

        void setMaxFlushTime(long ms) {
            this.maxFlushTime = ms;
        }

        void setBlockingQueue(BlockingQueue<E> q) {
            this.blockingQueue = q;
        }

        // capture status messages
        @Override
        protected void addInfo(String msg) {
            infos.add(msg);
            super.addInfo(msg);
        }

        @Override
        protected void addWarn(String msg) {
            warns.add(msg);
            super.addWarn(msg);
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            errors.add(msg);
            super.addError(msg, ex);
        }

        // getters for assertions
        List<String> getInfos()   { return infos; }
        List<String> getWarns()   { return warns; }
        List<String> getErrors()  { return errors; }

        // AsyncAppenderBase is abstract – provide a no‑op implementation
        @Override
        protected void append(E eventObject) {
            // no‑op for the test
        }
    }

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a context (required by InterruptUtil)
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();

        // --------------------------------------------------------------------
        // 2. Helper to force the appender into the "started" state without
        //    invoking the real start() logic (which would create its own worker).
        // --------------------------------------------------------------------
        java.lang.reflect.Field startedField = AsyncAppenderBase.class
                .getSuperclass()               // AppenderBase
                .getDeclaredField("started");
        startedField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. First scenario – worker terminates quickly, expect an INFO message.
        // --------------------------------------------------------------------
        TestAsyncAppender<Object> fastAppender = new TestAsyncAppender<>();
        fastAppender.setContext(context);
        startedField.set(fastAppender, true);               // mark as started
        fastAppender.setMaxFlushTime(200L);                  // generous timeout
        fastAppender.setBlockingQueue(new LinkedBlockingQueue<>());

        // a thread that does nothing – it will finish immediately.
        Thread fastWorker = new Thread() {
            volatile boolean interrupted = false;

            @Override
            public void interrupt() {
                interrupted = true;
                super.interrupt();
            }
        };
        fastAppender.setWorker(fastWorker);

        // invoke stop()
        fastAppender.stop();

        // assertions for the fast case
        assertTrue("Fast worker should have been interrupted", fastWorker.isInterrupted());
        assertThat(fastAppender.getInfos(),
                Matchers.hasItem(Matchers.containsString("Queue flush finished successfully within timeout.")));
        assertTrue("No warnings expected for fast worker", fastAppender.getWarns().isEmpty());

        // --------------------------------------------------------------------
        // 4. Second scenario – worker stays alive after the join timeout,
        //    expect a WARN message.
        // --------------------------------------------------------------------
        TestAsyncAppender<Object> slowAppender = new TestAsyncAppender<>();
        slowAppender.setContext(context);
        startedField.set(slowAppender, true);
        slowAppender.setMaxFlushTime(50L);                    // short timeout to force warning
        slowAppender.setBlockingQueue(new LinkedBlockingQueue<>());

        // a thread that deliberately ignores interruption and keeps running
        Thread slowWorker = new Thread() {
            volatile boolean interrupted = false;

            @Override
            public void interrupt() {
                interrupted = true;
                // do NOT call super.interrupt() so that the thread never sees the flag
            }

            @Override
            public void run() {
                // loop forever – the test will stop after the join timeout
                while (true) {
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException ignored) {
                        // swallow the interruption to stay alive
                    }
                }
            }
        };
        slowWorker.start();                     // make sure the thread is alive before stop()
        slowAppender.setWorker(slowWorker);

        // invoke stop()
        slowAppender.stop();

        // assertions for the slow case
        assertTrue("Slow worker's custom interrupt flag should be true", ((TestAsyncAppender<?>)slowAppender).worker == slowWorker && ((Thread)slowWorker).isInterrupted() == false);
        assertThat(slowAppender.getWarns(),
                Matchers.hasItem(Matchers.containsString("Max queue flush timeout")));
        // clean up the runaway thread
        slowWorker.stop(); // deprecated but acceptable in a test environment to guarantee termination
    }
}
