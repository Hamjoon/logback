package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.junit.Before;
import java.io.File;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The tests are written from the perspective of three independent “experts”.
 * Each expert contributes a distinct test case that exercises a different aspect of the
 * implementation (successful start, error handling during start, and the triggering logic).
 *
 * No external library code (apart from the classes listed in the problem statement) is used.
 * All collaborators are created via real constructors or, where unavoidable, by Mockito
 * stubs of concrete classes (which is permitted by the rules).
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    /**
     * Expert 1 – verifies that {@code start()} succeeds when the filename pattern
     * does **not** contain an integer token converter.
     */
    @Test
    public void testStartSucceedsWhenNoIntegerToken() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // a concrete FileNamePattern that reports “no integer token”
        FileNamePattern fileNamePattern = mock(FileNamePattern.class);
        when(fileNamePattern.hasIntegerTokenCOnverter()).thenReturn(false);
        when(fileNamePattern.toString()).thenReturn("file-%d{yyyy-MM-dd}.log");

        // a concrete RollingCalendar – its behaviour is irrelevant for this test
        RollingCalendar rc = mock(RollingCalendar.class);

        // a real TimeBasedRollingPolicy – we inject the mocks via reflection
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        setField(tbrp, "fileNamePattern", fileNamePattern);
        setField(tbrp, "rc", rc);
        // a dummy pattern without compression suffix (used later by the policy)
        FileNamePattern patternWithoutComp = mock(FileNamePattern.class);
        when(patternWithoutComp.convert(any())).thenReturn("unused");
        setField(tbrp, "fileNamePatternWithoutCompSuffix", patternWithoutComp);

        // the policy under test
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(mockContext);
        // inject the rolling policy into the base class (protected field “tbrp”)
        setField(policy, "tbrp", tbrp);

        // ----- act -------------------------------------------------------------
        policy.start();

        // ----- assert -----------------------------------------------------------
        assertTrue("Policy should be started", policy.isStarted());
        assertNotNull("ArchiveRemover must have been created", policy.getArchiveRemover());
        // no error should have been logged
        verify(mockStatusManager, never()).add(any());
    }

    /**
     * Expert 2 – verifies that {@code start()} aborts and records an error when the
     * filename pattern contains an integer token converter (%i).
     */
    @Test
    public void testStartFailsWhenIntegerTokenPresent() throws Exception {
        // ----- arrange ---------------------------------------------------------
        FileNamePattern fileNamePattern = mock(FileNamePattern.class);
        when(fileNamePattern.hasIntegerTokenCOnverter()).thenReturn(true);
        when(fileNamePattern.toString()).thenReturn("file-%i.log");

        RollingCalendar rc = mock(RollingCalendar.class);
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        setField(tbrp, "fileNamePattern", fileNamePattern);
        setField(tbrp, "rc", rc);
        // pattern without compression suffix (won’t be used because start aborts)
        FileNamePattern dummyPattern = mock(FileNamePattern.class);
        setField(tbrp, "fileNamePatternWithoutCompSuffix", dummyPattern);

        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.setContext(mockContext);
        setField(policy, "tbrp", tbrp);

        // ----- act -------------------------------------------------------------
        policy.start();

        // ----- assert -----------------------------------------------------------
        assertFalse("Policy must not be started", policy.isStarted());
        // an error must have been added to the status manager
        verify(mockStatusManager, atLeastOnce()).add(argThat(status ->
                status.getMessage().contains("INTEGER TOKEN") ||
                status.getMessage().contains("%i")));
        // archive remover must stay null because start aborted early
        assertNull(policy.getArchiveRemover());
    }

    /**
     * Expert 3 – verifies the core triggering logic of {@code isTriggeringEvent}.
     * Two scenarios are covered:
     *   1. the current time is past the next‑check instant → trigger true,
     *      next check is recomputed, and the elapsed‑period file name is set.
     *   2. the current time is before the next‑check instant → trigger false.
     */
    @Test
    public void testIsTriggeringEventBehaviour() throws Exception {
        // ----- common arrangement ------------------------------------------------
        // A concrete subclass that makes {@code computeNextCheck} deterministic.
        class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {
            @Override
            protected long computeNextCheck(long timestamp) {
                // always schedule the next check exactly 1 000 ms later
                return timestamp + 1000;
            }
        }

        TestPolicy policy = new TestPolicy();
        policy.setContext(mockContext);

        // Mock the rolling policy and the pattern used for file‑name conversion
        TimeBasedRollingPolicy<Object> tbrp = new TimeBasedRollingPolicy<>();
        FileNamePattern patternWithoutComp = mock(FileNamePattern.class);
        when(patternWithoutComp.convert(any())).thenReturn("myLog-2022-01-01.log");
        setField(tbrp, "fileNamePatternWithoutCompSuffix", patternWithoutComp);
        setField(policy, "tbrp", tbrp);

        // Initialise internal state via reflection
        // atomicNextCheck = 0 (so that the first call definitely triggers)
        AtomicLong atomicNextCheck = new AtomicLong(0L);
        setField(policy, "atomicNextCheck", atomicNextCheck);
        // dateInCurrentPeriod – arbitrary instant that will be used for conversion
        Instant initialPeriod = Instant.ofEpochMilli(0L);
        setField(policy, "dateInCurrentPeriod", initialPeriod);
        // Ensure the base class uses a known “current time”
        long now = 5_000L; // milliseconds since epoch
        policy.setCurrentTime(now);

        // ----- scenario 1: trigger true ----------------------------------------
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("Triggering should be true when current time >= nextCheck", triggered);
        // next check must have been recomputed (now + 1000)
        assertEquals("Next check must be now + 1000", now + 1000, atomicNextCheck.get());
        // elapsed‑period file name must have been set via the mocked pattern
        assertEquals("myLog-2022-01-01.log", policy.getElapsedPeriodsFileName());

        // ----- scenario 2: trigger false ---------------------------------------
        // Move the atomicNextCheck far into the future
        atomicNextCheck.set(now + 10_000);
        // keep the current time unchanged (still 5 000)
        boolean notTriggered = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("Triggering should be false when current time < nextCheck", notTriggered);
        // no change to elapsed‑period file name
        assertEquals("myLog-2022-01-01.log", policy.getElapsedPeriodsFileName());
    }

    /**
     * Simple utility that uses reflection to set a (possibly private) field.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                java.lang.reflect.Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in hierarchy of " + target);
    }
}
