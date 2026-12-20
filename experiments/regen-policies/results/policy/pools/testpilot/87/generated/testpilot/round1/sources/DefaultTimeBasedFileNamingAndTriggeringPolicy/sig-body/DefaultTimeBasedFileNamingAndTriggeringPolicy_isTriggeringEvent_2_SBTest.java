package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_SBTest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // Create a spy of the policy so we can stub time‑related methods.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                Mockito.spy(new DefaultTimeBasedFileNamingAndTriggeringPolicy<>());

        // -----------------------------------------------------------------
        // Stub getCurrentTime() to a deterministic value.
        // -----------------------------------------------------------------
        long fixedNow = 2_000L; // 2 seconds
        Mockito.doReturn(fixedNow).when(policy).getCurrentTime();

        // -----------------------------------------------------------------
        // Stub computeNextCheck(long) – the method that calculates the next
        // rollover instant.  We make it return a known value so we can assert
        // that the internal atomicNextCheck is updated correctly.
        // -----------------------------------------------------------------
        long nextCheck = 3_000L; // 3 seconds
        Mockito.doReturn(nextCheck).when(policy).computeNextCheck(Mockito.anyLong());

        // -----------------------------------------------------------------
        // Prepare a mock TimeBasedRollingPolicy with a mock FileNamePattern
        // to avoid NPEs when the true branch accesses tbrp.fileNamePatternWithoutCompSuffix.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        Mockito.when(mockPattern.convert(Mockito.any())).thenReturn("dummyFileName");
        // The field is package‑private, so we set it via reflection.
        Field patternField = TimeBasedRollingPolicy.class.getDeclaredField("fileNamePatternWithoutCompSuffix");
        patternField.setAccessible(true);
        patternField.set(mockTbrp, mockPattern);

        // Inject the mock rolling policy into the policy instance.
        Field tbrpField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        tbrpField.set(policy, mockTbrp);

        // -----------------------------------------------------------------
        // Access the atomicNextCheck field so we can manipulate it directly.
        // -----------------------------------------------------------------
        Field atomicNextCheckField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("atomicNextCheck");
        atomicNextCheckField.setAccessible(true);
        AtomicLong atomicNextCheck = new AtomicLong();
        atomicNextCheckField.set(policy, atomicNextCheck);

        // -----------------------------------------------------------------
        // Scenario 1 – current time is BEFORE the next check → should NOT trigger.
        // -----------------------------------------------------------------
        atomicNextCheck.set(5_000L); // next check far in the future
        boolean resultFalse = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertFalse("isTriggeringEvent should return false when current time < next check", resultFalse);
        // atomicNextCheck must stay unchanged.
        assertEquals(5_000L, atomicNextCheck.get());

        // -----------------------------------------------------------------
        // Scenario 2 – current time is AFTER (or equal) the next check → should trigger.
        // -----------------------------------------------------------------
        atomicNextCheck.set(1_000L); // next check already passed
        boolean resultTrue = policy.isTriggeringEvent(new File("dummy.log"), null);
        assertTrue("isTriggeringEvent should return true when current time >= next check", resultTrue);

        // Verify that computeNextCheck was invoked and atomicNextCheck was updated.
        assertEquals("atomicNextCheck should be updated to the value returned by computeNextCheck",
                nextCheck, atomicNextCheck.get());

        // Verify that the policy logged the elapsed period information.
        Mockito.verify(policy).addInfo(Mockito.argThat(Matchers.containsString("Elapsed period")));

        // Verify that the elapsedPeriodsFileName field was set (non‑null after trigger).
        Field elapsedFileNameField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getDeclaredField("elapsedPeriodsFileName");
        elapsedFileNameField.setAccessible(true);
        Object elapsedFileName = elapsedFileNameField.get(policy);
        assertNotNull("elapsedPeriodsFileName should be set after a triggering event", elapsedFileName);
        assertEquals("dummyFileName", elapsedFileName);
    }
}
