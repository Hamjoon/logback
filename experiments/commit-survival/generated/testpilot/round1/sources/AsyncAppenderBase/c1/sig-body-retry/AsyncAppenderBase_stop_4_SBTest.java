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
            // the base class already creates a non‑null AppenderAttachableImpl,
            // so no extra initialisation is required here
        }

        /* --------------------------------------------------------------------
         *  Helper methods to manipulate protected fields of the base class
         * -------------------------------------------------------------------- */

        void setWorker(AsyncAppenderBase<E>.Worker w) {
            this.worker = w;
        }

        void setMaxFlushTime(int ms) {
            this.maxFlushTime = ms;
        }

        void setBlockingQueue(BlockingQueue<E> q) {
            this.blockingQueue = q;
        }

        /* --------------------------------------------------------------------
         *  Capture status messages – the methods in ContextAware are public,
         *  therefore the overrides must also be public.
         * -------------------------------------------------------------------- */
        @Override
        public void addInfo(String msg) {
            infos.add(msg);
            super.addInfo(msg);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
            super.addWarn(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg);
            super.addError(msg, ex);
        }

        /* --------------------------------------------------------------------
         *  Getters for assertions
         * -------------------------------------------------------------------- */
        List<String> getInfos()   { return infos; }
        List<String> getWarns()   { return warns; }
        List<String> getErrors()  { return errors; }

        /* --------------------------------------------------------------------
         *  Minimal implementation of the abstract method
         * -------------------------------------------------------------------- */
        @Override
        protected void append(E eventObject) {
            // no‑op – the test does not need real appending
        }

        /* --------------------------------------------------------------------
         *  Custom Worker implementations used by the test cases
         * -------------------------------------------------------------------- */
        class FastWorker extends AsyncAppenderBase<E>.Worker {
            FastWorker() { super(); }
            @Override
            public void run() {
                // terminates immediately – simulates a fast‑stopping worker
            }
        }

        class SlowWorker extends AsyncAppenderBase<E>.Worker {
            volatile boolean customInterrupted = false;

            SlowWorker() { super(); }

            @Override
            public void interrupt() {
                customInterrupted = true;          // remember that we were asked to stop
                // deliberately do NOT call super.interrupt()
            }

            @Override
            public void run() {
                // stay alive forever (or until the test forcibly kills it)
                while (true) {
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException ignored) {
                        // swallow interruption so the thread never exits
                    }
                }
            }

            boolean wasCustomInterrupted() {
                return customInterrupted;
            }
        }
    }

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a context (required by InterruptUtil)
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();

        // --------------------------------------------------------------------
        // 2. Access the protected "started" flag of AppenderBase
        // --------------------------------------------------------------------
        Field startedField = AsyncAppenderBase.class
                .getSuperclass()               // AppenderBase
                .getDeclaredField("started");
        startedField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. First scenario – worker terminates quickly, expect an INFO message.
        // --------------------------------------------------------------------
        TestAsyncAppender<Object> fastAppender = new TestAsyncAppender<>();
        fastAppender.setContext(context);
        startedField.set(fastAppender, true);               // mark as started
        fastAppender.setMaxFlushTime(200);                  // generous timeout (int ms)
        fastAppender.setBlockingQueue(new LinkedBlockingQueue<>());

        // create and install a fast‑terminating worker
        TestAsyncAppender<Object>.FastWorker fastWorker = fastAppender.new FastWorker();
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
        slowAppender.setMaxFlushTime(50);                    // short timeout to force warning
        slowAppender.setBlockingQueue(new LinkedBlockingQueue<>());

        // create and start a slow worker that ignores interruption
        TestAsyncAppender<Object>.SlowWorker slowWorker = slowAppender.new SlowWorker();
        slowWorker.start();                                 // make sure the thread is alive before stop()
        slowAppender.setWorker(slowWorker);

        // invoke stop()
        slowAppender.stop();

        // assertions for the slow case
        assertTrue("Slow worker's custom interrupt flag should be true",
                slowWorker.wasCustomInterrupted());
        assertThat(slowAppender.getWarns(),
                Matchers.hasItem(Matchers.containsString("Max queue flush timeout")));

        // clean up the runaway thread (deprecated but acceptable in a test environment)
        slowWorker.stop();
    }
}
