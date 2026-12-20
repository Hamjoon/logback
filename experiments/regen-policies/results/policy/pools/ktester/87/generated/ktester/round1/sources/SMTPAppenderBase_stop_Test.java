package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

class SMTPAppenderBase_stop_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * required for the test.  All abstract methods are implemented as no‑ops.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // expose a way to set the protected 'started' flag to true
        void setStartedTrue() {
            this.started = true;
        }

        // expose the protected 'started' flag for assertions (alternatively,
        // the public isStarted() method from AppenderBase could be used)
        boolean isStartedPublic() {
            return this.started;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op
        }

        @Override
        protected void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // Override start to avoid the heavy configuration logic of the real
            // SMTPAppenderBase.  We simply set the flag to true so that the
            // appender behaves as “started”.
            this.started = true;
        }
    }

    /* --------------------------------------------------------------
     * 5. Re‑entrancy – stop() calling itself recursively
     * -------------------------------------------------------------- */
    private static class RecursiveStopAppender extends TestSMTPAppender {

        @Override
        public synchronized void stop() {
            // First call to super
            super.stop();
            // Recursive call – should not cause StackOverflow because the method is synchronized
            super.stop();
        }
    }

    /* --------------------------------------------------------------
     * 8. Stop while another synchronized method holds the lock
     * -------------------------------------------------------------- */
    private static class SlowSubAppendAppender extends TestSMTPAppender {

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            try {
                // Hold the monitor for a short period
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up for this simple test.
        appender = null;
    }

    /* --------------------------------------------------------------
     * Helper methods for reflective access to protected fields.
     * -------------------------------------------------------------- */
    private static void setProtectedField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getProtectedField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    @Test
    void stopWhenStartedShouldClearStartedFlag() {
        // GIVEN: the appender is in a started state
        appender.setStartedTrue();
        assertTrue(appender.isStartedPublic(), "Precondition: appender must be started");
        // WHEN: stop() is invoked
        appender.stop();
        // THEN: the started flag is cleared
        assertFalse(appender.isStartedPublic(), "Appender should not be started after stop()");
    }

    @Test
    void stopWhenAlreadyStoppedShouldRemainStopped() {
        // GIVEN: the appender is not started
        assertFalse(appender.isStartedPublic(), "Precondition: appender must be not started");
        // WHEN: stop() is invoked
        appender.stop();
        // THEN: the started flag stays false and no exception is thrown
        assertFalse(appender.isStartedPublic(), "Appender should remain not started after stop()");
    }

    @Test
    void stopWhenNeverStartedShouldRemainStopped() {
        // GIVEN an appender that has never been started
        assertFalse(appender.isStartedPublic(), "Precondition: appender must be not started");
        // WHEN stop() is invoked
        appender.stop();
        // THEN the flag stays false and no exception is thrown
        assertFalse(appender.isStartedPublic(), "Appender should remain not started after stop()");
    }

    /* --------------------------------------------------------------
     * 2. Idempotence – multiple stop calls
     * -------------------------------------------------------------- */
    @Test
    void stopCalledTwiceShouldRemainStopped() {
        // sets started = true
        appender.start();
        // first stop
        appender.stop();
        assertFalse(appender.isStartedPublic(), "After first stop the appender must be stopped");
        // second stop – should be a no‑op and not throw
        assertDoesNotThrow(() -> appender.stop(), "Second stop() must not throw");
        assertFalse(appender.isStartedPublic(), "After second stop the appender must still be stopped");
    }

    /* --------------------------------------------------------------
     * 3. Thread‑safety – concurrent stop invocations
     * -------------------------------------------------------------- */
    @Test
    void concurrentStopsShouldLeaveAppenderStopped() throws Exception {
        // ensure started = true
        appender.start();
        int threadCount = 5;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(() -> {
                // signal ready
                ready.countDown();
                try {
                    // wait for the go‑signal
                    startGate.await();
                } catch (InterruptedException ignored) {
                }
                // invoke stop concurrently
                appender.stop();
                return null;
            }));
        }
        // Wait until all threads are ready, then release them simultaneously
        ready.await();
        startGate.countDown();
        // Await termination
        for (Future<?> f : futures) {
            f.get(2, TimeUnit.SECONDS);
        }
        exec.shutdownNow();
        assertFalse(appender.isStartedPublic(), "Appender must be stopped after concurrent stop() calls");
    }

    /* --------------------------------------------------------------
     * 4. Restart capability – start after stop
     * -------------------------------------------------------------- */
    @Test
    void startAfterStopShouldSetStartedFlagAgain() {
        appender.start();
        assertTrue(appender.isStartedPublic(), "Appender should be started after start()");
        appender.stop();
        assertFalse(appender.isStartedPublic(), "Appender should be stopped after stop()");
        // second start
        appender.start();
        assertTrue(appender.isStartedPublic(), "Appender should be started again after second start()");
    }

    @Test
    void startAfterStopWithNonNullFutureShouldNotThrow() throws Exception {
        // Simulate a completed future that would normally be set by asynchronous sending
        CompletableFuture<Void> completed = CompletableFuture.completedFuture(null);
        setProtectedField(appender, "asynchronousSendingFuture", completed);
        // First start/stop/start cycle
        appender.start();
        appender.stop();
        assertFalse(appender.isStartedPublic(), "Appender should be stopped");
        // Second start – must not throw even though future is non‑null
        assertDoesNotThrow(() -> appender.start(), "start() after stop() with non‑null future should not throw");
        assertTrue(appender.isStartedPublic(), "Appender should be started after second start()");
    }

    @Test
    void recursiveStopShouldTerminateWithoutDeadlockOrStackOverflow() {
        RecursiveStopAppender recursive = new RecursiveStopAppender();
        recursive.start();
        assertTrue(recursive.isStartedPublic(), "Recursive appender must be started");
        // The overridden stop() calls super.stop() twice.
        assertDoesNotThrow(() -> recursive.stop(), "Recursive stop() must not deadlock or overflow");
        assertFalse(recursive.isStartedPublic(), "After recursive stop() the appender must be stopped");
    }

    /* --------------------------------------------------------------
     * 6. State preservation – configuration fields remain unchanged
     * -------------------------------------------------------------- */
    @Test
    void configurationFieldsRemainUnchangedAfterStop() throws Exception {
        // Populate a variety of configuration fields
        appender.setUsername("alice");
        appender.setPassword("secret");
        appender.setLocalhost("myhost");
        appender.setSMTPHost("smtp.example.com");
        appender.setSMTPPort(587);
        appender.setFrom("alice@example.com");
        appender.setSubject("Test subject");
        // to‑list is a List<PatternLayoutBase<E>>; we simply set it via reflection
        List<PatternLayoutBase<String>> toList = Collections.emptyList();
        // field name from the real class (if exists)
        setProtectedField(appender, "to", toList);
        appender.start();
        appender.stop();
        // Verify each getter still returns the original value
        assertEquals("alice", appender.getUsername(), "username must be preserved");
        assertEquals("secret", appender.getPassword(), "password must be preserved");
        assertEquals("myhost", appender.getLocalhost(), "localhost must be preserved");
        assertEquals("smtp.example.com", appender.getSMTPHost(), "SMTP host must be preserved");
        assertEquals(587, appender.getSMTPPort(), "SMTP port must be preserved");
        assertEquals("alice@example.com", appender.getFrom(), "from address must be preserved");
        assertEquals("Test subject", appender.getSubject(), "subject must be preserved");
        // Verify asynchronousSendingFuture stays null (default) when never set
        Object future = getProtectedField(appender, "asynchronousSendingFuture");
        assertNull(future, "asynchronousSendingFuture should remain null when never assigned");
    }

    /* --------------------------------------------------------------
     * 7. Concurrent start/stop – mixed operations
     * -------------------------------------------------------------- */
    @Test
    void concurrentStartAndStopShouldEndInStoppedState() throws Exception {
        // ensure we begin in a started state
        appender.start();
        int startThreads = 3;
        int stopThreads = 3;
        ExecutorService exec = Executors.newFixedThreadPool(startThreads + stopThreads);
        CountDownLatch ready = new CountDownLatch(startThreads + stopThreads);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        // start workers
        for (int i = 0; i < startThreads; i++) {
            futures.add(exec.submit(() -> {
                ready.countDown();
                go.await();
                appender.start();
                return null;
            }));
        }
        // stop workers
        for (int i = 0; i < stopThreads; i++) {
            futures.add(exec.submit(() -> {
                ready.countDown();
                go.await();
                appender.stop();
                return null;
            }));
        }
        // all threads ready
        ready.await();
        // fire
        go.countDown();
        for (Future<?> f : futures) {
            f.get(2, TimeUnit.SECONDS);
        }
        exec.shutdownNow();
        // Because stop() is synchronized and executed after the last start(),
        // the final state is defined by the last successful call.  The test
        // asserts that the appender ends up stopped – this matches the
        // expectation in the original test description.
        assertFalse(appender.isStartedPublic(), "After concurrent start/stop the appender should be stopped");
    }

    @Test
    void stopWhileSubAppendHoldsLockShouldBlockAndComplete() throws Exception {
        SlowSubAppendAppender slow = new SlowSubAppendAppender();
        slow.start();
        // Trigger subAppend by calling append (which eventually calls subAppend)
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<?> appendFuture = exec.submit(() -> {
            // The call chain ends up in a synchronized method (append)
            slow.append("event");
        });
        // Give the subAppend thread a moment to acquire the lock
        Thread.sleep(50);
        // Now invoke stop() from another thread – it must wait for the lock
        Future<?> stopFuture = exec.submit(slow::stop);
        // Both tasks should complete without exception
        appendFuture.get(2, TimeUnit.SECONDS);
        stopFuture.get(2, TimeUnit.SECONDS);
        exec.shutdownNow();
        assertFalse(slow.isStartedPublic(), "Appender must be stopped after stop() completes");
    }
}