package ch.qos.logback.core.rolling;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefaultTimeBasedFileNamingAndTriggeringPolicyTest {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;
    private TimeBasedRollingPolicy<Object> tbrp;
    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() throws Exception {
        // Create a real policy instance (we will spy it later when needed)
        policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // Mock the Context and its StatusManager so we can verify error/info messages
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        policy.setContext(mockContext);

        // Create a real TimeBasedRollingPolicy instance and inject it via reflection
        tbrp = new TimeBasedRollingPolicy<>();
        // The fields `fileNamePattern` and `fileNamePatternWithoutCompSuffix` are package‑private
        // in the real Logback source. We set them via reflection to keep the test independent of
        // the actual visibility modifiers.
        Field fPattern = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fPattern.setAccessible(true);
        Field fPatternNoComp = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fPatternNoComp.setAccessible(true);
        // placeholders – will be replaced in each test as needed
        fPattern.set(tbrp, null);
        fPatternNoComp.set(tbrp, null);

        // Inject the rolling policy into the policy under test
        policy.setTimeBasedRollingPolicy(tbrp);
    }

    /**
     * Helper to set a private AtomicLong named "atomicNextCheck" in the base class.
     */
    private void setAtomicNextCheck(long value) throws Exception {
        Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
        atomicField.setAccessible(true);
        AtomicLong atomic = (AtomicLong) atomicField.get(policy);
        atomic.set(value);
    }

    /**
     * Helper to read the private field `elapsedPeriodsFileName`.
     */
    private String getElapsedPeriodsFileNameViaReflection() throws Exception {
        Field elapsedField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("elapsedPeriodsFileName");
        elapsedField.setAccessible(true);
        return (String) elapsedField.get(policy);
    }

    @Test
    public void start_whenFileNamePatternContainsIntegerToken_shouldAddErrorAndNotStart() throws Exception {
        // Mock a FileNamePattern that reports an integer token converter
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(true);
        // Inject the mocked pattern into the rolling policy
        Field fPattern = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fPattern.setAccessible(true);
        fPattern.set(tbrp, mockPattern);

        // Spy the policy to verify that addError is called
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spyPolicy = spy(policy);
        spyPolicy.start();

        // Verify that the policy did not start
        assertFalse("Policy should not be started when integer token is present", spyPolicy.isStarted());

        // Verify that an error message was added
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(spyPolicy).addError(captor.capture());
        String errorMsg = captor.getValue();
        assertThat(errorMsg, containsString("Filename pattern"));
        assertThat(errorMsg, containsString("%i"));
        assertThat(errorMsg, containsString("INCOMPATIBLE"));
    }

    @Test
    public void start_whenFileNamePatternIsValid_shouldCreateArchiveRemoverAndStart() throws Exception {
        // Mock a FileNamePattern that reports *no* integer token converter
        FileNamePattern mockPattern = mock(FileNamePattern.class);
        when(mockPattern.hasIntegerTokenCOnverter()).thenReturn(false);
        // Inject the mocked pattern into the rolling policy
        Field fPattern = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePattern");
        fPattern.setAccessible(true);
        fPattern.set(tbrp, mockPattern);

        // Mock a RollingCalendar (required by TimeBasedArchiveRemover constructor)
        RollingCalendar mockRC = mock(RollingCalendar.class);

        // Use reflection to set the rolling calendar inside the policy base class
        Field rcField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("rc");
        rcField.setAccessible(true);
        rcField.set(policy, mockRC);

        // Start the policy
        policy.start();

        // Verify that the policy reports started
        assertTrue("Policy should be started when configuration is correct", policy.isStarted());

        // Verify that an archive remover was created and its context was set
        ArchiveRemover remover = policy.getArchiveRemover();
        assertNotNull("ArchiveRemover should have been created", remover);
        assertTrue("ArchiveRemover should be a TimeBasedArchiveRemover", remover instanceof TimeBasedArchiveRemover);
        // The remover should have received the same Context we set on the policy
        assertSame(mockContext, ((ContextAwareBase) remover).getContext());
    }

    @Test
    public void isTriggeringEvent_whenCurrentTimeExceedsNextCheck_shouldTriggerAndSetElapsedFileName()
            throws Exception {
        // Prepare the FileNamePatternWithoutCompSuffix that will be used to generate the elapsed file name
        FileNamePattern mockPatternNoComp = mock(FileNamePattern.class);
        when(mockPatternNoComp.convert(any(Instant.class))).thenReturn("log-2020-01-01.log");
        Field fPatternNoComp = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        fPatternNoComp.setAccessible(true);
        fPatternNoComp.set(tbrp, mockPatternNoComp);

        // Ensure atomicNextCheck is in the past so the method will trigger
        setAtomicNextCheck(1000L);
        // Set the current time to a later instant
        policy.setCurrentTime(2000L);

        // Stub computeNextCheck to return a deterministic next check value
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spyPolicy = spy(policy);
        doReturn(3000L).when(spyPolicy).computeNextCheck(anyLong());

        // Invoke the method under test
        boolean triggered = spyPolicy.isTriggeringEvent(new File("dummy.log"), null);

        // Verify the result
        assertTrue("Triggering event should be true when current time >= next check", triggered);
        // Verify that the next check was updated
        Field atomicField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("atomicNextCheck");
        atomicField.setAccessible(true);
        AtomicLong atomic = (AtomicLong) atomicField.get(spyPolicy);
        assertEquals(3000L, atomic.get());

        // Verify that elapsedPeriodsFileName was set correctly
        String elapsedFileName = getElapsedPeriodsFileNameViaReflection();
        assertEquals("log-2020-01-01.log", elapsedFileName);
        // The public getter should return the same value
        assertEquals(elapsedFileName, spyPolicy.getElapsedPeriodsFileName());
    }

    @Test
    public void isTriggeringEvent_whenCurrentTimeBeforeNextCheck_shouldNotTrigger() throws Exception {
        // Set atomicNextCheck far in the future
        setAtomicNextCheck(5000L);
        // Set current time earlier than the next check
        policy.setCurrentTime(2000L);

        // Use a spy only to avoid accidental side effects
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> spyPolicy = spy(policy);

        boolean triggered = spyPolicy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("Triggering event should be false when current time < next check", triggered);

        // Ensure that elapsedPeriodsFileName remains null
        String elapsedFileName = getElapsedPeriodsFileNameViaReflection();
        assertNull("Elapsed periods file name should remain null when not triggered", elapsedFileName);
    }

    @Test
    public void toString_shouldReturnFullyQualifiedClassName() {
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy",
                policy.toString());
    }
}
