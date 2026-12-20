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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.FileAppender;
import java.lang.reflect.Field;
import ch.qos.logback.core.rolling.helper.CompressionMode;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_setRollingPolicy_Test {

    private RollingFileAppender<Object> appender;

    private Context context;

    /**
     * Simple rolling policy that does NOT implement TriggeringPolicy.
     */
    static class SimpleRollingPolicy implements RollingPolicy {

        // LifeCycle methods
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        // RollingPolicy specific methods
        @Override
        public void setParent(FileAppender<?> parent) {
        }

//         @Override
//         public FileAppender<?> getParent() {
//             return null;
//         }

        @Override
        public void rollover() {
        }

        // Required by RollingPolicy in newer Logback versions
        @Override
        public CompressionMode getCompressionMode() {
            return null;
        }

        // New abstract method in RollingPolicy (added in recent Logback versions)
        @Override
        public String getActiveFileName() {
            return null;
        }
    }

    /**
     * Composite policy that implements both RollingPolicy and TriggeringPolicy.
     */
//     static class CompositePolicy implements RollingPolicy, TriggeringPolicy<Object> {

        // LifeCycle methods
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        // RollingPolicy methods
        // Use a raw type to avoid the erasure clash between the two setParent signatures
        public void setParent(FileAppender parent) {
        }

//         @Override
//         public FileAppender<?> getParent() {
//             return null;
//         }

        @Override
        public void rollover() {
        }

        @Override
        public CompressionMode getCompressionMode() {
            return null;
        }

        // New abstract method in RollingPolicy
        @Override
        public String getActiveFileName() {
            return null;
        }

        // TriggeringPolicy methods
//         @Override
//         public boolean isTriggeringEvent(FileAppender<Object> appender, Object event) {
//             return false;
//         }
        // The setParent method above also satisfies TriggeringPolicy's setParent,
        // so we do not declare another one here.
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh appender and a fresh context for every test
        context = new ContextBase();
        appender = new RollingFileAppender<>();
        appender.setContext(context);
    }

    /**
     * Returns the number of WARN statuses added after the given {@code before} snapshot.
     */
    private long countNewWarnings(List<Status> before) {
        StatusManager sm = context.getStatusManager();
        List<Status> after = sm.getCopyOfStatusList();
        return after.stream().filter(s -> s.getLevel() == Status.WARN).skip(before.size()).count();
    }

    /**
     * Returns true if any of the new WARN messages contain the given fragment.
     */
    private boolean anyNewWarnContains(List<Status> before, String fragment) {
        StatusManager sm = context.getStatusManager();
        List<Status> after = sm.getCopyOfStatusList();
        return after.stream().skip(before.size()).filter(s -> s.getLevel() == Status.WARN).anyMatch(s -> s.getMessage() != null && s.getMessage().contains(fragment));
    }

    /**
     * When the previously set rolling policy also implements {@link TriggeringPolicy},
     * {@code setRollingPolicy} must emit three WARN messages explaining the situation.
     */
    @Test
    void whenPreviousPolicyIsTriggeringPolicy_thenWarningsAreEmitted() {
        // ----- given -----
        // a previous policy that is both a RollingPolicy and a TriggeringPolicy
        RollingPolicy previous = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        // set it – this also sets the triggeringPolicy field internally
        appender.setRollingPolicy(previous);
        // capture the status list before the call (should be empty)
        StatusManager sm = context.getStatusManager();
        List<Status> before = sm.getCopyOfStatusList();
        // a new (plain) rolling policy to replace the previous one
        RollingPolicy newPolicy = mock(RollingPolicy.class);
        // ----- when -----
        appender.setRollingPolicy(newPolicy);
        // ----- then -----
        // the new policy is stored
        assertSame(newPolicy, appender.getRollingPolicy(), "RollingPolicy should be replaced by the new instance");
        // three WARN statuses must have been added
        List<Status> after = sm.getCopyOfStatusList();
        long newWarnings = after.stream().filter(s -> s.getLevel() == Status.WARN).count();
        assertEquals(3, newWarnings, "Exactly three WARN messages are expected when the previous policy is a TriggeringPolicy");
        // optional: verify that the warning messages contain expected fragments
        boolean containsClassName = after.stream().anyMatch(s -> s.getMessage() != null && s.getMessage().contains("was already set."));
        boolean containsNote = after.stream().anyMatch(s -> s.getMessage() != null && s.getMessage().contains("doubles as a TriggeringPolicy"));
        // obtain the private constant via reflection
        Field f = RollingFileAppender.class.getDeclaredField("RFA_RESET_RP_OR_TP");
        f.setAccessible(true);
        String url = (String) f.get(null);
        boolean containsUrl = after.stream().anyMatch(s -> s.getMessage() != null && s.getMessage().contains(url));
        assertTrue(containsClassName, "Warning about already set policy should be present");
        assertTrue(containsNote, "Warning about doubling as TriggeringPolicy should be present");
        assertTrue(containsUrl, "Warning with reference URL should be present");
    }

    /**
     * When the supplied rolling policy also implements {@link TriggeringPolicy},
     * the appender must store it as its triggering policy as well.
     */
    @Test
    void whenNewPolicyIsTriggeringPolicy_thenTriggeringPolicyIsSet() {
        // ----- given -----
        RollingPolicy tpPolicy = mock(RollingPolicy.class, withSettings().extraInterfaces(TriggeringPolicy.class));
        // ----- when -----
        appender.setRollingPolicy(tpPolicy);
        // ----- then -----
        assertSame(tpPolicy, appender.getRollingPolicy(), "RollingPolicy should be the instance we supplied");
        // the triggeringPolicy field should now reference the same object
        assertSame(tpPolicy, appender.getTriggeringPolicy(), "TriggeringPolicy should be set to the supplied policy when it implements TriggeringPolicy");
    }

    @Test
    void noExistingPolicy_newSimplePolicy_noWarnings_triggeringPolicyRemainsNull() {
        // ----- given -----
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        SimpleRollingPolicy newPolicy = new SimpleRollingPolicy();
        // ----- when -----
        appender.setRollingPolicy(newPolicy);
        // ----- then -----
        assertSame(newPolicy, appender.getRollingPolicy(), "RollingPolicy should be set to the SimpleRollingPolicy instance");
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should remain null when the new policy does not implement it");
        assertEquals(0, countNewWarnings(before), "No WARN messages should be emitted when there was no previous policy");
    }

    @Test
    void existingTriggeringPolicy_newSimplePolicy_threeWarnings_triggeringPolicyUnchanged() {
        // ----- given -----
        // implements TriggeringPolicy
        CompositePolicy previous = new CompositePolicy();
        // sets both fields
        appender.setRollingPolicy(previous);
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        SimpleRollingPolicy newPolicy = new SimpleRollingPolicy();
        // ----- when -----
        appender.setRollingPolicy(newPolicy);
        // ----- then -----
        assertSame(newPolicy, appender.getRollingPolicy(), "RollingPolicy should be replaced by the new SimpleRollingPolicy");
        assertSame(previous, appender.getTriggeringPolicy(), "TriggeringPolicy should stay pointing to the previous CompositePolicy");
        assertEquals(3, countNewWarnings(before), "Three WARN messages are expected because the previous policy was a TriggeringPolicy");
    }

    @Test
    void noExistingPolicy_newCompositePolicy_noWarnings_triggeringPolicySet() {
        // ----- given -----
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        CompositePolicy newPolicy = new CompositePolicy();
        // ----- when -----
        appender.setRollingPolicy(newPolicy);
        // ----- then -----
        assertSame(newPolicy, appender.getRollingPolicy(), "RollingPolicy should be set to the CompositePolicy instance");
        assertSame(newPolicy, appender.getTriggeringPolicy(), "TriggeringPolicy should be set to the same CompositePolicy instance");
        assertEquals(0, countNewWarnings(before), "No WARN messages should be emitted when there was no previous policy");
    }

    @Test
    void existingTriggeringPolicy_newCompositePolicy_threeWarnings_triggeringPolicyUpdated() {
        // ----- given -----
        CompositePolicy previous = new CompositePolicy();
        // sets both fields
        appender.setRollingPolicy(previous);
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        CompositePolicy newPolicy = new CompositePolicy();
        // ----- when -----
        appender.setRollingPolicy(newPolicy);
        // ----- then -----
        assertSame(newPolicy, appender.getRollingPolicy(), "RollingPolicy should be replaced by the new CompositePolicy");
        assertSame(newPolicy, appender.getTriggeringPolicy(), "TriggeringPolicy should be updated to the new CompositePolicy");
        assertEquals(3, countNewWarnings(before), "Three WARN messages are expected because the previous policy was a TriggeringPolicy");
    }

    @Test
    void existingNonTriggeringPolicy_newSimplePolicy_noWarnings_triggeringPolicyUnchanged() {
        // ----- given -----
        // does NOT implement TriggeringPolicy
        RollingPolicy previous = mock(RollingPolicy.class);
        appender.setRollingPolicy(previous);
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        SimpleRollingPolicy newPolicy = new SimpleRollingPolicy();
        // ----- when -----
        appender.setRollingPolicy(newPolicy);
        // ----- then -----
        assertSame(newPolicy, appender.getRollingPolicy(), "RollingPolicy should be replaced by the new SimpleRollingPolicy");
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should remain null because neither policy implements it");
        assertEquals(0, countNewWarnings(before), "No WARN messages should be emitted when previous policy is not a TriggeringPolicy");
    }

    @Test
    void existingNonTriggeringPolicy_newCompositePolicy_noWarnings_triggeringPolicySet() {
        // ----- given -----
        RollingPolicy previous = mock(RollingPolicy.class);
        appender.setRollingPolicy(previous);
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        CompositePolicy newPolicy = new CompositePolicy();
        // ----- when -----
        appender.setRollingPolicy(newPolicy);
        // ----- then -----
        assertSame(newPolicy, appender.getRollingPolicy(), "RollingPolicy should be replaced by the CompositePolicy");
        assertSame(newPolicy, appender.getTriggeringPolicy(), "TriggeringPolicy should be set to the new CompositePolicy");
        assertEquals(0, countNewWarnings(before), "No WARN messages should be emitted because previous policy was not a TriggeringPolicy");
    }

    @Test
    void noExistingPolicy_newNull_noWarnings_bothFieldsNull() {
        // ----- given -----
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        // ----- when -----
        appender.setRollingPolicy(null);
        // ----- then -----
        assertNull(appender.getRollingPolicy(), "RollingPolicy should be null after setting null with no previous policy");
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should remain null");
        assertEquals(0, countNewWarnings(before), "No WARN messages should be emitted when both old and new policies are null");
    }

    @Test
    void existingTriggeringPolicy_newNull_threeWarnings_triggeringPolicyUnchanged() {
        // ----- given -----
        CompositePolicy previous = new CompositePolicy();
        appender.setRollingPolicy(previous);
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        // ----- when -----
        appender.setRollingPolicy(null);
        // ----- then -----
        assertNull(appender.getRollingPolicy(), "RollingPolicy should be cleared (set to null)");
        assertSame(previous, appender.getTriggeringPolicy(), "TriggeringPolicy should stay pointing to the previous CompositePolicy");
        assertEquals(3, countNewWarnings(before), "Three WARN messages are expected because previous policy was a TriggeringPolicy");
    }

    @Test
    void existingNull_newNull_noWarnings_bothFieldsRemainNull() {
        // ----- given -----
        // No previous policy set
        List<Status> before = context.getStatusManager().getCopyOfStatusList();
        // ----- when -----
        appender.setRollingPolicy(null);
        // ----- then -----
        assertNull(appender.getRollingPolicy(), "RollingPolicy should remain null");
        assertNull(appender.getTriggeringPolicy(), "TriggeringPolicy should remain null");
        assertEquals(0, countNewWarnings(before), "No WARN messages should be emitted when both old and new policies are null");
    }
}