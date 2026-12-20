package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_Test {

    Context context;

    RollingFileAppender<Object> rollingFileAppender;

    TimeBasedRollingPolicy<Object> timeBasedRollingPolicy;

    DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> fnatp;

    /**
     * Minimal concrete subclass of {@link TimeBasedRollingPolicy} used for
     * verification that the setter accepts generic instances.
     */
    private static class DummyTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
        // No additional behaviour required for the tests.
    }

    /**
     * Another concrete subclass to test that subclass instances are handled
     * correctly.
     */
    private static class SpecialTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
        // No additional behaviour required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Core Logback context
        context = new ContextBase();
        // Minimal appender – we never actually write a file, we only need it
        // for the parent/child relationship required by the rolling policy.
        rollingFileAppender = new RollingFileAppender<>();
        rollingFileAppender.setContext(context);
        // Real TimeBasedRollingPolicy (not a mock) – this is what the
        // FNATP expects to be linked with.
        timeBasedRollingPolicy = new TimeBasedRollingPolicy<>();
        timeBasedRollingPolicy.setContext(context);
        timeBasedRollingPolicy.setParent(rollingFileAppender);
        // The concrete implementation of the abstract base class that we
        // are testing.
        fnatp = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        fnatp.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop everything that might have been started during a test.
        if (fnatp.isStarted()) {
            fnatp.stop();
        }
        if (timeBasedRollingPolicy.isStarted()) {
            timeBasedRollingPolicy.stop();
        }
        if (rollingFileAppender.isStarted()) {
            rollingFileAppender.stop();
        }
    }

    /**
     * Helper that asserts that the current status list contains no entry with the
     * supplied level.
     */
    private void assertNoStatusOfLevel(int level) {
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        for (Status s : list) {
            assertNotEquals(level, s.getLevel(), "Unexpected status of level " + level + ": " + s);
        }
    }

    /**
     * Helper that counts the number of status objects having the supplied level.
     */
    private int countStatusLevel(int level) {
        int cnt = 0;
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        for (Status s : list) {
            if (s.getLevel() == level) {
                cnt++;
            }
        }
        return cnt;
    }

    /**
     * Verifies that calling {@code setTimeBasedRollingPolicy} correctly stores the
     * reference to the rolling policy and that the policy can be started without
     * errors. The start of the {@link TimeBasedRollingPolicy} should in turn start
     * the {@link DefaultTimeBasedFileNamingAndTriggeringPolicy} because the two
     * objects are mutually linked.
     */
    @Test
    void setTimeBasedRollingPolicy_allowsPolicyToStartSuccessfully() {
        // -----------------------------------------------------------------
        // given
        // -----------------------------------------------------------------
        String pattern = "test-%d{yyyy-MM-dd}.log";
        timeBasedRollingPolicy.setFileNamePattern(pattern);
        fnatp.setTimeBasedRollingPolicy(timeBasedRollingPolicy);
        timeBasedRollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        // -----------------------------------------------------------------
        // when
        // -----------------------------------------------------------------
        timeBasedRollingPolicy.start();
        // -----------------------------------------------------------------
        // then
        // -----------------------------------------------------------------
        assertTrue(fnatp.isStarted(), "DefaultTimeBasedFileNamingAndTriggeringPolicy should be started after the TimeBasedRollingPolicy is started.");
        // No WARN or ERROR status messages should have been recorded.
        assertNoStatusOfLevel(Status.WARN);
        assertNoStatusOfLevel(Status.ERROR);
    }

    /**
     * Ensures that the setter can be called multiple times and that the last
     * supplied {@link TimeBasedRollingPolicy} is the one used during start.
     */
    @Test
    void setTimeBasedRollingPolicy_canBeReplaced() {
        // -----------------------------------------------------------------
        // given
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> firstPolicy = new TimeBasedRollingPolicy<>();
        firstPolicy.setContext(context);
        firstPolicy.setParent(rollingFileAppender);
        firstPolicy.setFileNamePattern("first-%d{yyyy-MM}.log");
        TimeBasedRollingPolicy<Object> secondPolicy = new TimeBasedRollingPolicy<>();
        secondPolicy.setContext(context);
        secondPolicy.setParent(rollingFileAppender);
        secondPolicy.setFileNamePattern("second-%d{yyyy-MM}.log");
        // first linking
        fnatp.setTimeBasedRollingPolicy(firstPolicy);
        firstPolicy.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        // replace with second policy
        fnatp.setTimeBasedRollingPolicy(secondPolicy);
        secondPolicy.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        // -----------------------------------------------------------------
        // when
        // -----------------------------------------------------------------
        secondPolicy.start();
        // -----------------------------------------------------------------
        // then
        // -----------------------------------------------------------------
        assertTrue(fnatp.isStarted(), "FNATP should be started after the second TimeBasedRollingPolicy is started.");
        // The first policy was never started – this proves that the FNATP now
        // references the second one.
        assertFalse(firstPolicy.isStarted(), "The first TimeBasedRollingPolicy should remain stopped after being replaced.");
    }

    /**
     * Verify that a non‑null {@link TimeBasedRollingPolicy} instance is stored
     * correctly when {@code setTimeBasedRollingPolicy} is invoked.
     */
    @Test
    void setTimeBasedRollingPolicy_storesNonNullPolicy() {
        // given
        DummyTimeBasedRollingPolicy<Object> dummy = new DummyTimeBasedRollingPolicy<>();
        dummy.setContext(context);
        dummy.setParent(rollingFileAppender);
        // when
        fnatp.setTimeBasedRollingPolicy(dummy);
        // then
        assertSame(dummy, fnatp.tbrp, "The internal field `tbrp` should reference the supplied DummyTimeBasedRollingPolicy instance.");
    }

    /**
     * Verify that passing {@code null} clears the internal reference without
     * throwing an exception.
     */
    @Test
    void setTimeBasedRollingPolicy_acceptsNull() {
        // given – first store a non‑null policy so that we can see the change
        DummyTimeBasedRollingPolicy<Object> dummy = new DummyTimeBasedRollingPolicy<>();
        dummy.setContext(context);
        dummy.setParent(rollingFileAppender);
        fnatp.setTimeBasedRollingPolicy(dummy);
        assertNotNull(fnatp.tbrp, "Pre‑condition: tbrp must be non‑null before clearing.");
        // when
        fnatp.setTimeBasedRollingPolicy(null);
        // then
        assertNull(fnatp.tbrp, "The internal field `tbrp` should become null after setting a null policy.");
    }

    /**
     * Assign a non‑null {@link TimeBasedRollingPolicy} instance twice and verify
     * that the reference stays the same and that no other internal state is
     * altered.
     */
    @Test
    void setTimeBasedRollingPolicy_idempotentAssignment() {
        // given
        DummyTimeBasedRollingPolicy<Object> policy = new DummyTimeBasedRollingPolicy<>();
        policy.setContext(context);
        policy.setParent(rollingFileAppender);
        // capture the initial internal state
        ArchiveRemover beforeArchiveRemover = fnatp.archiveRemover;
        boolean beforeStarted = fnatp.started;
        boolean beforeErrorFree = fnatp.isErrorFree();
        // first assignment
        fnatp.setTimeBasedRollingPolicy(policy);
        // second (idempotent) assignment
        fnatp.setTimeBasedRollingPolicy(policy);
        // then
        assertSame(policy, fnatp.tbrp, "After the second call the `tbrp` field should still reference the original policy instance.");
        assertSame(beforeArchiveRemover, fnatp.archiveRemover, "ArchiveRemover must not be altered by the setter.");
        assertEquals(beforeStarted, fnatp.started, "The `started` flag must remain unchanged.");
        assertEquals(beforeErrorFree, fnatp.isErrorFree(), "The `errorFree` flag must remain unchanged.");
    }

    /**
     * Pass a concrete subclass of {@link TimeBasedRollingPolicy} to ensure the
     * setter stores subclass instances correctly without casting issues.
     */
    @Test
    void setTimeBasedRollingPolicy_acceptsSubclassInstance() {
        // given
        SpecialTimeBasedRollingPolicy<Object> special = new SpecialTimeBasedRollingPolicy<>();
        special.setContext(context);
        special.setParent(rollingFileAppender);
        // when
        fnatp.setTimeBasedRollingPolicy(special);
        // then
        assertSame(special, fnatp.tbrp, "The internal field `tbrp` should reference the supplied SpecialTimeBasedRollingPolicy instance.");
    }

    /**
     * Invoke {@code start()} on the FNATP, then call {@code setTimeBasedRollingPolicy}
     * and verify that the setter does not modify the {@code started} flag nor emit
     * any WARN/ERROR status messages.
     */
    @Test
    void setTimeBasedRollingPolicy_afterStartDoesNotChangeStartedFlag() {
        // given – link a dummy policy so that start() succeeds
        DummyTimeBasedRollingPolicy<Object> initial = new DummyTimeBasedRollingPolicy<>();
        initial.setContext(context);
        initial.setParent(rollingFileAppender);
        // The TimeBasedRollingPolicy requires a file name pattern before it can start.
        initial.setFileNamePattern("initial-%d{yyyy-MM-dd}.log");
        fnatp.setTimeBasedRollingPolicy(initial);
        initial.setTimeBasedFileNamingAndTriggeringPolicy(fnatp);
        // start the FNATP (this will also start the linked rolling policy)
        initial.start();
        assertTrue(fnatp.isStarted(), "Pre‑condition: FNATP must be started before invoking the setter again.");
        // capture the started flag and status counts before the second call
        boolean startedBefore = fnatp.isStarted();
        int warnCountBefore = countStatusLevel(Status.WARN);
        int errorCountBefore = countStatusLevel(Status.ERROR);
        // when – replace the policy after start
        DummyTimeBasedRollingPolicy<Object> newPolicy = new DummyTimeBasedRollingPolicy<>();
        newPolicy.setContext(context);
        newPolicy.setParent(rollingFileAppender);
        // No need to set a file name pattern here because we are only assigning it;
        // the setter does not start the policy.
        fnatp.setTimeBasedRollingPolicy(newPolicy);
        // then – the started flag must stay unchanged
        assertEquals(startedBefore, fnatp.isStarted(), "Calling setTimeBasedRollingPolicy after start must not modify the `started` flag.");
        // No new WARN/ERROR statuses must have been added
        assertEquals(warnCountBefore, countStatusLevel(Status.WARN), "No WARN status messages should be added by the setter.");
        assertEquals(errorCountBefore, countStatusLevel(Status.ERROR), "No ERROR status messages should be added by the setter.");
    }
}
