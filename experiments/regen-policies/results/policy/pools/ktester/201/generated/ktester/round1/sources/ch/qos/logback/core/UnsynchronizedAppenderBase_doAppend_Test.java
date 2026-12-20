import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_doAppend_Test {

    private TestAppender appender;

    /**
     * Variant whose {@code append} method calls {@code doAppend} again
     * (used to verify the re‑entrancy guard).
     */
    static class RecursiveAppender extends TestAppender {

        @Override
        protected void append(String eventObject) {
            // second call should be ignored by the guard
            this.doAppend(eventObject + "-recursive");
            received.add(eventObject);
        }
    }

    /**
     * Simple concrete implementation used for testing.
     */
    static class TestAppender extends UnsynchronizedAppenderBase<String> {

        // protected so subclasses can access it
        protected final List<String> received = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            // Normal behaviour: just store the event (null is allowed)
            received.add(eventObject);
        }

        /**
         * Variant that throws an exception when appending.
         */
        static class ThrowingAppender extends TestAppender {

            @Override
            protected void append(String eventObject) {
                throw new RuntimeException("forced failure");
            }
        }

        /**
         * Variant whose {@code append} method calls {@code doAppend} again
         * (used to verify the re‑entrancy guard).
         */
        static class RecursiveAppender extends TestAppender {

            @Override
            protected void append(String eventObject) {
                // second call should be ignored by the guard
                this.doAppend(eventObject + "-recursive");
                received.add(eventObject);
            }
        }

        /**
         * Variant that allows us to control the filter decision.
         */
        static class FilterControllingAppender extends TestAppender {

            private FilterReply forcedReply = FilterReply.NEUTRAL;

            private RuntimeException decisionException = null;

            void setForcedReply(FilterReply reply) {
                this.forcedReply = reply;
                this.decisionException = null;
            }

            void setDecisionException(RuntimeException ex) {
                this.decisionException = ex;
            }

            @Override
            public FilterReply getFilterChainDecision(String event) {
                if (decisionException != null) {
                    throw decisionException;
                }
                return forcedReply;
            }
        }

        List<String> getReceived() {
            return received;
        }
    }

    /**
     * Variant that throws an exception when appending.
     */
    static class ThrowingAppender extends TestAppender {

        @Override
        protected void append(String eventObject) {
            throw new RuntimeException("forced failure");
        }
    }

    /**
     * Variant whose {@code append} method calls {@code doAppend} again
     * (used to verify the re‑entrancy guard).
     */
//     static class RecursiveAppender extends TestAppender {

        @Override
        protected void append(String eventObject) {
            // second call should be ignored by the guard
            this.doAppend(eventObject + "-recursive");
            received.add(eventObject);
        }
    }

    /**
     * Variant that allows us to control the filter decision.
     */
    static class FilterControllingAppender extends TestAppender {

        private FilterReply forcedReply = FilterReply.NEUTRAL;

        private RuntimeException decisionException = null;

        void setForcedReply(FilterReply reply) {
            this.forcedReply = reply;
            this.decisionException = null;
        }

        void setDecisionException(RuntimeException ex) {
            this.decisionException = ex;
        }

        @Override
        public FilterReply getFilterChainDecision(String event) {
            if (decisionException != null) {
                throw decisionException;
            }
            return forcedReply;
        }
    }

    /**
     * Variant that throws an exception when appending.
     */
//     static class ThrowingAppender extends TestAppender {

        @Override
        protected void append(String eventObject) {
            throw new RuntimeException("forced failure");
        }
    }

    /**
     * Variant whose {@code append} method calls {@code doAppend} again
     * (used to verify the re‑entrancy guard).
     */
//     static class RecursiveAppender extends TestAppender {

        @Override
        protected void append(String eventObject) {
            // second call should be ignored by the guard
            this.doAppend(eventObject + "-recursive");
            received.add(eventObject);
        }
    }

    /**
     * Variant that allows us to control the filter decision.
     */
