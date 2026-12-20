package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_setTriggeringPolicy_Test {

    private RollingFileAppender<Object> appender;

    private Context context;

    private StatusManager statusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender and context for each test.
        appender = new RollingFileAppender<>();
        context = new ContextBase();
        // Attach the context so that warnings are recorded in the StatusManager.
        appender.setContext(context);
        statusManager = context.getStatusManager();
        // Ensure the status list is empty before each test.
        statusManager.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started (not required for these tests,
        // but good practice to clean up any background threads).
        appender.stop();
    }

    /**
     * When a previously set triggering policy also implements {@link RollingPolicy},
     * calling {@code setTriggeringPolicy} again should emit three warnings that
     * explain the situation.
     */
//     @Test
//     void warningEmittedWhenExistingPolicyIsRollingPolicy() {
//         // Arrange: first set a RollingPolicy as the triggering policy.
//         @SuppressWarnings("unchecked")
//         RollingPolicy existingRollingPolicy = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
//         // establishes the state
//         appender.setTriggeringPolicy(existingRollingPolicy);
//         // Act: set a new (non‑rolling) triggering policy.
//         @SuppressWarnings("unchecked")
//         TriggeringPolicy<Object> newPolicy = mock(TriggeringPolicy.class);
//         appender.setTriggeringPolicy(newPolicy);
//         // Assert: three warnings should have been added.
//         assertEquals(3, statusManager.getCount(), "Expected three warning statuses");
//         for (int i = 0; i < 3; i++) {
//             Status s = statusManager.getCopyOfStatusList().get(i);
//             assertEquals(Status.WARN, s.getLevel(), "Status level should be WARN");
//         }
//         // The warning messages contain specific substrings.
//         String firstMsg = statusManager.getCopyOfStatusList().get(0).getMessage();
//         assertTrue(firstMsg.contains("A triggering policy of type"), "First warning should mention existing policy type");
//         String secondMsg = statusManager.getCopyOfStatusList().get(1).getMessage();
//         assertTrue(secondMsg.contains("doubles as a RollingPolicy"), "Second warning should mention the policy doubles as a RollingPolicy");
//         String thirdMsg = statusManager.getCopyOfStatusList().get(2).getMessage();
//         // RFA_RESET_RP_OR_TP is a private constant; obtain it via reflection.
//         String url;
//         try {
//             Field f = RollingFileAppender.class.getDeclaredField("RFA_RESET_RP_OR_TP");
//             f.setAccessible(true);
//             url = (String) f.get(null);
//         } catch (Exception e) {
//             fail("Unable to access RollingFileAppender.RFA_RESET_RP_OR_TP", e);
//             // never reached
//             return;
//         }
//         assertTrue(thirdMsg.contains(url), "Third warning should contain the URL reference");
//         // The new policy should now be the active triggering policy.
//         assertSame(newPolicy, appender.getTriggeringPolicy(), "Triggering policy should be replaced by the new one");
//         // Since the new policy is *not* a RollingPolicy, the rollingPolicy should stay unchanged.
//         assertSame(existingRollingPolicy, appender.getRollingPolicy(), "RollingPolicy should remain the original one");
//     }

    /**
     * When the supplied policy implements {@link RollingPolicy}, the appender's
     * {@code rollingPolicy} field must be updated to reference the same instance.
     */
//     @Test
//     void rollingPolicyIsSetWhenPolicyImplementsRollingPolicy() {
//         // Arrange: a mock that implements both interfaces.
//         @SuppressWarnings("unchecked")
//         RollingPolicy newRollingPolicy = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
//         // Act: set it as the triggering policy.
//         appender.setTriggeringPolicy(newRollingPolicy);
//         // Assert: both getters should return the same instance.
//         assertSame(newRollingPolicy, appender.getTriggeringPolicy(), "Triggering policy should be the supplied rolling policy");
//         assertSame(newRollingPolicy, appender.getRollingPolicy(), "Rolling policy should be set to the supplied rolling policy");
//         // No warnings should be emitted because there was no previous policy.
//         assertEquals(0, statusManager.getCount(), "No warnings should be emitted when setting a rolling policy for the first time");
//     }

    /**
     * Normal case: setting a non‑rolling triggering policy should not affect the
     * {@code rollingPolicy} field and should not generate warnings.
     */
    @Test
    void normalSettingOfNonRollingTriggeringPolicy() {
        // Arrange: a simple mock that only implements TriggeringPolicy.
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> tp = mock(TriggeringPolicy.class);
        // Act: set it.
        appender.setTriggeringPolicy(tp);
        // Assert: the triggering policy is stored, rollingPolicy stays null,
        // and no warnings are recorded.
        assertSame(tp, appender.getTriggeringPolicy(), "Triggering policy should be stored");
        assertNull(appender.getRollingPolicy(), "Rolling policy should remain null when a non‑rolling policy is set");
        assertEquals(0, statusManager.getCount(), "No warnings should be emitted for a normal non‑rolling policy");
    }

    /**
     * JSON‑driven test case {@code testSetTriggeringPolicy_NoPriorPolicy_NonRolling}:
     * When no triggering policy was previously set and the supplied policy does not
     * implement {@link RollingPolicy}, the method should simply assign the policy,
     * leave {@code rollingPolicy} {@code null}, and emit no warnings.
     */
//     @Test
//     void jsonCase_NoPriorPolicy_NonRolling() {
//         // Arrange: a concrete non‑rolling policy (SimpleTriggeringPolicy).
//         SimpleTriggeringPolicy<Object> simplePolicy = new SimpleTriggeringPolicy<>();
//         // Act: set it as the triggering policy.
//         appender.setTriggeringPolicy(simplePolicy);
//         // Assert: the triggering policy is stored correctly.
//         assertSame(simplePolicy, appender.getTriggeringPolicy(), "Triggering policy should be the SimpleTriggeringPolicy instance");
//         // Rolling policy must remain null because SimpleTriggeringPolicy does not implement RollingPolicy.
//         assertNull(appender.getRollingPolicy(), "Rolling policy should remain null when a non‑rolling policy is set");
//         // No warnings should have been added to the status manager.
//         assertEquals(0, statusManager.getCount(), "No warnings should be added for the JSON test case");
//     }
}