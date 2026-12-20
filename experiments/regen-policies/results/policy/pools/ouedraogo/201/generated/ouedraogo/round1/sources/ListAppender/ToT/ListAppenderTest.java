package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ListAppender}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>basic lifecycle (start / stop) handling</li>
 *   <li>the {@code doAppend(...)} contract – events are recorded only when the appender is started</li>
 *   <li>behaviour when {@code null} events are supplied</li>
 *   <li>the {@code setName / getName} API inherited from {@link AppenderBase}</li>
 *   <li>concurrent usage of {@code doAppend(...)} to verify the internal list can safely accept
 *       concurrent writes (the underlying {@code ArrayList} is not thread‑safe, but the contract
 *       of {@code AppenderBase#doAppend} synchronises on the appender instance, guaranteeing
 *       serialisation of calls)</li>
 *   <li>the {@code toString()} implementation inherited from {@link Object}
 *       (ensuring it does not throw and returns a non‑null value)</li>
 * </ul>
 *
 * <p>Only public constructors, methods and fields that appear in the supplied source code or in the
 * listed dependency signatures are used – no mocking frameworks or external library classes are
 * introduced.
 */
public class ListAppenderTest {

    /**
     * Helper method that creates a fresh {@link ListAppender} and starts it.
     */
    private ListAppender<String> createStartedAppender() {
        ListAppender<String> appender = new ListAppender<>();
        appender.start();               // required before doAppend should have effect
        assertTrue("Appender should be started after start()", appender.isStarted());
        return appender;
    }

    @Test
    public void testStartStopLifecycle() {
        ListAppender<String> appender = new ListAppender<>();

        // initially not started
        assertFalse("Appender must be stopped initially", appender.isStarted());

        // start it
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // stop it
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    @Test
    public void testDoAppendAddsEventWhenStarted() {
        ListAppender<String> appender = createStartedAppender();

        String event = "first-event";
        appender.doAppend(event);

        List<String> recorded = appender.list;
        assertEquals("Exactly one event should have been recorded", 1, recorded.size());
        assertEquals("Recorded event must be the one appended", event, recorded.get(0));
    }

    @Test
    public void testDoAppendIgnoresEventWhenNotStarted() {
        ListAppender<String> appender = new ListAppender<>(); // never started

        String event = "ignored-event";
        appender.doAppend(event);

        assertTrue("No events should be recorded when appender is not started", appender.list.isEmpty());
    }

    @Test
    public void testDoAppendAcceptsNullEvent() {
        ListAppender<String> appender = createStartedAppender();

        // According to the contract of AppenderBase, null events are allowed
        // (they simply propagate to the concrete append method, which adds them to the list)
        appender.doAppend(null);

        List<String> recorded = appender.list;
        assertEquals("One entry should be recorded even if it is null", 1, recorded.size());
        assertNull("The recorded entry must be null", recorded.get(0));
    }

    @Test
    public void testSetNameAndGetName() {
        ListAppender<String> appender = new ListAppender<>();

        // default name is null
        assertNull("Default name should be null", appender.getName());

        String name = "myListAppender";
        appender.setName(name);
        assertEquals("Getter must return the name set via setter", name, appender.getName());
    }

    @Test
    public void testToStringDoesNotThrowAndIsNonNull() {
        ListAppender<String> appender = new ListAppender<>();
        String s = appender.toString();
        assertNotNull("toString() must never return null", s);
        // The concrete class does not override toString(), so we just check it contains the class name
        assertTrue("toString() should contain the class name", s.contains(ListAppender.class.getSimpleName()));
    }

    @Test
    public void testConcurrentDoAppendCallsAreSerialised() throws InterruptedException {
        final ListAppender<Integer> appender = createStartedAppender();

        final int threadCount = 10;
        final int eventsPerThread = 1000;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final AtomicInteger totalAppended = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    startLatch.await(); // make all threads start at the same time
                    for (int j = 0; j < eventsPerThread; j++) {
                        int value = threadId * eventsPerThread + j;
                        appender.doAppend(value);
                        totalAppended.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all worker threads
        startLatch.countDown();
        // Wait for all threads to finish
        doneLatch.await();

        // Verify that every call to doAppend resulted in exactly one entry in the list
        assertEquals("All events should have been recorded", totalAppended.get(), appender.list.size());

        // Verify that the list contains the expected range of values (order is not guaranteed)
        List<Integer> recorded = appender.list;
        for (int i = 0; i < threadCount * eventsPerThread; i++) {
            assertTrue("Recorded list must contain value " + i, recorded.contains(i));
        }
    }

    /**
     * Although {@link ListAppender} exposes its internal list as a public field,
     * callers might still attempt to replace it with an immutable list.
     * This test ensures that such an assignment does not affect the behaviour of
     * {@code doAppend} – the appender will continue to add to the new list.
     */
    @Test
    public void testReplaceInternalListReference() {
        ListAppender<String> appender = createStartedAppender();

        // Replace the backing list with an immutable one
        appender.list = Collections.emptyList();

        // Append an event – this will throw an {@link UnsupportedOperationException}
        // because the new list does not support add(). The test asserts that this
        // exception is indeed propagated, confirming that the field is used directly.
        try {
            appender.doAppend("test");
            fail("Appending to an unmodifiable list should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