//     static class FilterControllingAppender extends TestAppender {

        private FilterReply forcedReply = FilterReply.NEUTRAL;

        private RuntimeException decisionException = null;

        void setForcedReply(FilterReply reply) {
            this.forcedReply = reply;
            this.decisionException = null;
        }

        void setDecisionException(RuntimeException ex) {
            this.decisionException = ex;
        }

        @Override
        public FilterReply getFilterChainDecision(String event) {
            if (decisionException != null) {
                throw decisionException;
            }
            return forcedReply;
        }
    }

    /**
     * Variant that allows us to control the filter decision.
     */
    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        appender.setName("testAppender");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Helper to read a private int field via reflection.
     */
    private int readIntField(Object target, String fieldName) throws Exception {
        Field f = UnsynchronizedAppenderBase.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(target);
    }

    /**
     * Helper to set the ThreadLocal guard to a specific value.
     */
    private void setGuard(TestAppender a, Boolean value) throws Exception {
        Field guardField = UnsynchronizedAppenderBase.class.getDeclaredField("guard");
        guardField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> guard = (ThreadLocal<Boolean>) guardField.get(a);
        guard.set(value);
    }

    @Test
    void doAppend_notStarted_doesNotAppend() {
        // GIVEN – appender has NOT been started
        Assertions.assertFalse(appender.isStarted());
        // WHEN
        appender.doAppend("msg");
        // THEN – nothing should be recorded
        Assertions.assertTrue(appender.getReceived().isEmpty(), "Appender should not forward events when not started");
    }

    @Test
    void doAppend_started_appendsEvent() {
        // GIVEN
        appender.start();
        Assertions.assertTrue(appender.isStarted());
        // WHEN
        appender.doAppend("msg");
        // THEN
        Assertions.assertEquals(List.of("msg"), appender.getReceived(), "Event should be delivered to the concrete append implementation");
    }

    @Test
    void doAppend_filterDenies_eventNotAppended() {
        // GIVEN – a filter that always denies
        Filter<String> denyFilter = new Filter<>() {

            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(denyFilter);
        appender.start();
        // WHEN
        appender.doAppend("msg");
        // THEN
        Assertions.assertTrue(appender.getReceived().isEmpty(), "Event should be dropped when filter chain returns DENY");
    }

    @Test
    void doAppend_reentrancyGuardPreventsRecursiveAppend() {
        // GIVEN – a recursive appender that calls doAppend from within append()
        TestAppender.RecursiveAppender recursiveAppender = new TestAppender.RecursiveAppender();
        recursiveAppender.setName("recursive");
        recursiveAppender.start();
        // WHEN – first call (the guard is set before the recursive call)
        recursiveAppender.doAppend("msg");
        // THEN – only the original event is recorded; the recursive call is ignored
        Assertions.assertEquals(List.of("msg"), recursiveAppender.getReceived(), "Recursive call should be ignored by the guard");
    }

    @Test
    void doAppend_appendThrowsException_isHandledGracefully() {
        // GIVEN – an appender whose append method throws
        TestAppender.ThrowingAppender throwingAppender = new TestAppender.ThrowingAppender();
        throwingAppender.setName("throwing");
        throwingAppender.start();
        // WHEN – invoke doAppend; exception must be caught internally
        Assertions.assertDoesNotThrow(() -> throwingAppender.doAppend("msg"), "Exceptions from append() must be caught inside doAppend");
        // THEN – no event should be recorded
        Assertions.assertTrue(throwingAppender.getReceived().isEmpty(), "No event should be stored when append() throws");
    }

//     @Test
//     void doAppend_notStarted_emitsWarnStatus_upToRepeatLimit() throws Exception {
//         // First four invocations – three warnings should be added, the fourth silent.
//         for (int i = 1; i <= 4; i++) {
//             appender.doAppend("msg" + i);
//             int repeat = readIntField(appender, "statusRepeatCount");
//             if (i <= UnsynchronizedAppenderBase.ALLOWED_REPEATS) {
//                 Assertions.assertEquals(i, repeat, "statusRepeatCount should increment while under repeat limit");
//             } else {
//                 Assertions.assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS + 1, repeat, "statusRepeatCount should stop incrementing after limit is reached");
//             }
//         }
//         // No events should have been recorded.
//         Assertions.assertTrue(appender.getReceived().isEmpty(), "Appender must not forward events when not started");
//     }

    @ParameterizedTest
    @EnumSource(value = FilterReply.class, names = { "ACCEPT", "NEUTRAL" })
    void doAppend_filterAcceptOrNeutral_appendsEvent(FilterReply reply) {
        TestAppender.FilterControllingAppender fa = new TestAppender.FilterControllingAppender();
        fa.setName("filterCtrl");
        fa.setForcedReply(reply);
        fa.start();
        fa.doAppend("payload");
        Assertions.assertEquals(List.of("payload"), fa.getReceived(), "Event should be appended when filter decision is " + reply);
    }

//     @Test
//     void doAppend_multipleAppendExceptions_incrementExceptionCountAndRespectLimit() throws Exception {
//         TestAppender.ThrowingAppender throwing = new TestAppender.ThrowingAppender();
//         throwing.setName("throwing");
//         throwing.start();
//         // invoke four times – the fourth should be silently ignored
//         for (int i = 1; i <= 4; i++) {
//             throwing.doAppend("boom" + i);
//             int excCount = readIntField(throwing, "exceptionCount");
//             if (i <= UnsynchronizedAppenderBase.ALLOWED_REPEATS) {
//                 Assertions.assertEquals(i, excCount, "exceptionCount should increase while under repeat limit");
//             } else {
//                 Assertions.assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS, excCount, "exceptionCount must stay at the repeat limit after it is reached");
//             }
//         }
//         Assertions.assertTrue(throwing.getReceived().isEmpty(), "No event should be recorded when append() always throws");
//     }

    @Test
    void doAppend_threadLocalGuardIsIsolatedBetweenThreads() throws Exception {
        TestAppender app = new TestAppender();
        app.setName("concurrent");
        app.start();
        Callable<Void> task = () -> {
            app.doAppend(Thread.currentThread().getName());
            return null;
        };
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<Void> f1 = exec.submit(task);
        Future<Void> f2 = exec.submit(task);
        f1.get();
        f2.get();
        exec.shutdownNow();
        // Two events – one per thread – order is nondeterministic
        List<String> received = app.getReceived();
        Assertions.assertEquals(2, received.size(), "Each thread should have been allowed to append once");
        Assertions.assertTrue(received.contains("pool-1-thread-1") || received.contains("pool-1-thread-2"));
    }

    @Test
    void doAppend_guardPreSetWhenNotStarted_noWarnAndGuardCleared() throws Exception {
        // Pre‑set guard to TRUE to simulate a re‑entrant call.
        setGuard(appender, Boolean.TRUE);
        // Appender is still not started.
        appender.doAppend("anyEvent");
        // Guard must be cleared (null) after the method returns.
        Field guardField = UnsynchronizedAppenderBase.class.getDeclaredField("guard");
        guardField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> guard = (ThreadLocal<Boolean>) guardField.get(appender);
        Assertions.assertNull(guard.get(), "Guard must be cleared even when the appender is not started");
        // No warning status should have been added.
        int statusCount = readIntField(appender, "statusRepeatCount");
        Assertions.assertEquals(0, statusCount, "No WarnStatus should be emitted when guard short‑circuits");
    }

//     @Test
//     void doAppend_filterDecisionThrowsException_isHandledAndCounts() throws Exception {
//         TestAppender.FilterControllingAppender fa = new TestAppender.FilterControllingAppender();
//         fa.setName("filterExc");
//         fa.setDecisionException(new RuntimeException("filter failure"));
//         fa.start();
//         // First three calls – error should be logged (exceptionCount increments)
//         for (int i = 1; i <= 3; i++) {
//             fa.doAppend("event" + i);
//             int exc = readIntField(fa, "exceptionCount");
//             Assertions.assertEquals(i, exc, "exceptionCount should increase while under limit");
//         }
//         // Fourth call – exceptionCount already at limit, no further error logged
//         fa.doAppend("event4");
//         int excAfter = readIntField(fa, "exceptionCount");
//         Assertions.assertEquals(UnsynchronizedAppenderBase.ALLOWED_REPEATS, excAfter, "exceptionCount must stay at the repeat limit after it is reached");
//     }

    @Test
    void doAppend_guardResetAfterException_allowsSubsequentSuccess() throws Exception {
        TestAppender.ThrowingAppender throwing = new TestAppender.ThrowingAppender();
        throwing.setName("throwing");
        throwing.start();
        // First call throws – guard should be cleared afterwards
        throwing.doAppend("boom");
        // Verify guard cleared by invoking a normal append
        TestAppender normal = new TestAppender();
        normal.setName("normal");
        normal.start();
        // No exception should be thrown now
        Assertions.assertDoesNotThrow(() -> normal.doAppend("ok"));
        Assertions.assertEquals(List.of("ok"), normal.getReceived(), "Guard must have been cleared after the previous exception");
    }

    @Test
    void doAppend_exceptionCountPersistsAfterSuccessfulAppend() throws Exception {
        // 1) failure
        TestAppender.ThrowingAppender failing = new TestAppender.ThrowingAppender();
        failing.setName("failing");
        failing.start();
        failing.doAppend("boom");
        Assertions.assertEquals(1, readIntField(failing, "exceptionCount"));
        // 2) successful append – should NOT reset exceptionCount on the failing instance
        TestAppender success = new TestAppender();
        success.setName("success");
        success.start();
        success.doAppend("ok");
        Assertions.assertEquals(0, readIntField(success, "exceptionCount"));
        // 3) another failure on the same failing instance
        failing.doAppend("boom2");
        Assertions.assertEquals(2, readIntField(failing, "exceptionCount"), "exceptionCount must continue counting after a successful call on another appender");
    }

    @Test
    void doAppend_nullEvent_isForwardedToAppend() {
        TestAppender app = new TestAppender();
        app.setName("nullEvent");
        app.start();
        // No filter – default chain returns NEUTRAL, which allows the event.
        app.doAppend(null);
        Assertions.assertEquals(1, app.getReceived().size(), "Null event should be passed to append()");
        Assertions.assertNull(app.getReceived().get(0), "The stored event must be null");
    }
}