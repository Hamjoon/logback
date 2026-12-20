package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_stop_Test {

    // Shared objects for all tests
    static Context context;

    static RollingFileAppender<Object> rfa;

    static TimeBasedRollingPolicy<Object> tbrp;

    static DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

//     static StatusChecker statusChecker;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise heavy‑weight objects once
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        tbrp = new TimeBasedRollingPolicy<>();
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Wire the objects together exactly as the production code expects
        rfa.setContext(context);
        tbrp.setContext(context);
        policy.setContext(context);
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(policy);
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the started flag in case a test forgets to stop the policy
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * Verify that {@code stop()} clears the {@code started} flag.
     */
    @Test
    void stopShouldClearStartedFlag() {
        // GIVEN – a properly configured and started policy
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // this also starts the naming policy internally
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy should be started after tbrp.start()");
        // WHEN – stop is invoked
        policy.stop();
        // THEN – the started flag must be false
        assertFalse(policy.isStarted(), "Policy should not be started after stop()");
    }

    /**
     * Verify that calling {@code stop()} on a policy that has never been started
     * leaves the {@code started} flag false and does not throw.
     */
    @Test
    void stopOnNeverStartedPolicyIsHarmless() {
        // GIVEN – a freshly created policy that has not been started
        assertFalse(policy.isStarted(), "Policy should initially be not started");
        // WHEN – stop is called
        policy.stop();
        // THEN – still not started and no exception
        assertFalse(policy.isStarted(), "Policy should remain not started after stop()");
    }

    /**
     * Ensure that {@code stop()} does not alter the {@code errorFree} state.
     */
    @Test
    void stopDoesNotChangeErrorFreeFlag() {
        // GIVEN – a started policy (errorFree defaults to true)
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        tbrp.start();
        assertTrue(policy.isErrorFree(), "Policy should be error‑free after successful start");
        // WHEN – stop is invoked
        policy.stop();
        // THEN – errorFree should still be true
        assertTrue(policy.isErrorFree(), "Policy should remain error‑free after stop()");
    }

    /**
     * Verify that no warning or error status messages are emitted when stop is called.
     */
    @Test
    void stopEmitsNoStatusMessages() {
        // GIVEN – a started policy
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        tbrp.start();
        // WHEN – stop is called
        policy.stop();
        // THEN – the status list should contain no WARN or ERROR entries related to stop
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean containsWarnStop = statusList.stream().anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage() != null && s.getMessage().toLowerCase().contains("stop"));
        boolean containsErrorStop = statusList.stream().anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage() != null && s.getMessage().toLowerCase().contains("stop"));
        assertFalse(containsWarnStop, "No WARN status containing \"stop\" should be emitted");
        assertFalse(containsErrorStop, "No ERROR status containing \"stop\" should be emitted");
    }

    /**
     * Verify that {@code stop()} is idempotent – calling it multiple times
     * leaves the {@code started} flag false and does not throw.
     */
    @Test
    void stopIsIdempotentWhenCalledMultipleTimes() {
        // GIVEN – a started policy
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        tbrp.start();
        assertTrue(policy.isStarted());
        // WHEN – stop is called twice
        policy.stop();
        // second call should be harmless
        policy.stop();
        // THEN – the policy remains not started and no exception was thrown
        assertFalse(policy.isStarted(), "Policy should stay not started after repeated stop()");
    }

    /**
     * Ensure that {@code stop()} does not modify {@code atomicNextCheck}.
     */
    @Test
    void stopPreservesAtomicNextCheck() throws Exception {
        // GIVEN – set a known value into the atomicNextCheck field
        Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
        atomicField.setAccessible(true);
        AtomicLong atomic = (AtomicLong) atomicField.get(policy);
        atomic.set(12_345L);
        // WHEN – stop is invoked (policy may be started or not – it does not matter)
        policy.stop();
        // THEN – the value is unchanged
        assertEquals(12_345L, atomic.get(), "atomicNextCheck must retain its value after stop()");
    }

    /**
     * Ensure that {@code stop()} does not modify {@code dateInCurrentPeriod}.
     */
    @Test
    void stopPreservesDateInCurrentPeriod() throws Exception {
        // GIVEN – initialise dateInCurrentPeriod via reflection
        // 2020‑12‑01T00:00:00Z
        Instant knownInstant = Instant.ofEpochMilli(1_609_459_200_000L);
        Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        dateField.set(policy, knownInstant);
        // WHEN – stop is called
        policy.stop();
        // THEN – the instant is unchanged
        Instant after = (Instant) dateField.get(policy);
        assertEquals(knownInstant, after, "dateInCurrentPeriod must remain unchanged after stop()");
    }

    /**
     * Verify that an existing error state (errorFree == false) is preserved after {@code stop()}.
     */
    @Test
    void stopPreservesErrorFreeWhenErrorWasRecorded() throws Exception {
        // GIVEN – force an error condition by setting errorFree to false via reflection
        Field errorField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("errorFree");
        errorField.setAccessible(true);
        errorField.setBoolean(policy, false);
        assertFalse(policy.isErrorFree(), "Pre‑condition: policy must be in error state");
        // WHEN – stop is invoked
        policy.stop();
        // THEN – errorFree stays false
        assertFalse(policy.isErrorFree(), "errorFree must remain false after stop()");
    }

    /**
     * Verify that a start‑stop‑start sequence works correctly.
     */
    @Test
    void startStopStartSequence() {
        // GIVEN – a correctly configured policy
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // FIRST start
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        // STOP
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should not be started after stop()");
        // SECOND start
        // re‑start the rolling policy which also restarts the naming policy
        tbrp.start();
        assertTrue(policy.isStarted(), "Policy should be started after second start()");
    }

    /**
     * Ensure that {@code stop()} works even when {@code archiveRemover} is {@code null}.
     */
    @Test
    void stopHandlesNullArchiveRemoverGracefully() throws Exception {
        // GIVEN – start the policy so that started flag becomes true
        tbrp.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        tbrp.start();
        assertTrue(policy.isStarted());
        // Force archiveRemover to be null via reflection (it is null by default,
        // but we make the intent explicit)
        Field arField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("archiveRemover");
        arField.setAccessible(true);
        arField.set(policy, null);
        // WHEN – stop is called
        assertDoesNotThrow(() -> policy.stop(), "stop() must not throw even when archiveRemover is null");
        // THEN – started flag is cleared
        assertFalse(policy.isStarted(), "Policy should be not started after stop() with null archiveRemover");
    }
}