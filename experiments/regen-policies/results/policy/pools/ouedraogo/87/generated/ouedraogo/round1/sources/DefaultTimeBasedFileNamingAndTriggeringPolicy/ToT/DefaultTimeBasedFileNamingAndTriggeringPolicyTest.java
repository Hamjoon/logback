package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;
    private TimeBasedRollingPolicy<Object> tbrpMock;
    private FileNamePattern fileNamePatternMock;
    private FileNamePattern fileNamePatternWithoutCompSuffixMock;
    private RollingCalendar rcMock;
    private Context contextMock;

    @Before
    @SuppressWarnings("unchecked")
    public void setUp() throws Exception {
        // create the policy under test
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // mocks for collaborators
        tbrpMock = Mockito.mock(TimeBasedRollingPolicy.class);
        fileNamePatternMock = Mockito.mock(FileNamePattern.class);
        fileNamePatternWithoutCompSuffixMock = Mockito.mock(FileNamePattern.class);
        rcMock = Mockito.mock(RollingCalendar.class);
        contextMock = Mockito.mock(Context.class);

        // inject the mocks into the rolling policy (package‑private fields, therefore we use reflection)
        java.lang.reflect.Field fPattern = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fPattern.setAccessible(true);
        fPattern.set(tbrpMock, fileNamePatternMock);

        java.lang.reflect.Field fPatternNoComp = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fPatternNoComp.setAccessible(true);
        fPatternNoComp.set(tbrpMock, fileNamePatternWithoutCompSuffixMock);

        java.lang.reflect.Field fRc = TimeBasedRollingPolicy.class.getDeclaredField("rc");
        fRc.setAccessible(true);
        fRc.set(tbrpMock, rcMock);

        // give the policy a context (required for the archive remover)
        policy.setContext(contextMock);

        // associate the mocked rolling policy with the policy under test
        policy.setTimeBasedRollingPolicy(tbrpMock);
    }

    /**
     * Verify that {@code start()} fails when the filename pattern contains an integer token
     * (i.e. %i). The policy must not become started and must log an error.
     */
    @Test
    public void start_ShouldNotStartWhenPatternHasIntegerToken() throws Exception {
        // arrange – the pattern reports that it contains an integer token
        Mockito.when(fileNamePatternMock.hasIntegerTokenCOnverter()).thenReturn(true);
        Mockito.when(fileNamePatternMock.toString()).thenReturn("mylog-%i.log");

        // act
        policy.start();

        // assert – the policy is not marked as started
        assertFalse("Policy must not be started when pattern contains %i", policy.isStarted());

        // the archive remover must not have been created
        assertNull("Archive remover must be null when start fails", policy.getArchiveRemover());
    }

    /**
     * Normal start – pattern does **not** contain an integer token, archive remover is created
     * and the policy becomes started.
     */
    @Test
    public void start_ShouldCreateArchiveRemoverAndMarkStartedWhenPatternIsValid() throws Exception {
        // arrange – a clean pattern (no integer token)
        Mockito.when(fileNamePatternMock.hasIntegerTokenCOnverter()).thenReturn(false);
        Mockito.when(fileNamePatternMock.toString()).thenReturn("mylog-%d{yyyy-MM-dd}.log");

        // act
        policy.start();

        // assert – policy is started
        assertTrue("Policy should be started with a valid pattern", policy.isStarted());

        // archive remover must be instantiated and have the same context as the policy
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("Archive remover must be created", remover);
        assertThat(remover, instanceOf(TimeBasedArchiveRemover.class));
        assertSame("Context of remover must be the same as the policy's context", policy.getContext(),
                ((TimeBasedArchiveRemover) remover).getContext());
    }

    /**
     * {@code isTriggeringEvent} returns {@code true} when the current time is greater than or
     * equal to the next scheduled check. It must also update {@code elapsedPeriodsFileName}
     * and the internal {@code atomicNextCheck}.
     */
    @Test
    public void isTriggeringEvent_ShouldReturnTrueAndUpdateStateWhenTimeExceeded() throws Exception {
        // arrange – start the policy with a valid pattern
        Mockito.when(fileNamePatternMock.hasIntegerTokenCOnverter()).thenReturn(false);
        policy.start();

        // force the next check to be in the past
        java.lang.reflect.Field fAtomicNextCheck = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        fAtomicNextCheck.setAccessible(true);
        AtomicLong atomicNextCheck = (AtomicLong) fAtomicNextCheck.get(policy);
        atomicNextCheck.set(1000L); // next check at 1 second

        // set current time to 2 seconds (greater than next check)
        policy.setCurrentTime(2000L);

        // mock the conversion of the instant to a file name
        Instant expectedInstant = Instant.ofEpochMilli(2000L);
        Mockito.when(fileNamePatternWithoutCompSuffixMock.convert(expectedInstant))
                .thenReturn("mylog-2020-01-01.log");

        // act
        boolean result = policy.isTriggeringEvent(new File("dummy.log"), new Object());

        // assert
        assertTrue("Triggering event must be true when current time >= next check", result);
        assertEquals("Elapsed periods file name must be set by the policy",
                "mylog-2020-01-01.log", policy.getElapsedPeriodsFileName());

        // the next check must have been recomputed (must be > current time)
        long newNextCheck = atomicNextCheck.get();
        assertThat("Next check must be recomputed to a value greater than current time",
                newNextCheck, greaterThan(2000L));
    }

    /**
     * {@code isTriggeringEvent} returns {@code false} when the current time is still before the
     * scheduled next check. No state must be changed.
     */
    @Test
    public void isTriggeringEvent_ShouldReturnFalseWhenTimeNotExceeded() throws Exception {
        // arrange – start the policy
        Mockito.when(fileNamePatternMock.hasIntegerTokenCOnverter()).thenReturn(false);
        policy.start();

        // set next check far in the future
        java.lang.reflect.Field fAtomicNextCheck = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("atomicNextCheck");
        fAtomicNextCheck.setAccessible(true);
        AtomicLong atomicNextCheck = (AtomicLong) fAtomicNextCheck.get(policy);
        atomicNextCheck.set(10_000L); // 10 seconds

        // current time is earlier
        policy.setCurrentTime(1_000L);

        // capture current elapsed file name (should be null before any trigger)
        String before = policy.getElapsedPeriodsFileName();

        // act
        boolean result = policy.isTriggeringEvent(new File("dummy.log"), new Object());

        // assert
        assertFalse("Triggering event must be false when current time < next check", result);
        assertEquals("Elapsed periods file name must stay unchanged", before, policy.getElapsedPeriodsFileName());
        assertEquals("Next check must stay unchanged", 10_000L, atomicNextCheck.get());
    }

    /**
     * The {@code toString()} implementation must return the fully‑qualified class name
     * as defined in the source.
     */
    @Test
    public void toString_ShouldReturnFullyQualifiedClassName() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }
}
