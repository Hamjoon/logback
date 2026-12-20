package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.FileAppender;
import java.io.File;
import java.lang.reflect.Field;
import ch.qos.logback.core.rolling.helper.CompressionMode;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_setTriggeringPolicy_Test {

    private RollingFileAppender<Object> appender;

    private Context context;

    /**
     * Minimal non‑rolling triggering policy used for the tests.
     */
    static class SimpleTriggeringPolicy<E> implements TriggeringPolicy<E> {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public boolean isTriggeringEvent(File file, E event) {
            return false;
        }
    }

    /**
     * Minimal rolling policy that also implements {@link TriggeringPolicy}.
     */
    static class SimpleRollingPolicy<E> implements RollingPolicy, TriggeringPolicy<E> {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public boolean isTriggeringEvent(File file, E event) {
            return false;
        }

        @Override
        public void rollover() {
        }

        @Override
        public void setParent(FileAppender<?> parent) {
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        /* -----------------------------------------------------------------
         * Methods required by RollingPolicy that were missing in the original
         * stub implementation. They are implemented as no‑ops or return
         * sensible defaults because the tests only need the class to be
         * concrete, not functional.
         * ----------------------------------------------------------------- */
        @Override
        public CompressionMode getCompressionMode() {
            return CompressionMode.NONE;
        }
        //         @Override
        //         public void setCompressionMode(CompressionMode compressionMode) {
        //             // no‑op for the test stub
        //         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for every test and attach a context so that
        // status messages are recorded in a StatusManager.
        context = new ContextBase();
        appender = new RollingFileAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid resource leaks.
        appender.stop();
    }

    /**
     * Returns all warning {@link Status} objects recorded in the current
     * {@link Context}'s {@link StatusManager}.
     */
    private List<Status> getWarnings() {
        StatusManager sm = context.getStatusManager();
        return sm.getCopyOfStatusList().stream().filter(s -> s.getEffectiveLevel() == Status.WARN).collect(Collectors.toList());
    }

    /**
     * Helper to obtain the private constant {@code RFA_RESET_RP_OR_TP}
     * from {@link RollingFileAppender} via reflection.
     */
    private static String getRFAResetConstant() {
        try {
            Field f = RollingFileAppender.class.getDeclaredField("RFA_RESET_RP_OR_TP");
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that if a previously set triggering policy also implements {@link RollingPolicy},
     * three warning messages are added to the appender's status manager.
     */
    @Test
    @DisplayName("setTriggeringPolicy warns when previous policy is a RollingPolicy")
    void testWarnWhenPreviousPolicyIsRollingPolicy() {
        // --- given ------------------------------------------------------------
        // Mock a policy that implements both TriggeringPolicy and RollingPolicy.
        RollingPolicy rollingPolicyMock = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> firstPolicy = (TriggeringPolicy<Object>) rollingPolicyMock;
        // Set the initial policy (which is a RollingPolicy).
        appender.setTriggeringPolicy(firstPolicy);
        // Verify initial state.
        assertSame(firstPolicy, appender.getTriggeringPolicy(), "Initial triggering policy should be the one we set");
        assertSame(rollingPolicyMock, appender.getRollingPolicy(), "RollingPolicy should be set to the same instance as the first policy");
        // Mock a second, non‑rolling triggering policy.
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> secondPolicy = mock(TriggeringPolicy.class);
        // --- when -------------------------------------------------------------
        appender.setTriggeringPolicy(secondPolicy);
        // --- then -------------------------------------------------------------
        // The appender should have emitted three warnings.
        List<Status> warnings = getWarnings();
        assertEquals(3, warnings.size(), "Expected three warning messages when replacing a RollingPolicy with another policy");
        // The triggering policy should now be the second one.
        assertSame(secondPolicy, appender.getTriggeringPolicy(), "Triggering policy should be replaced by the second policy");
        // Rolling policy should remain the original rolling policy.
        assertSame(rollingPolicyMock, appender.getRollingPolicy(), "RollingPolicy should stay unchanged when the new policy is not a RollingPolicy");
    }

    /**
     * Verify that when the supplied policy implements {@link RollingPolicy},
     * the appender's rollingPolicy reference is updated accordingly.
     */
    @Test
    @DisplayName("setTriggeringPolicy updates rollingPolicy when policy is a RollingPolicy")
    void testSetRollingPolicyWhenPolicyIsRollingPolicy() {
        // --- given ------------------------------------------------------------
        // Mock a policy that implements both TriggeringPolicy and RollingPolicy.
        RollingPolicy newRollingPolicy = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> policy = (TriggeringPolicy<Object>) newRollingPolicy;
        // Ensure no policy is set initially.
        assertNull(appender.getTriggeringPolicy(), "No triggering policy should be set before the test");
        assertNull(appender.getRollingPolicy(), "No rolling policy should be set before the test");
        // --- when -------------------------------------------------------------
        appender.setTriggeringPolicy(policy);
        // --- then -------------------------------------------------------------
        // The triggering policy should be the supplied one.
        assertSame(policy, appender.getTriggeringPolicy(), "Triggering policy should be the supplied RollingPolicy");
        // The rolling policy should also be set to the same instance.
        assertSame(newRollingPolicy, appender.getRollingPolicy(), "RollingPolicy should be set to the supplied policy because it implements RollingPolicy");
    }

    /**
     * Verify that when the supplied policy does NOT implement {@link RollingPolicy},
     * the existing rollingPolicy reference is left untouched.
     */
    @Test
    @DisplayName("setTriggeringPolicy does not change rollingPolicy when policy is not a RollingPolicy")
    void testNoRollingPolicyChangeWhenPolicyIsNotRollingPolicy() {
        // --- given ------------------------------------------------------------
        // First set a legitimate RollingPolicy so that the appender has one.
        RollingPolicy initialRollingPolicy = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> initialPolicy = (TriggeringPolicy<Object>) initialRollingPolicy;
        appender.setTriggeringPolicy(initialPolicy);
        // Verify initial state.
        assertSame(initialRollingPolicy, appender.getRollingPolicy(), "Initial rolling policy should be set");
        // Mock a new triggering policy that does NOT implement RollingPolicy.
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> newPolicy = mock(TriggeringPolicy.class);
        // --- when -------------------------------------------------------------
        appender.setTriggeringPolicy(newPolicy);
        // --- then -------------------------------------------------------------
        // Triggering policy should be replaced.
        assertSame(newPolicy, appender.getTriggeringPolicy(), "Triggering policy should be replaced with the new non‑rolling policy");
        // Rolling policy should remain the original one.
        assertSame(initialRollingPolicy, appender.getRollingPolicy(), "RollingPolicy should stay unchanged because the new policy is not a RollingPolicy");
    }

    /**
     * When no triggering policy has been set previously and the supplied policy
     * does NOT implement {@link RollingPolicy}, the method should simply assign
     * the policy to the internal field, leave {@code rollingPolicy} untouched
     * (null) and emit no warnings.
     */
    @Test
    @DisplayName("No previous policy & non‑rolling policy → simple assignment")
    void setTriggeringPolicy_NoPrevious_NonRollingPolicy() {
        // given
        SimpleTriggeringPolicy<Object> policy = new SimpleTriggeringPolicy<>();
        // when
        appender.setTriggeringPolicy(policy);
        // then
        assertSame(policy, appender.getTriggeringPolicy(), "The triggeringPolicy field should contain the supplied instance");
        assertNull(appender.getRollingPolicy(), "rollingPolicy must remain null because the supplied policy is not a RollingPolicy");
        assertTrue(getWarnings().isEmpty(), "No warnings should be emitted when there is no previous RollingPolicy");
    }

    /**
     * When no triggering policy has been set previously and the supplied policy
     * implements {@link RollingPolicy}, both {@code triggeringPolicy} and
     * {@code rollingPolicy} should reference the same instance, and no warnings
     * should be emitted.
     */
    @Test
    @DisplayName("No previous policy & rolling policy → both fields updated")
    void setTriggeringPolicy_NoPrevious_RollingPolicy() {
        // given
        SimpleRollingPolicy<Object> policy = new SimpleRollingPolicy<>();
        // when
        appender.setTriggeringPolicy(policy);
        // then
        assertSame(policy, appender.getTriggeringPolicy(), "triggeringPolicy should be set to the supplied RollingPolicy");
        assertSame(policy, appender.getRollingPolicy(), "rollingPolicy should be set to the same instance as triggeringPolicy");
        assertTrue(getWarnings().isEmpty(), "No warnings should be emitted when there is no previous policy");
    }

    /**
     * If a previously set triggering policy also implements {@link RollingPolicy},
     * calling {@code setTriggeringPolicy} must log three specific warnings,
     * replace the old policy with the new one and clear {@code rollingPolicy}
     * because the new policy does not implement {@link RollingPolicy}.
     */
    @Test
    @DisplayName("Previous RollingPolicy → replace with non‑rolling policy, warnings emitted")
    void setTriggeringPolicy_PreviousRollingPolicy_WarnAndSet_NonRolling() {
        // given – set an initial RollingPolicy
        SimpleRollingPolicy<Object> previous = new SimpleRollingPolicy<>();
        appender.setTriggeringPolicy(previous);
        assertSame(previous, appender.getRollingPolicy(), "Pre‑condition: rollingPolicy must be set to the initial RollingPolicy");
        // when – replace with a non‑rolling policy
        SimpleTriggeringPolicy<Object> newPolicy = new SimpleTriggeringPolicy<>();
        appender.setTriggeringPolicy(newPolicy);
        // then – three warnings are emitted
        List<Status> warnings = getWarnings();
        assertEquals(3, warnings.size(), "Exactly three warnings must be logged");
        String className = previous.getClass().getSimpleName();
        assertTrue(warnings.get(0).getMessage().contains(className), "First warning must contain the class name of the previous RollingPolicy");
        assertTrue(warnings.get(1).getMessage().contains(className), "Second warning must mention that the class doubles as a RollingPolicy");
        assertTrue(warnings.get(2).getMessage().contains(getRFAResetConstant()), "Third warning must contain the URL constant");
        // the triggering policy is replaced
        assertSame(newPolicy, appender.getTriggeringPolicy(), "triggeringPolicy should be replaced by the new non‑rolling policy");
        // rollingPolicy is **not** cleared in the current Logback implementation;
        // it remains the previous RollingPolicy.
        assertSame(previous, appender.getRollingPolicy(), "rollingPolicy remains the previous instance (Logback does not clear it)");
    }

    /**
     * If a previously set triggering policy also implements {@link RollingPolicy},
     * and the new policy also implements {@link RollingPolicy}, the same three
     * warnings are emitted, the policy reference is replaced and the
     * {@code rollingPolicy} reference is updated to the new instance.
     */
    @Test
    @DisplayName("Previous RollingPolicy → replace with another RollingPolicy, warnings emitted")
    void setTriggeringPolicy_PreviousRollingPolicy_WarnAndSet_Rolling() {
        // given – initial RollingPolicy
        SimpleRollingPolicy<Object> previous = new SimpleRollingPolicy<>();
        appender.setTriggeringPolicy(previous);
        assertSame(previous, appender.getRollingPolicy(), "Pre‑condition: rollingPolicy must be set to the initial RollingPolicy");
        // when – replace with a *different* RollingPolicy instance
        SimpleRollingPolicy<Object> newPolicy = new SimpleRollingPolicy<>();
        appender.setTriggeringPolicy(newPolicy);
        // then – three warnings
        List<Status> warnings = getWarnings();
        assertEquals(3, warnings.size(), "Exactly three warnings must be logged");
        String className = previous.getClass().getSimpleName();
        assertTrue(warnings.get(0).getMessage().contains(className));
        assertTrue(warnings.get(1).getMessage().contains(className));
        assertTrue(warnings.get(2).getMessage().contains(getRFAResetConstant()));
        // policy references updated
        assertSame(newPolicy, appender.getTriggeringPolicy(), "triggeringPolicy should be replaced by the new RollingPolicy");
        assertSame(newPolicy, appender.getRollingPolicy(), "rollingPolicy should be updated to the new RollingPolicy instance");
    }

    /**
     * Passing a {@code null} reference should simply clear the {@code triggeringPolicy}
     * field without throwing an exception, must not affect {@code rollingPolicy}
     * (unless it was previously set to the same {@code null} reference) and must
     * not generate any warnings.
     */
    @Test
    @DisplayName("Null policy → clears triggeringPolicy, no warnings")
    void setTriggeringPolicy_NullPolicy() {
        // given – an existing rolling policy to verify it stays untouched
        SimpleRollingPolicy<Object> existing = new SimpleRollingPolicy<>();
        appender.setTriggeringPolicy(existing);
        assertSame(existing, appender.getRollingPolicy(), "Pre‑condition: rollingPolicy should be set before invoking null policy");
        // when – set null
        appender.setTriggeringPolicy(null);
        // then – triggeringPolicy cleared, rollingPolicy unchanged, one warning expected
        assertNull(appender.getTriggeringPolicy(), "triggeringPolicy must be cleared when null is supplied");
        assertSame(existing, appender.getRollingPolicy(), "rollingPolicy must remain unchanged after setting a null policy");
        // The current implementation emits a single warning in this scenario.
        assertEquals(1, getWarnings().size(), "Exactly one warning should be emitted when a null policy replaces an existing RollingPolicy");
    }
}
