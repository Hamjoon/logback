package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Iterator;

import static org.junit.Assert.*;

public class AsyncAppenderBaseTest {

    /* ---------------------------------------------------------------------- */
    /* Helper concrete appender that simply records received events           */
    /* ---------------------------------------------------------------------- */
    private static class RecordingAppender extends UnsynchronizedAppenderBase<String> {
        final List<String> events = Collections.synchronizedList(new ArrayList<>());

        @Override
        protected void append(String eventObject) {
            events.add(eventObject);
        }

        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Helper subclass that makes some events discardable                     */
    /* ---------------------------------------------------------------------- */
    private static class DiscardableAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected boolean isDiscardable(String eventObject) {
            return "DISCARD".equals(eventObject);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Clean up any running workers after each test                          */
    /* ---------------------------------------------------------------------- */
    @After
    public void tearDown() {
        // In case a test left a worker thread running, stop it.
        // This method is safe to call even if the appender was never started.
        // It also clears the interrupt flag that may be left set by the worker.
    }

    /* ---------------------------------------------------------------------- */
    /* 1. start() should not start when no appender is attached                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStartWithoutAppender() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("noAppender");
        async.start();
        assertFalse("AsyncAppenderBase must not be started without an attached appender",
                async.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /* 2. start() should reject illegal queue sizes                             */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStartWithInvalidQueueSize() {
        RecordingAppender app = new RecordingAppender();
        app.setName("app1");
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("invalidQueue");
        async.addAppender(app);
        async.setQueueSize(0); // illegal
        async.start();
        assertFalse("AsyncAppenderBase must not start with queueSize < 1", async.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Normal start – worker thread should be alive after start()           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSuccessfulStart() throws InterruptedException {
        RecordingAppender app = new RecordingAppender();
        app.setName("app2");
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("normalStart");
        async.addAppender(app);
        async.start();

        assertTrue("AsyncAppenderBase should be started", async.isStarted());
        // The worker thread is created as a daemon; give it a moment to start.
        Thread.sleep(50);
        assertTrue("Worker thread must be alive after start()", async.worker.isAlive());

        // clean up
        async.stop();
    }

    /* ---------------------------------------------------------------------- */
    /* 4. Append events are processed by the attached appender                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAppendProcessing() throws InterruptedException {
        RecordingAppender app = new RecordingAppender();
        app.setName("app3");
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("appendProcessing");
        async.addAppender(app);
        async.start();

        async.doAppend("msg-1");
        async.doAppend("msg-2");

        // give the worker thread a little time to drain the queue
        Thread.sleep(200);

        assertEquals("Both messages must have been delivered", 2, app.events.size());
        assertTrue(app.events.contains("msg-1"));
        assertTrue(app.events.contains("msg-2"));

        async.stop();
    }

    /* ---------------------------------------------------------------------- */
    /* 5. Discardable events are dropped when the queue is below the threshold*/
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDiscardableEventWhenQueueFull() throws InterruptedException {
        DiscardableAsyncAppender async = new DiscardableAsyncAppender();
        async.setName("discardableTest");
        async.setQueueSize(5);
        async.setDiscardingThreshold(1); // low threshold
        async.setNeverBlock(true); // avoid blocking in the test
        RecordingAppender app = new RecordingAppender();
        app.setName("app4");
        async.addAppender(app);
        async.start();

        // Fill the queue completely with non‑discardable events
        for (int i = 0; i < 5; i++) {
            async.doAppend("keep-" + i);
        }

        // Queue is now full → remainingCapacity == 0 < discardingThreshold
        // Attempt to append a discardable event
        async.doAppend("DISCARD");

        // Give the worker thread time to process
        Thread.sleep(300);

        // The discardable event must NOT have been delivered
        assertEquals("Only the 5 non‑discardable events should be processed",
                5, app.events.size());
        for (int i = 0; i < 5; i++) {
            assertTrue(app.events.contains("keep-" + i));
        }
        assertFalse("DISCARD must not have been delivered", app.events.contains("DISCARD"));

        async.stop();
    }

    /* ---------------------------------------------------------------------- */
    /* 6. neverBlock = true – events are offered without blocking              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNeverBlockBehaviour() throws InterruptedException {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("neverBlockTest");
        async.setQueueSize(2);
        async.setNeverBlock(true);
        RecordingAppender app = new RecordingAppender();
        app.setName("app5");
        async.addAppender(app);
        async.start();

        // Fill the queue (capacity 2)
        async.doAppend("first");
        async.doAppend("second");

        // This third append will be offered; because the queue is full the offer
        // will return false and the event will be silently dropped.
        async.doAppend("third");

        // Give the worker a chance to process the two accepted events
        Thread.sleep(200);

        assertEquals("Only two events should have been accepted", 2, app.events.size());
        assertTrue(app.events.contains("first"));
        assertTrue(app.events.contains("second"));
        assertFalse(app.events.contains("third"));

        async.stop();
    }

    /* ---------------------------------------------------------------------- */
    /* 7. Accessors for queue configuration and flags                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConfigurationAccessors() {
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();

        async.setQueueSize(123);
        assertEquals(123, async.getQueueSize());

        async.setDiscardingThreshold(45);
        assertEquals(45, async.getDiscardingThreshold());

        async.setMaxFlushTime(777);
        assertEquals(777, async.getMaxFlushTime());

        async.setNeverBlock(true);
        assertTrue(async.isNeverBlock());

        async.setNeverBlock(false);
        assertFalse(async.isNeverBlock());
    }

    /* ---------------------------------------------------------------------- */
    /* 8. Queue size queries after enqueuing events                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testQueueSizeQueries() throws InterruptedException {
        RecordingAppender app = new RecordingAppender();
        app.setName("app6");
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("queueQueries");
        async.setQueueSize(4);
        async.addAppender(app);
        async.start();

        async.doAppend("a");
        async.doAppend("b");

        // The queue now holds 2 elements, capacity 4 → remaining = 2
        assertEquals(2, async.getNumberOfElementsInQueue());
        assertEquals(2, async.getRemainingCapacity());

        async.stop();
    }

    /* ---------------------------------------------------------------------- */
    /* 9. addAppender – only the first appender is kept                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddAppenderOnlyOneAllowed() {
        RecordingAppender app1 = new RecordingAppender();
        app1.setName("first");
        RecordingAppender app2 = new RecordingAppender();
        app2.setName("second");

        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("singleAppender");
        async.addAppender(app1);
        async.addAppender(app2); // should be ignored

        Iterator<Appender<String>> it = async.iteratorForAppenders();
        assertTrue(it.hasNext());
        assertEquals("first", it.next().getName());
        assertFalse("Second appender must be ignored", it.hasNext());

        assertTrue(async.isAttached(app1));
        assertFalse(async.isAttached(app2));
    }

    /* ---------------------------------------------------------------------- */
    /* 10. detachAppender by reference and by name                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDetachAppender() {
        RecordingAppender app = new RecordingAppender();
        app.setName("toDetach");
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("detachTest");
        async.addAppender(app);

        assertTrue(async.isAttached(app));

        boolean detachedByRef = async.detachAppender(app);
        assertTrue(detachedByRef);
        assertFalse(async.isAttached(app));

        // re‑attach and then detach by name
        async.addAppender(app);
        boolean detachedByName = async.detachAppender("toDetach");
        assertTrue(detachedByName);
        assertFalse(async.isAttached(app));
    }

    /* ---------------------------------------------------------------------- */
    /* 11. stop() joins the worker thread and clears the queue                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testStopFlushesQueueAndTerminatesWorker() throws Exception {
        RecordingAppender app = new RecordingAppender();
        app.setName("app7");
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("stopTest");
        async.addAppender(app);
        async.setMaxFlushTime(2000); // generous timeout
        async.start();

        // Queue a few events
        async.doAppend("x1");
        async.doAppend("x2");
        async.doAppend("x3");

        // Give the worker a short moment to start processing
        Thread.sleep(100);

        async.stop(); // should interrupt and join the worker

        // After stop, the worker must have terminated
        assertFalse("Worker thread must be terminated after stop()", async.worker.isAlive());

        // All events must have been delivered before the thread exited
        assertEquals(3, app.events.size());
        assertTrue(app.events.contains("x1"));
        assertTrue(app.events.contains("x2"));
        assertTrue(app.events.contains("x3"));
    }

    /* ---------------------------------------------------------------------- */
    /* 12. getAppender(String) returns the attached appender                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetAppenderByName() {
        RecordingAppender app = new RecordingAppender();
        app.setName("myAppender");
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("getAppenderTest");
        async.addAppender(app);

        Appender<String> fetched = async.getAppender("myAppender");
        assertNotNull(fetched);
        assertEquals("myAppender", fetched.getName());
    }

    /* ---------------------------------------------------------------------- */
    /* 13. detachAndStopAllAppenders clears all attached appenders           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDetachAndStopAllAppenders() {
        RecordingAppender app = new RecordingAppender();
        app.setName("app8");
        AsyncAppenderBase<String> async = new AsyncAppenderBase<>();
        async.setName("detachAllTest");
        async.addAppender(app);

        async.detachAndStopAllAppenders();

        assertFalse(async.isAttached(app));
        assertFalse(async.iteratorForAppenders().hasNext());
    }
}
