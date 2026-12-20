package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.io.File;

/**
 * Unit test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#setTimeBasedRollingPolicy(TimeBasedRollingPolicy)}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_10_STest {

    /**
     * A minimal concrete implementation of {@link TimeBasedFileNamingAndTriggeringPolicyBase}
     * that allows us to instantiate the abstract class.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase<String> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePattern() {
            return null;
        }

        @Override
        public String getCurrentPeriodsFileNamePatternWithoutCompressionSuffix() {
            return null;
        }

        @Override
        public void setArchiveRemover(ArchiveRemover archiveRemover) {
            // no‑op
        }

        @Override
        public ArchiveRemover getArchiveRemover() {
            return null;
        }

        @Override
        public void setDateTokenConverter(DateTokenConverter dateTokenConverter) {
            // no‑op
        }

        @Override
        public DateTokenConverter getDateTokenConverter() {
            return null;
        }

        @Override
        public void setRollingCalendar(RollingCalendar rollingCalendar) {
            // no‑op
        }

        @Override
        public RollingCalendar getRollingCalendar() {
            return null;
        }

        @Override
        public void setFileNamePattern(String fileNamePattern) {
            // no‑op
        }

        @Override
        public String getFileNamePattern() {
            return null;
        }

        @Override
        public boolean isTriggeringEvent(File file, String event) {
            // This dummy implementation never triggers.
            return false;
        }
    }

    @Test
    public void testSetTimeBasedRollingPolicy() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock a Context that will be returned by the mocked TimeBasedRollingPolicy
        Context mockContext = Mockito.mock(Context.class);
        // Mock the TimeBasedRollingPolicy
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<String> mockTbrp = (TimeBasedRollingPolicy<String>) Mockito.mock(TimeBasedRollingPolicy.class);
        Mockito.when(mockTbrp.getContext()).thenReturn(mockContext);

        // Create the policy under test
        DummyPolicy policy = new DummyPolicy();

        // Pre‑condition checks
        assertNull("Context should be null before setting the rolling policy", policy.getContext());

        // Act ----------------------------------------------------------------
        policy.setTimeBasedRollingPolicy(mockTbrp);

        // Assert -------------------------------------------------------------
        // 1. The internal 'tbrp' field must reference the mock we passed.
        Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        Object fieldValue = tbrpField.get(policy);
        assertSame("The internal tbrp field should be the mock policy", mockTbrp, fieldValue);

        // 2. The policy's context must be set to the same context as the rolling policy.
        assertSame("Policy context should be set to the rolling policy's context",
                mockContext, policy.getContext());

        // 3. Verify that the rolling policy's getContext() was indeed called.
        Mockito.verify(mockTbrp, Mockito.times(1)).getContext();
    }
}
