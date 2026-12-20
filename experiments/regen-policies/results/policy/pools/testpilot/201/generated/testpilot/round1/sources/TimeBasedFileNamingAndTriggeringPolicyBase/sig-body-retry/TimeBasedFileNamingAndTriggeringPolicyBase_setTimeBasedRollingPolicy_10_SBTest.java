package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.io.File;

/**
 * Tests the {@code setTimeBasedRollingPolicy} method of
 * {@link TimeBasedFileNamingAndTriggeringPolicyBase}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_setTimeBasedRollingPolicy_10_SBTest {

    @Test
    public void testSetTimeBasedRollingPolicy() throws Exception {
        // Create a minimal concrete instance of the abstract base class.
        TimeBasedFileNamingAndTriggeringPolicyBase<String> policyBase =
                new TimeBasedFileNamingAndTriggeringPolicyBase<String>() {
                    @Override
                    public String getCurrentPeriodsFileNamePattern() {
                        return null;
                    }

                    @Override
                    public String getCurrentPeriodsFileNamePatternWithoutCompSuffix() {
                        return null;
                    }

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

                    @Override
                    public boolean isTriggeringEvent(File file, String filename) {
                        return false;
                    }

                    @Override
                    public void rollover() {
                    }
                };

        // Mock a TimeBasedRollingPolicy to pass to the method under test.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<String> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);

        // Invoke the method under test.
        policyBase.setTimeBasedRollingPolicy(mockTbrp);

        // Verify that the private field 'tbrp' now references the mock we supplied.
        Field tbrpField = TimeBasedFileNamingAndTriggeringPolicyBase.class.getDeclaredField("tbrp");
        tbrpField.setAccessible(true);
        Object actual = tbrpField.get(policyBase);

        assertSame("The internal tbrp field should be set to the supplied policy",
                mockTbrp, actual);
    }
}
