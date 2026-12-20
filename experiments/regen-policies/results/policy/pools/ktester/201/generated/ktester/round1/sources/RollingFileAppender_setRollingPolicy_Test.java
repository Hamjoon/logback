package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_setRollingPolicy_Test {

    private RollingFileAppender<Object> rfa;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        rfa = new RollingFileAppender<>();
        rfa.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started during a test to avoid thread leaks
        rfa.stop();
    }

    /**
     * Creates a mock {@link RollingPolicy}. If {@code alsoTriggering} is {@code true},
     * the mock also implements {@link TriggeringPolicy}.
     */
    private RollingPolicy mockRollingPolicy(boolean alsoTriggering) {
        if (alsoTriggering) {
            return mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        }
        return mock(RollingPolicy.class);
    }

    /**
     * Retrieves the list of warning messages currently stored in the appender's
     * {@link ch.qos.logback.core.status.StatusManager}.
     */
    private List<Status> getWarningStatuses() {
        return rfa.getStatusManager().getCopyOfStatusList();
    }

    /**
     * Utility to set the internal {@code rollingPolicy} field directly via reflection.
     * This is used only to establish a pre‑condition without triggering the
     * {@code setRollingPolicy} logic (i.e. without emitting warnings).
     */
    private void setInternalRollingPolicy(RollingPolicy policy) throws Exception {
        Field field = RollingFileAppender.class.getDeclaredField("rollingPolicy");
        field.setAccessible(true);
        field.set(rfa, policy);
    }

    /**
     * Retrieves the value of the private static constant {@code RFA_RESET_RP_OR_TP}
     * from {@link RollingFileAppender} via reflection.
     *
     * @return the documentation URL string stored in {@code RFA_RESET_RP_OR_TP}
     */
    private static String getRFAResetRpOrTp() {
        try {
            Field f = RollingFileAppender.class.getDeclaredField("RFA_RESET_RP_OR_TP");
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that when the current rolling policy does NOT implement TriggeringPolicy,
     * calling {@code setRollingPolicy} simply replaces the policy and does NOT emit any warnings.
     */
    @Test
    @DisplayName("setRollingPolicy replaces non‑triggering policy without warnings")
    void setRollingPolicy_whenCurrentPolicyNotTriggeringPolicy_thenNoWarningsAndSetsPolicy() {
        // GIVEN: a rolling policy that does NOT implement TriggeringPolicy
        RollingPolicy newPolicy = mock(RollingPolicy.class);
        // WHEN: setRollingPolicy is invoked
        rfa.setRollingPolicy(newPolicy);
        // THEN: the rolling policy is stored
        assertSame(newPolicy, rfa.getRollingPolicy(), "The rolling policy should be the one that was set");
        // AND: no triggering policy is set because the supplied policy does not implement it
        assertNull(rfa.getTriggeringPolicy(), "TriggeringPolicy should remain null when the supplied policy does not implement it");
        // AND: no warning statuses have been added
        List<Status> statuses = rfa.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.isEmpty(), "No warnings should be emitted when the previous policy is not a TriggeringPolicy");
    }

    /**
     * Verify that when the current rolling policy implements {@link TriggeringPolicy},
     * {@code setRollingPolicy} logs the expected warnings and updates both the
     * rolling policy and the triggering policy (if the new policy also implements it).
     */
    @Test
    @DisplayName("setRollingPolicy resets existing triggering policy with warnings")
    void setRollingPolicy_whenCurrentPolicyIsTriggeringPolicy_thenWarningsAndUpdatesTriggeringPolicy() {
        // GIVEN: an existing rolling policy that also implements TriggeringPolicy
        RollingPolicy oldPolicy = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        // set it first so that the internal state thinks a triggering policy is already present
        rfa.setRollingPolicy(oldPolicy);
        // AND: a new rolling policy that also implements TriggeringPolicy
        RollingPolicy newPolicy = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        // WHEN: setRollingPolicy is called with the new policy
        rfa.setRollingPolicy(newPolicy);
        // THEN: the rolling policy reference is updated
        assertSame(newPolicy, rfa.getRollingPolicy(), "The rolling policy should be replaced by the new one");
        // AND: because the new policy implements TriggeringPolicy, getTriggeringPolicy should return it
        assertSame(newPolicy, rfa.getTriggeringPolicy(), "The triggering policy should be updated to the new policy");
        // AND: three specific warning messages should have been added to the status manager
        List<Status> statuses = rfa.getStatusManager().getCopyOfStatusList();
        assertEquals(3, statuses.size(), "Exactly three warnings are expected when resetting a triggering policy");
        String className = oldPolicy.getClass().getSimpleName();
        assertTrue(statuses.get(0).getMessage().contains("A rolling policy of type " + className), "First warning should mention the existing policy type");
        assertTrue(statuses.get(1).getMessage().contains("Note that " + className), "Second warning should note that the policy doubles as a TriggeringPolicy");
        assertTrue(statuses.get(2).getMessage().contains(getRFAResetRpOrTp()), "Third warning should contain the documentation URL");
    }

    /**
     * Existing rollingPolicy is null, new policy does NOT implement TriggeringPolicy.
     * Expect no warnings, rollingPolicy set to new instance, triggeringPolicy stays null.
     */
    @Test
    @DisplayName("null → non‑triggering policy: no warnings, TP unchanged")
    void setRollingPolicy_nullExisting_nonTriggeringNew() {
        // GIVEN
        // does NOT implement TriggeringPolicy
        RollingPolicy newPolicy = mockRollingPolicy(false);
        // WHEN
        rfa.setRollingPolicy(newPolicy);
        // THEN
        assertSame(newPolicy, rfa.getRollingPolicy(), "RollingPolicy should be the newly set non‑triggering instance");
        assertNull(rfa.getTriggeringPolicy(), "TriggeringPolicy should remain null when new policy is non‑triggering");
        assertTrue(getWarningStatuses().isEmpty(), "No warnings should be emitted when there was no previous policy");
    }

    /**
     * Existing rollingPolicy is null, new policy implements TriggeringPolicy.
     * Expect no warnings, rollingPolicy set, triggeringPolicy set to same instance.
     */
    @Test
    @DisplayName("null → triggering policy: no warnings, TP set")
    void setRollingPolicy_nullExisting_triggeringNew() {
        // GIVEN
        // implements TriggeringPolicy
        RollingPolicy newPolicy = mockRollingPolicy(true);
        // WHEN
        rfa.setRollingPolicy(newPolicy);
        // THEN
        assertSame(newPolicy, rfa.getRollingPolicy(), "RollingPolicy should be the newly set triggering instance");
        assertSame(newPolicy, rfa.getTriggeringPolicy(), "TriggeringPolicy should be set to the same instance as the new policy");
        assertTrue(getWarningStatuses().isEmpty(), "No warnings should be emitted when there was no previous policy");
    }

    /**
     * Existing rollingPolicy implements TriggeringPolicy, new policy does NOT.
     * Expect three warnings, rollingPolicy replaced, triggeringPolicy unchanged.
     */
    @Test
    @DisplayName("existing triggering → non‑triggering new: warnings, TP unchanged")
    void setRollingPolicy_existingTriggering_nonTriggeringNew() throws Exception {
        // GIVEN
        // implements TriggeringPolicy
        RollingPolicy oldPolicy = mockRollingPolicy(true);
        // establish state without warnings
        setInternalRollingPolicy(oldPolicy);
        // also set TP field
        rfa.setTriggeringPolicy((TriggeringPolicy<Object>) oldPolicy);
        // plain RollingPolicy
        RollingPolicy newPolicy = mockRollingPolicy(false);
        // WHEN
        rfa.setRollingPolicy(newPolicy);
        // THEN
        assertSame(newPolicy, rfa.getRollingPolicy(), "RollingPolicy should be replaced by the new non‑triggering instance");
        assertSame(oldPolicy, rfa.getTriggeringPolicy(), "TriggeringPolicy should remain the old instance");
        List<Status> warnings = getWarningStatuses();
        assertEquals(3, warnings.size(), "Three warnings are expected when resetting a triggering policy");
        String className = oldPolicy.getClass().getSimpleName();
        assertTrue(warnings.get(0).getMessage().contains("A rolling policy of type " + className), "First warning must mention the existing policy type");
        assertTrue(warnings.get(1).getMessage().contains("Note that " + className), "Second warning must note that the policy doubles as a TriggeringPolicy");
        assertTrue(warnings.get(2).getMessage().contains(getRFAResetRpOrTp()), "Third warning must contain the documentation URL");
    }

    /**
     * Existing rollingPolicy implements TriggeringPolicy, new policy also implements it.
     * Expect three warnings, both rollingPolicy and triggeringPolicy updated to new instance.
     */
    @Test
    @DisplayName("existing triggering → triggering new: warnings, TP updated")
    void setRollingPolicy_existingTriggering_triggeringNew() throws Exception {
        // GIVEN
        RollingPolicy oldPolicy = mockRollingPolicy(true);
        setInternalRollingPolicy(oldPolicy);
        rfa.setTriggeringPolicy((TriggeringPolicy<Object>) oldPolicy);
        // different object, also triggering
        RollingPolicy newPolicy = mockRollingPolicy(true);
        // WHEN
        rfa.setRollingPolicy(newPolicy);
        // THEN
        assertSame(newPolicy, rfa.getRollingPolicy(), "RollingPolicy should be replaced by the new triggering instance");
        assertSame(newPolicy, rfa.getTriggeringPolicy(), "TriggeringPolicy should be updated to the new instance");
        List<Status> warnings = getWarningStatuses();
        assertEquals(3, warnings.size(), "Three warnings are expected when resetting a triggering policy");
        String className = oldPolicy.getClass().getSimpleName();
        assertTrue(warnings.get(0).getMessage().contains("A rolling policy of type " + className));
        assertTrue(warnings.get(1).getMessage().contains("Note that " + className));
        assertTrue(warnings.get(2).getMessage().contains(getRFAResetRpOrTp()));
    }

    /**
     * Existing rollingPolicy does NOT implement TriggeringPolicy, new policy also does NOT.
     * Expect no warnings, rollingPolicy replaced, triggeringPolicy stays null.
     */
    @Test
    @DisplayName("existing non‑triggering → non‑triggering new: no warnings, TP unchanged")
    void setRollingPolicy_existingNonTriggering_nonTriggeringNew() throws Exception {
        // GIVEN
        RollingPolicy oldPolicy = mockRollingPolicy(false);
        // no TP set
        setInternalRollingPolicy(oldPolicy);
        RollingPolicy newPolicy = mockRollingPolicy(false);
        // WHEN
        rfa.setRollingPolicy(newPolicy);
        // THEN
        assertSame(newPolicy, rfa.getRollingPolicy(), "RollingPolicy should be replaced by the new non‑triggering instance");
        assertNull(rfa.getTriggeringPolicy(), "TriggeringPolicy should remain null when neither policy implements it");
        assertTrue(getWarningStatuses().isEmpty(), "No warnings should be emitted when the previous policy is not a TriggeringPolicy");
    }

    /**
     * Existing rollingPolicy does NOT implement TriggeringPolicy, new policy implements it.
     * Expect no warnings, rollingPolicy replaced, triggeringPolicy set to new instance.
     */
    @Test
    @DisplayName("existing non‑triggering → triggering new: no warnings, TP set")
    void setRollingPolicy_existingNonTriggering_triggeringNew() throws Exception {
        // GIVEN
        RollingPolicy oldPolicy = mockRollingPolicy(false);
        // no TP set
        setInternalRollingPolicy(oldPolicy);
        RollingPolicy newPolicy = mockRollingPolicy(true);
        // WHEN
        rfa.setRollingPolicy(newPolicy);
        // THEN
        assertSame(newPolicy, rfa.getRollingPolicy(), "RollingPolicy should be replaced by the new triggering instance");
        assertSame(newPolicy, rfa.getTriggeringPolicy(), "TriggeringPolicy should be set to the new instance");
        assertTrue(getWarningStatuses().isEmpty(), "No warnings should be emitted when the previous policy is not a TriggeringPolicy");
    }

    /**
     * Existing rollingPolicy implements TriggeringPolicy, new policy is {@code null}.
     * Expect three warnings, rollingPolicy set to {@code null}, triggeringPolicy unchanged.
     */
    @Test
    @DisplayName("existing triggering → null new: warnings, TP unchanged")
    void setRollingPolicy_existingTriggering_newNull() throws Exception {
        // GIVEN
        RollingPolicy oldPolicy = mockRollingPolicy(true);
        setInternalRollingPolicy(oldPolicy);
        rfa.setTriggeringPolicy((TriggeringPolicy<Object>) oldPolicy);
        // WHEN
        rfa.setRollingPolicy(null);
        // THEN
        assertNull(rfa.getRollingPolicy(), "RollingPolicy should be set to null");
        assertSame(oldPolicy, rfa.getTriggeringPolicy(), "TriggeringPolicy should remain the old instance");
        List<Status> warnings = getWarningStatuses();
        assertEquals(3, warnings.size(), "Three warnings are expected when resetting a triggering policy");
        String className = oldPolicy.getClass().getSimpleName();
        assertTrue(warnings.get(0).getMessage().contains("A rolling policy of type " + className));
        assertTrue(warnings.get(1).getMessage().contains("Note that " + className));
        assertTrue(warnings.get(2).getMessage().contains(getRFAResetRpOrTp()));
    }

    /**
     * Both existing and new policies are {@code null}.
     * Expect no warnings, both fields remain {@code null}.
     */
    @Test
    @DisplayName("null existing → null new: no warnings, both fields stay null")
    void setRollingPolicy_bothNull() {
        // GIVEN: rfa starts with null rollingPolicy and null triggeringPolicy
        // WHEN
        rfa.setRollingPolicy(null);
        // THEN
        assertNull(rfa.getRollingPolicy(), "RollingPolicy should remain null");
        assertNull(rfa.getTriggeringPolicy(), "TriggeringPolicy should remain null");
        assertTrue(getWarningStatuses().isEmpty(), "No warnings should be emitted when both policies are null");
    }
}
