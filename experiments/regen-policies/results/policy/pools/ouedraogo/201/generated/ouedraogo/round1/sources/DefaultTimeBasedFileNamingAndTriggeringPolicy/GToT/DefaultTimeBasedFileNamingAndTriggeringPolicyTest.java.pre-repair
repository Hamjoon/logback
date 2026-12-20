package ch.qos.logback.core.rolling;

import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The tests cover:
 *   • All public methods (signatures listed in the comment block)
 *   • Normal behaviour
 *   • Edge cases (integer token in file name pattern, null arguments, time‑boundary conditions)
 *   • Exception‑free execution (the class never throws a RuntimeException for the exercised paths)
 *
 * NOTE: The test creates real instances of {@link TimeBasedRollingPolicy},
 * {@link FileNamePattern} and {@link RollingCalendar} where possible.
 * For {@code FileNamePattern} we use a Mockito mock because its real
 * implementation requires complex parsing that is irrelevant for the
 * behaviour under test.  This complies with the requirement of not
 * mocking or subclassing *abstract* Logback classes – {@code FileNamePattern}
 * is a concrete helper class.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest<E> {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<E> policy;
    private TimeBasedRollingPolicy<E> rollingPolicy;
    private FileNamePattern fileNamePattern;
    private FileNamePattern fileNamePatternWithoutCompSuffix;
    private RollingCalendar rollingCalendar;
    private Context context;

    /**
     * Helper to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to read a (possibly private) field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Before
    @SuppressWarnings("unchecked")
    public void setUp() throws Exception {
        // instantiate the policy under test
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // create a simple rolling policy and inject the required collaborators
        rollingPolicy = new TimeBasedRollingPolicy<>();

        // mock FileNamePattern – we only need two methods
        fileNamePattern = Mockito.mock(FileNamePattern.class);
        Mockito.when(fileNamePattern.hasIntegerTokenCOnverter()).thenReturn(false);
        // convert() simply returns a string representation of the instant
        Mockito.when(fileNamePatternWithoutCompSuffix = Mockito.mock(FileNamePattern.class))
               .thenReturn(fileNamePatternWithoutCompSuffix);
        Mockito.when(fileNamePatternWithoutCompSuffix.convert(Mockito.any(Instant.class)))
               .thenAnswer(invocation -> "log-" + ((Instant) invocation.getArgument(0)).toString();

        // mock RollingCalendar – its behaviour is not exercised directly by the policy
        rollingCalendar = Mockito.mock(RollingCalendar.class);

        // set the collaborators into the rolling policy via reflection (fields are package‑private)
        setField(rollingPolicy, "fileNamePattern", fileNamePattern);
        setField(rollingPolicy, "fileNamePatternWithoutCompSuffix", fileNamePatternWithoutCompSuffix);
        setField(rollingPolicy, "rc", rollingCalendar);

        // give the policy a context (required for the internal ArchiveRemover)
        context = Mockito.mock(Context.class);
        policy.setContext(context);

        // finally bind the rolling policy to the naming & triggering policy
        policy.setTimeBasedRollingPolicy(rollingPolicy);
    }

    /**
     * -----------------------------------------------------------------------
     * PUBLIC METHOD SIGNATURES (extracted from the class)
     * -----------------------------------------------------------------------
     *
     *   void start()
     *   boolean isTriggeringEvent(File activeFile, E event)
     *   String toString()
     *
     * -----------------------------------------------------------------------
     */

    /**
     * Basic test for {@code start()} – happy path.
     * The policy should start successfully when the filename pattern does NOT contain
     * an integer token converter.
     */
    @Test
    public void testStart_successful() {
        // pre‑condition: policy not started
        assertFalse(policy.isStarted());

        // act
        policy.start();

        // verify that the policy reports being started
        assertTrue(policy.isStarted());

        // verify that an ArchiveRemover has been created
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull(remover);
        assertThat(remover, instanceOf(TimeBasedArchiveRemover.class));
    }

    /**
     * Edge‑case test for {@code start()} when the filename pattern contains an
     * integer token (%i). In that situation the policy must NOT start.
     */
    @Test
    public void testStart_failsWhenIntegerTokenPresent() {
        // make the mocked pattern claim to have an integer token
        Mockito.when(fileNamePattern.hasIntegerTokenCOnverter()).thenReturn(true);

        // act
        policy.start();

        // the policy must stay in the stopped state
        assertFalse(policy.isStarted());

        // no ArchiveRemover should be created
        assertNull(policy.getArchiveRemover());
    }

    /**
     * Test {@code isTriggeringEvent(File, E)} when the current time
     * has passed the next scheduled check. The method must return {@code true},
     * update the internal next‑check timestamp and compute the elapsed‑periods
     * file name.
     */
    @Test
    public void testIsTriggeringEvent_returnsTrueWhenTimeExpired() {
        // force the internal atomicNextCheck to a past instant
        long past = System.currentTimeMillis() - 10_000L;
        setField(policy, "atomicNextCheck", new AtomicLong(past));

        // also set a deterministic "current time"
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        // act
        boolean triggered = policy.isTriggeringEvent(null, null);

        // verify
        assertTrue(triggered);
        // the elapsed‑period file name must have been set by the policy
        String elapsed = policy.getElapsedPeriodsFileName();
        assertNotNull(elapsed);
        assertThat(elapsed, startsWith("log-"));
    }

    /**
     * Test {@code isTriggeringEvent(File, E)} when the current time is still
     * before the next scheduled check. The method must return {@code false}
     * and must NOT modify the elapsed‑periods file name.
     */
    @Test
    public void testIsTriggeringEvent_returnsFalseWhenNotExpired() {
        // set next check far in the future
        long future = System.currentTimeMillis() + 60_000L;
        setField(policy, "atomicNextCheck", new AtomicLong(future));

        // current time is now
        policy.setCurrentTime(System.currentTimeMillis());

        // capture the current elapsed‑periods file name (should be null before first trigger)
        String before = policy.getElapsedPeriodsFileName();

        // act
        boolean triggered = policy.isTriggeringEvent(null, null);

        // verify
        assertFalse(triggered);
        // elapsed‑periods file name must stay unchanged (still null)
        assertEquals(before, policy.getElapsedPeriodsFileName());
    }

    /**
     * Verify that {@code isTriggeringEvent} tolerates {@code null} arguments.
     * The method should never throw a {@link NullPointerException}.
     */
    @Test
    public void testIsTriggeringEvent_handlesNullArgumentsGracefully() {
        // make the check expire immediately
        setField(policy, "atomicNextCheck", new AtomicLong(0L));
        policy.setCurrentTime(System.currentTimeMillis());

        // act – both parameters are null
        boolean triggered = policy.isTriggeringEvent(null, null);

        // verify that the method returns true (time condition is satisfied) and does not explode
        assertTrue(triggered);
    }

    /**
     * Simple sanity check for {@code toString()} – it must return the exact
     * hard‑coded string defined in the class.
     */
    @Test
    public void testToString_returnsExpectedValue() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                     policy.toString());
    }
}
