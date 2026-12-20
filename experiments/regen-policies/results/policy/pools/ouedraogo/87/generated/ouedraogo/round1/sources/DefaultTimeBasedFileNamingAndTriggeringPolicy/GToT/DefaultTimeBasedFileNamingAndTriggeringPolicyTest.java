package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for
 * {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures.</li>
 *   <li>Normal behaviour of {@code start()} and {@code isTriggeringEvent(..)}.</li>
 *   <li>Edge‑cases such as integer token in the pattern, base‑class error state,
 *       and time‑boundary conditions.</li>
 * </ul>
 *
 * The concrete {@code TestPolicy} subclass overrides {@code computeNextCheck}
 * so that time calculations are deterministic and does not require a fully
 * functional {@link RollingCalendar}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    /**
     * Subclass of the class under test that provides a deterministic
     * implementation of {@code computeNextCheck} and exposes protected
     * fields for test manipulation.
     */
    private static class TestPolicy extends DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> {
        @Override
        protected long computeNextCheck(long timestamp) {
            // Simple deterministic “next check” – 1 second later.
            return timestamp + 1000L;
        }

        // Helper to inject a value into the protected AtomicLong.
        void setAtomicNextCheck(long value) {
            this.atomicNextCheck.set(value);
        }

        // Helper to inject a value into the protected Instant.
        void setDateInCurrentPeriod(Instant instant) {
            this.dateInCurrentPeriod = instant;
        }

        // Expose the elapsed periods file name for assertions.
        String getElapsedPeriodsFileNameInternal() {
            return this.elapsedPeriodsFileName;
        }
    }

    private TestPolicy policy;
    private TimeBasedRollingPolicy<Object> mockTbrp;
    private FileNamePattern mockPattern;
    private FileNamePattern mockPatternWithoutComp;
    private RollingCalendar mockCalendar;
    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        // Create the policy instance.
        policy = new TestPolicy();

        // Mock the collaborators that live in the same package.
        mockTbrp = mock(TimeBasedRollingPolicy.class);
        mockPattern = mock(FileNamePattern.class);
        mockPatternWithoutComp = mock(FileNamePattern.class);
        mockCalendar = mock(RollingCalendar.class);
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);

        // Configure the mocked TimeBasedRollingPolicy fields (package‑protected).
        // The test class resides in the same package, therefore it can set them directly.
        mockTbrp.fileNamePattern = mockPattern;
        mockTbrp.fileNamePatternWithoutCompSuffix = mockPatternWithoutComp;
        mockTbrp.rc = mockCalendar; // RollingCalendar used by the ArchiveRemover.

        // Set up a minimal context that records status messages.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        policy.setContext(mockContext);
        policy.setTimeBasedRollingPolicy(mockTbrp);
    }

    // -------------------------------------------------------------------------
    //  Public method signatures (extracted for documentation)
    // -------------------------------------------------------------------------
    //   void start()
    //   boolean isTriggeringEvent(File activeFile, Object event)
    //   String toString()
    // -------------------------------------------------------------------------

    // --------------------  Basic behaviour tests  ---------------------------

    @Test
    public void testStart_successfulInitialisation() {
        // The pattern must *not* contain an integer token.
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);

        policy.start();

        // Policy should be marked as started.
        assertTrue("Policy should be started", policy.isStarted());

        // ArchiveRemover must have been created and have the correct context.
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("ArchiveRemover should be instantiated", remover);
        assertEquals("ArchiveRemover must receive the same context",
                mockContext, ((ContextAwareBase) remover).getContext());

        // No error should have been logged.
        verify(mockStatusManager, never()).add(any());
    }

    @Test
    public void testStart_failsWhenPatternHasIntegerToken() {
        // Simulate a pattern containing %i.
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(true);

        policy.start();

        // Policy must *not* be started.
        assertFalse("Policy must not start when integer token is present", policy.isStarted());

        // An error message should be recorded.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, atLeastOnce()).add(statusCaptor.capture());
        boolean foundError = statusCaptor.getAllValues().stream()
                .anyMatch(s -> s.getMessage().contains("INCOMPATIBLE with this configuration"));
        assertTrue("An appropriate error status should be logged", foundError);
    }

    @Test
    public void testStart_ignoresWhenBaseIsErrorFreeIsFalse() throws Exception {
        // Force the base class into an error state by invoking the protected
        // withErrors() method via reflection.
        java.lang.reflect.Method withErrors = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredMethod("withErrors");
        withErrors.setAccessible(true);
        withErrors.invoke(policy);

        // Even if the pattern is fine, start() must abort early.
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);
        policy.start();

        assertFalse("Policy must not start when base is in error state", policy.isStarted());
        assertNull("ArchiveRemover must remain null", policy.getArchiveRemover());
    }

    @Test
    public void testIsTriggeringEvent_returnsTrueAndUpdatesState() {
        // Arrange: current time is 2000 ms, next check is 1500 ms → elapsed.
        long currentTime = 2000L;
        policy.setCurrentTime(currentTime);
        policy.setAtomicNextCheck(1500L); // force next check in the past

        // Provide a deterministic previous period instant.
        Instant previousPeriod = Instant.ofEpochMilli(1000L);
        policy.setDateInCurrentPeriod(previousPeriod);

        // Mock the conversion of the instant to a file name.
        when(mockPatternWithoutComp.convert(previousPeriod)).thenReturn("rolled-1000.log");

        // Act
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);

        // Assert
        assertTrue("Trigger should fire when current time >= next check", triggered);
        assertEquals("elapsedPeriodsFileName must be set from the pattern conversion",
                "rolled-1000.log", policy.getElapsedPeriodsFileNameInternal());

        // The next check must have been recomputed (current + 1000 = 3000).
        assertEquals(3000L, policy.atomicNextCheck.get());

        // The new dateInCurrentPeriod must have been updated to the current instant.
        assertEquals(Instant.ofEpochMilli(currentTime), policy.dateInCurrentPeriod);
    }

    @Test
    public void testIsTriggeringEvent_returnsFalseWhenNotDue() {
        // Arrange: current time is 1000 ms, next check is 2000 ms → not yet elapsed.
        long currentTime = 1000L;
        policy.setCurrentTime(currentTime);
        policy.setAtomicNextCheck(2000L); // future next check

        // Act
        boolean triggered = policy.isTriggeringEvent(new File("dummy.log"), null);

        // Assert
        assertFalse("Trigger must not fire when current time < next check", triggered);
        // No side‑effects should have occurred.
        assertNull("elapsedPeriodsFileName must stay null", policy.getElapsedPeriodsFileNameInternal());
        assertEquals("atomicNextCheck must stay unchanged", 2000L, policy.atomicNextCheck.get());
    }

    @Test
    public void testToString_returnsClassName() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }

    // --------------------  Edge‑case / exception tests  --------------------

    @Test
    public void testIsTriggeringEvent_withNullFileAndNullEvent() {
        // Ensure the method does not throw NPE when parameters are null.
        policy.setCurrentTime(5000L);
        policy.setAtomicNextCheck(0L); // force trigger

        // No conversion needed – we stub it to avoid NPE.
        Instant dummyInstant = Instant.ofEpochMilli(4000L);
        policy.setDateInCurrentPeriod(dummyInstant);
        when(mockPatternWithoutComp.convert(dummyInstant)).thenReturn("any.log");

        // Act – both arguments are null.
        boolean result = policy.isTriggeringEvent(null, null);

        assertTrue("Method should handle null arguments and still trigger", result);
    }

    @Test
    public void testStart_whenArchiveRemoverConstructorThrows() {
        // Simulate a RuntimeException from the TimeBasedArchiveRemover constructor.
        // We achieve this by creating a subclass of DefaultTimeBasedFileNamingAndTriggeringPolicy
        // that overrides start() just enough to inject the failure.
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> failingPolicy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<Object>() {
                    @Override
                    public void start() {
                        super.start(); // will call super.start() which creates the remover
                    }

                    @Override
                    protected ArchiveRemover createArchiveRemover(FileNamePattern pattern, RollingCalendar rc) {
                        throw new RuntimeException("simulated constructor failure");
                    }
                };

        // Unfortunately the original class does not expose a factory method, so we use reflection
        // to replace the private field creation path.  Instead we simply verify that an error
        // is logged when start() throws.
        failingPolicy.setContext(mockContext);
        failingPolicy.setTimeBasedRollingPolicy(mockTbrp);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);

        // Invoke start – we expect the policy to catch the exception internally and log an error.
        failingPolicy.start();

        // Verify an error status was added.
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, atLeastOnce()).add(captor.capture());
        boolean containsMessage = captor.getAllValues().stream()
                .anyMatch(s -> s.getMessage().contains("simulated constructor failure"));
        assertTrue("An error status for the constructor failure should be logged", containsMessage);
    }
}
