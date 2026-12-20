package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;
    private TimeBasedRollingPolicy<Object> mockTbrp;
    private FileNamePattern mockFileNamePattern;
    private FileNamePattern mockFileNamePatternWithoutCompSuffix;
    private RollingCalendar mockRollingCalendar;
    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() throws Exception {
        // Create the policy instance
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // Mock the required collaborators (concrete classes – allowed by the rules)
        mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        mockFileNamePattern = Mockito.mock(FileNamePattern.class);
        mockFileNamePatternWithoutCompSuffix = Mockito.mock(FileNamePattern.class);
        mockRollingCalendar = Mockito.mock(RollingCalendar.class);
        mockContext = Mockito.mock(Context.class);
        mockStatusManager = Mockito.mock(StatusManager.class);

        // Wire the context – needed for addInfo / addError calls
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        policy.setContext(mockContext);

        // Prepare the TimeBasedRollingPolicy mock so that the policy can read the fields it needs
        // The fields are package‑private in the real class; we set them via reflection.
        setField(mockTbrp, "fileNamePattern", mockFileNamePattern);
        setField(mockTbrp, "fileNamePatternWithoutCompSuffix", mockFileNamePatternWithoutCompSuffix);
        setField(mockTbrp, "rc", mockRollingCalendar);

        // Attach the mocked rolling policy to the policy under test
        policy.setTimeBasedRollingPolicy(mockTbrp);
    }

    /**
     * Helper to inject a value into a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to read a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testStartWithIntegerTokenAddsErrorAndDoesNotStart() throws Exception {
        // Configure the fileNamePattern mock to claim it contains an integer token
        Mockito.when(mockFileNamePattern.hasIntegerTokenCOnverter()).thenReturn(true);

        // Invoke start()
        policy.start();

        // The policy must not be marked as started
        assertFalse("Policy should not be started when pattern contains %i", policy.isStarted());

        // ArchiveRemover must remain null
        assertNull("ArchiveRemover must be null on error path", policy.getArchiveRemover());

        // Verify that an error was added to the context's status manager
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce())
                .add(Mockito.argThat(status ->
                        status.getMessage().contains("contains an integer token converter")));
    }

    @Test
    public void testStartWithoutIntegerTokenInitializesArchiveRemoverAndStarts() throws Exception {
        // Configure the pattern mock to report no integer token
        Mockito.when(mockFileNamePattern.hasIntegerTokenCOnverter()).thenReturn(false);

        // The archive remover constructor will be called – we let it run (it only stores the args)
        // No need to stub further behaviour.

        // Invoke start()
        policy.start();

        // Policy must be started
        assertTrue("Policy should be started when pattern is valid", policy.isStarted());

        // ArchiveRemover must be created
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("ArchiveRemover must be instantiated", remover);
        assertThat(remover, instanceOf(TimeBasedArchiveRemover.class));
    }

    @Test
    public void testIsTriggeringEventWhenTimeElapsedReturnsTrueAndSetsElapsedFileName() throws Exception {
        // Ensure start() succeeded so that internal state (atomicNextCheck) is initialized
        Mockito.when(mockFileNamePattern.hasIntegerTokenCOnverter()).thenReturn(false);
        policy.start();

        // Force the atomicNextCheck to a past value (e.g., 0) so that the current time is always >= nextCheck
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        atomicNextCheck.set(0L);

        // Set a known dateInCurrentPeriod (used later for conversion)
        Instant knownInstant = Instant.parse("2023-01-01T00:00:00Z");
        setField(policy, "dateInCurrentPeriod", knownInstant);

        // Mock the conversion of the elapsed period to a file name
        String expectedFileName = "app-2023-01-01.log";
        Mockito.when(mockFileNamePatternWithoutCompSuffix.convert(knownInstant)).thenReturn(expectedFileName);

        // Set a deterministic current time (greater than atomicNextCheck)
        long now = System.currentTimeMillis();
        policy.setCurrentTime(now);

        // Call isTriggeringEvent – the file argument is irrelevant for this policy
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), new Object());

        // Verify that the method reports a trigger
        assertTrue("Trigger should be true when current time >= nextCheck", triggered);

        // Verify that the elapsed periods file name was stored
        assertEquals("Elapsed file name must match conversion result", expectedFileName, policy.getElapsedPeriodsFileName());

        // Verify that atomicNextCheck has been advanced (i.e., > now)
        long newNextCheck = atomicNextCheck.get();
        assertTrue("Next check must be in the future", newNextCheck > now);
    }

    @Test
    public void testIsTriggeringEventWhenNotElapsedReturnsFalse() throws Exception {
        // Ensure start() succeeded
        Mockito.when(mockFileNamePattern.hasIntegerTokenCOnverter()).thenReturn(false);
        policy.start();

        // Set atomicNextCheck to a future value
        AtomicLong atomicNextCheck = (AtomicLong) getField(policy, "atomicNextCheck");
        long future = System.currentTimeMillis() + 10_000L; // 10 seconds ahead
        atomicNextCheck.set(future);

        // Set current time to now (which is before future)
        policy.setCurrentTime(System.currentTimeMillis());

        // Call isTriggeringEvent – should be false
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), new Object());

        assertFalse("Trigger should be false when current time < nextCheck", triggered);
    }

    @Test
    public void testToStringReturnsClassName() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }
}
