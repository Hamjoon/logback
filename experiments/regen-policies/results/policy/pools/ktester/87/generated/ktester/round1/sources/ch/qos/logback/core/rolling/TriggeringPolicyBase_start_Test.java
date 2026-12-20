import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TriggeringPolicyBase_start_Test {

//     class LocalCustomPolicy extends TriggeringPolicyBase<Object> {

        private String customField = "initial";

        void setCustomField(String value) {
            this.customField = value;
        }

        String getCustomField() {
            return this.customField;
        }
    }

    /**
     * A concrete subclass used in a few tests. It simply inherits the
     * lifecycle behaviour from {@link TriggeringPolicyBase}.
     */
//     static class CustomPolicy extends TriggeringPolicyBase<Object> {

        private String customField = "initial";

        void setCustomField(String value) {
            this.customField = value;
        }

        String getCustomField() {
            return this.customField;
        }
    }

//     class LocalCustomPolicy extends TriggeringPolicyBase<Object> {

        private String customField = "initial";

        void setCustomField(String value) {
            this.customField = value;
        }

        String getCustomField() {
            return this.customField;
        }
    }

    /**
     * Verifies that invoking {@code start()} on a concrete {@code TriggeringPolicyBase}
     * instance marks the policy as started.
     */
//     @Test
//     void startShouldMarkPolicyAsStarted() {
//         // GIVEN: a concrete instance of the abstract class
//         TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<>() {
//         };
//         // WHEN: the start method is called
//         policy.start();
//         // THEN: the policy reports that it has been started
//         assertTrue(policy.isStarted(), "TriggeringPolicyBase.start() should set the started flag to true");
//     }

    /**
     * Ensures that calling {@code start()} more than once does not change the
     * started state (idempotent start).
     */
//     @Test
//     void startIsIdempotent() {
//         // GIVEN
//         TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<>() {
//         };
//         // WHEN
//         // first invocation
//         policy.start();
//         // second invocation
//         policy.start();
//         // THEN
//         assertTrue(policy.isStarted(), "TriggeringPolicyBase.start() should remain true after multiple invocations");
//     }

    /**
     * Before invoking {@code start()}, a freshly created policy must report
     * that it is *not* started.
     */
//     @Test
//     void startMethodInitialState() {
//         TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<>() {
//         };
//         assertFalse(policy.isStarted(), "Newly created TriggeringPolicyBase should report not started");
//     }

    /**
     * The {@code start()} method must complete without throwing any exception,
     * even when called repeatedly.
     */
//     @Test
//     void startMethodDoesNotThrow() {
//         TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<>() {
//         };
//         // First call
//         assertDoesNotThrow(policy::start, "First invocation of start() should not throw");
//         // Second call – still must not throw
//         assertDoesNotThrow(policy::start, "Subsequent invocations of start() should not throw");
//     }

    /**
     * After a {@code stop()}, a subsequent {@code start()} should set the
     * started flag back to {@code true}.
     */
//     @Test
//     void startAfterStopResetsStartedFlag() {
//         TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<>() {
//         };
//         policy.start();
//         assertTrue(policy.isStarted(), "Policy should be started after first start()");
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should be stopped after stop()");
//         policy.start();
//         assertTrue(policy.isStarted(), "Policy should be started again after start() following a stop()");
//     }

    /**
     * Calling {@code stop()} on a started policy must clear the started flag.
     */
//     @Test
//     void stopClearsStartedFlag() {
//         TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<>() {
//         };
//         policy.start();
//         assertTrue(policy.isStarted(), "Policy must be started before stop()");
//         policy.stop();
//         assertFalse(policy.isStarted(), "Policy should report not started after stop()");
//     }

    /**
     * Repeated start‑stop cycles must correctly toggle the started state without
     * side‑effects.
     */
//     @Test
//     void multipleStartStopCycles() {
//         TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<>() {
//         };
//         // Cycle 1
//         policy.start();
//         assertTrue(policy.isStarted(), "After first start() policy should be started");
//         policy.stop();
//         assertFalse(policy.isStarted(), "After first stop() policy should be stopped");
//         // Cycle 2
//         policy.start();
//         assertTrue(policy.isStarted(), "After second start() policy should be started again");
//         policy.stop();
//         assertFalse(policy.isStarted(), "After second stop() policy should be stopped again");
//     }

    /**
     * Verify that {@code start()} does not touch fields that are unrelated to the
     * lifecycle flag. The concrete subclass introduces a mutable field that is
     * set before calling {@code start()} and asserted unchanged afterwards.
     */
//     @Test
//     void startDoesNotModifyUnrelatedFields() {
//         // Concrete subclass with an extra mutable field
//         class LocalCustomPolicy extends TriggeringPolicyBase<Object> {
// 
//             private String customField = "initial";
// 
//             void setCustomField(String value) {
//                 this.customField = value;
//             }
// 
//             String getCustomField() {
//                 return this.customField;
//             }
//         }
//         LocalCustomPolicy policy = new LocalCustomPolicy();
//         policy.setCustomField("unchanged");
//         // Ensure the field has the expected initial value
//         assertEquals("unchanged", policy.getCustomField(), "Pre‑condition: customField should be set to 'unchanged'");
//         // Invoke start() – it must not affect customField
//         policy.start();
//         assertEquals("unchanged", policy.getCustomField(), "start() must not modify unrelated fields such as customField");
//         assertTrue(policy.isStarted(), "After start() the policy should report started");
//     }
}