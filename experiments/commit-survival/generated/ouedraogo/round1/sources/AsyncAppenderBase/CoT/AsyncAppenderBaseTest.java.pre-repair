package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AsyncAppenderBaseTest {

    /** -----------------------------------------------------------------------
     *  Helper concrete Appender that records appended events into a list.
     *  -------------------------------------------------------------------- **/
    private static class ListAppender implements Appender<String> {
        private final String name;
        final List<String> received = new ArrayList<>();

        ListAppender(String name) {
            this.name = name;
        }

        @Override public String getName() { return name; }

        @Override public void doAppend(String event) {
            received.add(event);
        }

        @Override public void setName(String name) { /* no‑op for test */ }

        @Override public void start() { /* no‑op for test */ }

        @Override public void stop() { /* no‑op for test */ }

        @Override public boolean isStarted() { return true; }

        // FilterAttachable methods – not needed for these tests
        @Override public void addFilter(Filter<String> newFilter) { }
        @Override public void clearAllFilters() { }
        @Override public List<Filter<String>> getCopyOfAttachedFiltersList() { return null; }
        @Override public FilterReply getFilterChainDecision(String event) { return null; }
    }

    /** -----------------------------------------------------------------------
     *  Sub‑class of AsyncAppenderBase that makes some events discardable.
     *  -------------------------------------------------------------------- **/
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected boolean isDiscardable(String eventObject) {
            // treat the literal "DISCARD" as discardable
            return "DISCARD".equals(eventObject);
        }
    }

    private TestAsyncAppender asyncAppender;
    private ListAppender listAppender;

    @Before
    public void setUp() {
        asyncAppender = new TestAsyncAppender();
        asyncAppender.setName("testAsync");
        listAppender = new ListAppender("list");
        asyncAppender.addAppender(listAppender);
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped after each test to avoid stray threads
        asyncAppender.stop();
    }

    /** -----------------------------------------------------------------------
     *  1. Public method extraction (documented in comments)
     *  -------------------------------------------------------------------- **/
    // public methods of AsyncAppenderBase<E>:
    //   void start()
    //   void stop()
    //   int getQueueSize()
    //   void setQueueSize(int)
    //   int getDiscardingThreshold()
    //   void setDiscardingThreshold(int)
    //   int getMaxFlushTime()
    //   void setMaxFlushTime(int)
    //   int getNumberOfElementsInQueue()
    //   void setNeverBlock(boolean)
    //   boolean isNeverBlock()
    //   int getRemainingCapacity()
    //   void addAppender(Appender<E>)
    //   Iterator<Appender<E>> iteratorForAppenders()
    //   Appender<E> getAppender(String)
    //   boolean isAttached(Appender<E>)
    //   void detachAndStopAllAppenders()
    //   boolean detachAppender(Appender<E>)
    //   boolean detachAppender(String)

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests
     *  -------------------------------------------------------------------- **/

    @Test
    public void testStartAndStopBasicLifecycle() throws Exception {
        asyncAppender.start();
        assertTrue("Appender should be started", asyncAppender.isStarted());
        assertNotNull("Blocking queue must be created", asyncAppender.getRemainingCapacity());

        // give the worker a moment to start
        TimeUnit.MILLISECONDS.sleep(50);
        asyncAppender.append("event1");
        asyncAppender.append("event2");

        // wait until worker processes the queued events
        TimeUnit.MILLISECONDS.sleep(200);
        assertEquals("Both events should be delivered to the attached appender",
                2, listAppender.received.size());

        asyncAppender.stop();
        assertFalse("Appender should be stopped", asyncAppender.isStarted());
        // after stop the worker thread must have terminated
        asyncAppender.worker.join(1000);
        assertFalse("Worker thread should have terminated", asyncAppender.worker.isAlive());
    }

    @Test
    public void testSetAndGetQueueSize() {
        asyncAppender.setQueueSize(512);
        assertEquals(512, asyncAppender.getQueueSize());
    }

    @Test
    public void testSetAndGetDiscardingThreshold() {
        asyncAppender.setDiscardingThreshold(10);
        assertEquals(10, asyncAppender.getDiscardingThreshold());
    }

    @Test
    public void testSetAndGetMaxFlushTime() {
        asyncAppender.setMaxFlushTime(2000);
        assertEquals(2000, asyncAppender.getMaxFlushTime());
    }

    @Test
    public void testNeverBlockFlag() throws Exception {
        asyncAppender.setQueueSize(2);
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();

        // Fill the queue completely
        asyncAppender.append("msg1");
        asyncAppender.append("msg2");
        // Queue is full – the next offer should be dropped because neverBlock=true
        asyncAppender.append("msg3");

        assertEquals(2, asyncAppender.getNumberOfElementsInQueue());
        // The third message should never appear in the attached appender
        TimeUnit.MILLISECONDS.sleep(200);
        assertEquals(2, listAppender.received.size());
        assertFalse(listAppender.received.contains("msg3"));
    }

    @Test
    public void testDiscardableEventBelowThreshold() throws Exception {
        // small queue to trigger discarding logic quickly
        asyncAppender.setQueueSize(5);
        asyncAppender.setDiscardingThreshold(2); // discard when <2 slots remaining
        asyncAppender.start();

        // Fill queue to make remaining capacity = 1 (< discardingThreshold)
        asyncAppender.append("a");
        asyncAppender.append("b");
        asyncAppender.append("c");
        asyncAppender.append("d"); // now remaining capacity = 1

        // This event is marked discardable – it should be ignored
        asyncAppender.append("DISCARD");

        // Non‑discardable event should still be queued
        asyncAppender.append("e");

        // Wait for processing
        TimeUnit.MILLISECONDS.sleep(300);
        // Expected delivered events: a,b,c,d,e (DISCARD dropped)
        assertEquals(5, listAppender.received.size());
        assertFalse(listAppender.received.contains("DISCARD"));
    }

    @Test
    public void testGetNumberOfElementsInQueue() throws Exception {
        asyncAppender.setQueueSize(3);
        asyncAppender.start();
        asyncAppender.append("one");
        asyncAppender.append("two");
        assertEquals(2, asyncAppender.getNumberOfElementsInQueue());
    }

    @Test
    public void testGetRemainingCapacity() throws Exception {
        asyncAppender.setQueueSize(4);
        asyncAppender.start();
        asyncAppender.append("x");
        asyncAppender.append("y");
        // Queue size 4 – 2 elements => remaining capacity 2
        assertEquals(2, asyncAppender.getRemainingCapacity());
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     *  -------------------------------------------------------------------- **/

    @Test
    public void testStartWithoutAppenderLogsErrorAndDoesNotStart() {
        AsyncAppenderBase<String> emptyAppender = new AsyncAppenderBase<String>() {};
        emptyAppender.setName("empty");
        // No appender attached
        emptyAppender.start();
        assertFalse("Appender should not start when no attached appenders", emptyAppender.isStarted());
    }

    @Test
    public void testStartWithInvalidQueueSizeDoesNotStart() {
        asyncAppender.setQueueSize(0); // illegal size
        asyncAppender.start();
        assertFalse("Appender should not start with queueSize < 1", asyncAppender.isStarted());
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        // Ensure the appender is not started
        assertFalse(asyncAppender.isStarted());
        // Calling stop should not throw or change state
        asyncAppender.stop();
        assertFalse(asyncAppender.isStarted());
    }

    @Test
    public void testAddAppenderOnlyOneAllowed() {
        ListAppender second = new ListAppender("second");
        asyncAppender.addAppender(second); // second attempt should be ignored
        Iterator<Appender<String>> it = asyncAppender.iteratorForAppenders();
        int count = 0;
        while (it.hasNext()) {
            it.next();
            count++;
        }
        assertEquals("Only one appender should be attached", 1, count);
    }

    @Test
    public void testDetachAppenderByInstanceAndByName() {
        asyncAppender.start();
        boolean detachedByInstance = asyncAppender.detachAppender(listAppender);
        assertTrue("Appender should be detached by instance", detachedByInstance);

        // Re‑attach to test name based detach
        asyncAppender.addAppender(listAppender);
        boolean detachedByName = asyncAppender.detachAppender(listAppender.getName());
        assertTrue("Appender should be detached by name", detachedByName);
    }

    @Test
    public void testIsAttachedReflectsCurrentState() {
        asyncAppender.start();
        assertTrue(asyncAppender.isAttached(listAppender));
        asyncAppender.detachAppender(listAppender);
        assertFalse(asyncAppender.isAttached(listAppender));
    }

    /** -----------------------------------------------------------------------
     *  4. Worker thread flush on stop (ensuring no deadlock)
     *  -------------------------------------------------------------------- **/
    @Test
    public void testStopFlushesRemainingEvents() throws Exception {
        // Create a slow appender that sleeps for a short time on each event
        class SlowAppender implements Appender<String> {
            private final String name = "slow";
            final List<String> received = new ArrayList<>();
            @Override public String getName() { return name; }
            @Override public void doAppend(String event) {
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
                received.add(event);
            }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void addFilter(Filter<String> newFilter) {}
            @Override public void clearAllFilters() {}
            @Override public List<Filter<String>> getCopyOfAttachedFiltersList() { return null; }
            @Override public FilterReply getFilterChainDecision(String event) { return null; }
        }

        SlowAppender slow = new SlowAppender();
        asyncAppender = new TestAsyncAppender();
        asyncAppender.setName("slowAsync");
        asyncAppender.addAppender(slow);
        asyncAppender.setQueueSize(3);
        asyncAppender.start();

        asyncAppender.append("msg1");
        asyncAppender.append("msg2");
        asyncAppender.append("msg3"); // queue now full

        // Stop should wait up to maxFlushTime (default 1000 ms) and then finish
        long start = System.currentTimeMillis();
        asyncAppender.stop();
        long duration = System.currentTimeMillis() - start;

        // The stop should have taken at least the time to process the three messages
        // (3 * 100 ms) but must finish within maxFlushTime + a small margin
        assertTrue("Stop should have taken at least 300 ms", duration >= 300);
        assertTrue("Stop should finish within reasonable time", duration < 1500);
        assertEquals(3, slow.received.size());
    }

    /** -----------------------------------------------------------------------
     *  5. getAppender and iteratorForAppenders basic checks
     *  -------------------------------------------------------------------- **/
    @Test
    public void testGetAppenderAndIterator() {
        asyncAppender.start();
        Appender<String> fetched = asyncAppender.getAppender(listAppender.getName());
        assertSame("Fetched appender should be the one previously added", listAppender, fetched);

        Iterator<Appender<String>> iterator = asyncAppender.iteratorForAppenders();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        assertSame("Iterator element should be the attached appender", listAppender, iterator.next());
    }

}
