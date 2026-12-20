package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;

// corrected import
@ExtendWith(MockitoExtension.class)
class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_Test {

    private Context context;

    private RollingFileAppender<Object> rfa;

    private TimeBasedRollingPolicy<Object> tbrp;

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

//     private StatusChecker statusChecker;

    @BeforeEach
    void setupBeforeEach() {
        // ----- create and wire the Logback components -----
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        tbrp = new TimeBasedRollingPolicy<>();
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // set the common context
        rfa.setContext(context);
        tbrp.setContext(context);
        policy.setContext(context);
        // wire the hierarchy
        rfa.setRollingPolicy(tbrp);
        tbrp.setParent(rfa);
        tbrp.setTimeBasedFileNamingAndTriggeringPolicy(policy);
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop everything to avoid side‑effects between tests
        if (policy.isStarted()) {
            policy.stop();
        }
        if (tbrp.isStarted()) {
            tbrp.stop();
        }
        if (rfa.isStarted()) {
            rfa.stop();
        }
    }

    /**
     * Helper that checks the {@link Context}'s {@link ch.qos.logback.core.status.StatusManager}
     * for a status entry matching the given level and regular‑expression message.
     */
//     private void assertErrorContains(Status level, String regex) {
//         List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
//         boolean found = statusList.stream().anyMatch(s -> s.getLevel() == level && s.getMessage().matches(regex));
//         assertTrue(found, () -> "Expected a " + level + " status matching regex: " + regex);
//     }

    @Test
    void isStarted_beforeStart_returnsFalse() {
        // policy has been wired but not started
        assertFalse(policy.isStarted(), "Policy should not be started before explicit start()");
    }

    @Test
    void isStarted_afterStart_returnsTrue() {
        // a valid pattern is required for a successful start
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        // starts the rolling policy
        tbrp.start();
        // starts the naming & triggering policy
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after successful start()");
    }

    @Test
    void isStarted_afterStop_returnsFalse() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        policy.start();
        // now stop the policy
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should not be started after stop()");
    }

//     @Test
//     void isStarted_whenStartFails_dueToInvalidPattern_returnsFalse() {
//         // pattern containing an integer token (%i) is illegal for a time‑based policy
//         String badPattern = "test-%d{yyyy-MM-dd'T'HH}-%i.log.zip";
//         tbrp.setFileNamePattern(badPattern);
//         // this will log an error and leave the policy un‑started
//         tbrp.start();
//         policy.start();
//         // Verify that the policy reports not started
//         assertFalse(policy.isStarted(), "Policy should not be started when the file name pattern is invalid");
//         // Additionally, make sure the expected error was recorded
//         assertErrorContains(Status.ERROR, "Filename pattern .* contains an integer token converter");
//     }

    @Test
    void manualManipulation_startedTrue_returnsTrue() throws Exception {
        // Directly set the protected `started` flag to true via reflection
        Field startedField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(policy, true);
        assertTrue(policy.isStarted(), "isStarted() must reflect a manually set started=true flag");
    }

    @Test
    void manualManipulation_startedFalse_returnsFalse() throws Exception {
        // Directly set the protected `started` flag to false via reflection
        Field startedField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(policy, false);
        assertFalse(policy.isStarted(), "isStarted() must reflect a manually set started=false flag");
    }

    @Test
    void idempotentStart_twice_stillStarted() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        // first start
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        // second start – should be a no‑op but must keep the flag true
        policy.start();
        assertTrue(policy.isStarted(), "Policy should remain started after second start()");
    }

    @Test
    void stopWithoutPriorStart_returnsFalse() {
        // Directly invoke stop() without a preceding start()
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should remain not started after stop() without prior start()");
    }

    @Test
    void restartAfterStop_sequence_returnsTrue() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        // start → stop → start again
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
        // second start
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started again after restart");
    }

    @Test
    void startAfterInternalError_returnsFalse() throws Exception {
        // Simulate an internal error by setting errorFree = false
        Field errorFreeField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("errorFree");
        errorFreeField.setAccessible(true);
        errorFreeField.set(policy, false);
        // Provide a valid pattern – start would normally succeed but should fail due to error flag
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        policy.start();
        assertFalse(policy.isStarted(), "Policy must not start when an internal error flag is set");
    }

    @Test
    void multipleStartStopSequence_endsStopped() {
        tbrp.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        tbrp.start();
        // start → stop → start → stop
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after first start()");
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped after first stop()");
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started after second start()");
        policy.stop();
        assertFalse(policy.isStarted(), "Policy should be stopped after final stop() in the sequence");
    }
}