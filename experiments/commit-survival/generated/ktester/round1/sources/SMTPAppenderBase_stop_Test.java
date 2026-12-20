package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.mail.Session;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
// use java.time.Duration for JUnit timeout utilities
import java.time.Duration;

class SMTPAppenderBase_stop_Test {

    /**
     * A minimal concrete implementation of the abstract SMTPAppenderBase.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // --------------------------------------------------------------------
        // Implement abstract members with no‑op behaviour – they are not needed for
        // the stop() test.
        // --------------------------------------------------------------------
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

        /**
         * Helper to force the appender into the *started* state without invoking
         * the full start() logic (which would require a fully configured layout,
         * SMTP host, etc.).
         */
        void forceStarted() {
            this.started = true;
        }
    }

    @Test
    void stopSetsStartedToFalse() {
        // GIVEN a started SMTPAppenderBase instance
        TestSMTPAppender appender = new TestSMTPAppender();
        // manually mark as started
        appender.forceStarted();
        assertTrue(appender.isStarted(), "Appender should be started before stop()");
        // WHEN stop() is invoked
        appender.stop();
        // THEN the started flag must be cleared
        assertFalse(appender.isStarted(), "Appender should not be started after stop()");
    }

    @Test
    void stopIsIdempotent() {
        // GIVEN a started appender
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.forceStarted();
        assertTrue(appender.isStarted());
        // WHEN stop() is called twice
        appender.stop();
        // second call should have no adverse effect
        appender.stop();
        // THEN the appender remains not started
        assertFalse(appender.isStarted());
    }

    @Test
    void stopOnNeverStartedAppenderDoesNothing() {
        // never started
        TestSMTPAppender appender = new TestSMTPAppender();
        assertFalse(appender.isStarted(), "pre‑condition: appender must be not started");
        // should not throw any exception
        assertDoesNotThrow(appender::stop, "stop() on a never‑started appender must not throw");
        assertFalse(appender.isStarted(), "started flag must stay false");
    }

    @Test
    void startStopStartSequence() {
        TestSMTPAppender appender = new TestSMTPAppender();
        // first start
        appender.start();
        assertTrue(appender.isStarted(), "after first start()");
        // stop
        appender.stop();
        assertFalse(appender.isStarted(), "after stop()");
        // second start
        appender.start();
        assertTrue(appender.isStarted(), "after second start()");
    }

    @Test
    void repeatedStopsWithoutStartRemainStopped() {
        // never started
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.stop();
        appender.stop();
        appender.stop();
        assertFalse(appender.isStarted(), "appender stays stopped after many stop() calls");
    }

    @Test
    void asynchronousSendingFlagIsUnchangedByStop() {
        TestSMTPAppender appender = new TestSMTPAppender();
        // change default
        appender.setAsynchronousSending(false);
        appender.stop();
        assertFalse(appender.isAsynchronousSending(), "asynchronousSending flag must retain its value after stop()");
    }

    @Test
    void sessionReferenceIsUnchangedByStop() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        // use Mockito.mock
        Session mockSession = Mockito.mock(Session.class);
        // Session field is protected; set via reflection.
        Field sessionField = SMTPAppenderBase.class.getDeclaredField("session");
        sessionField.setAccessible(true);
        sessionField.set(appender, mockSession);
        appender.stop();
        Object after = sessionField.get(appender);
        assertSame(mockSession, after, "session reference must be unchanged after stop()");
    }

    @ParameterizedTest(name = "property {0} retains its value after stop()")
    @ValueSource(strings = { "username", "password", "smtpHost", "smtpPort", "localhost" })
    void configurationPropertiesUnchangedAfterStop(String property) throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        // Set each property via its public setter
        switch(property) {
            case "username" ->
                appender.setUsername("user123");
            case "password" ->
                appender.setPassword("secret");
            case "smtpHost" ->
                appender.setSMTPHost("mail.example.com");
            case "smtpPort" ->
                appender.setSMTPPort(2525);
            case "localhost" ->
                appender.setLocalhost("myhost");
        }
        // Capture the value before stop()
        Object before;
        switch(property) {
            case "username" ->
                before = appender.getUsername();
            case "password" ->
                before = appender.getPassword();
            case "smtpHost" ->
                before = appender.getSMTPHost();
            case "smtpPort" ->
                before = appender.getSMTPPort();
            case "localhost" ->
                before = appender.getLocalhost();
            default ->
                throw new IllegalArgumentException("unknown property");
        }
        appender.stop();
        // Verify the value after stop()
        Object after;
        switch(property) {
            case "username" ->
                after = appender.getUsername();
            case "password" ->
                after = appender.getPassword();
            case "smtpHost" ->
                after = appender.getSMTPHost();
            case "smtpPort" ->
                after = appender.getSMTPPort();
            case "localhost" ->
                after = appender.getLocalhost();
            default ->
                throw new IllegalArgumentException("unknown property");
        }
        assertEquals(before, after, property + " must retain its value after stop()");
    }

    @Test
    void concurrentStopCallsResultInSingleStoppedState() throws Exception {
        final int THREAD_COUNT = 10;
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.forceStarted();
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                try {
                    // make all threads start at the same time
                    startLatch.await();
                    // each thread invokes stop()
                    appender.stop();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all tasks to finish
        for (Future<?> f : futures) {
            f.get(2, TimeUnit.SECONDS);
        }
        executor.shutdownNow();
        assertFalse(appender.isStarted(), "after many concurrent stop() calls the appender must be stopped");
    }

    @Test
    void stopDoesNotDeadlockWhenAnotherThreadHoldsMonitor() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        // Thread that holds the monitor for a short period
        Thread holder = new Thread(() -> {
            synchronized (appender) {
                try {
                    // Hold the lock long enough for the main test thread to attempt stop()
                    Thread.sleep(200);
                } catch (InterruptedException ignored) {
                }
            }
        });
        holder.start();
        // Ensure the holder thread has entered the synchronized block
        Thread.sleep(50);
        // This call will block until the holder releases the monitor, but must not deadlock
        assertTimeoutPreemptively(Duration.ofSeconds(1), appender::stop, "stop() should acquire the monitor and return promptly without deadlock");
        holder.join();
        assertFalse(appender.isStarted(), "appender must be stopped after synchronized stop()");
    }

    @Test
    void stopRemainsIdempotentAfterMultipleInvocations() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.forceStarted();
        for (int i = 0; i < 5; i++) {
            appender.stop();
            assertFalse(appender.isStarted(), "started flag must stay false after stop #" + (i + 1));
        }
    }
}
