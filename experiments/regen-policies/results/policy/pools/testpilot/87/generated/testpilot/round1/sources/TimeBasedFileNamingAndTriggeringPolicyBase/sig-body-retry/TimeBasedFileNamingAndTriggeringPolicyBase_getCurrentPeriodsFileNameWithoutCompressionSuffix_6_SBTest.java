package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

/**
 * Test for {@link TimeBasedFileNamingAndTriggeringPolicyBase#getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
 */
public class TimeBasedFileNamingAndTriggeringPolicyBase_getCurrentPeriodsFileNameWithoutCompressionSuffix_6_SBTest {

    /**
     * Minimal concrete subclass that satisfies the abstract contract of
     * {@link TimeBasedFileNamingAndTriggeringPolicyBase}. All abstract methods are
     * implemented as no‑ops because the test only exercises the concrete method
     * {@code getCurrentPeriodsFileNameWithoutCompressionSuffix()}.
     */
    private static class DummyPolicy extends TimeBasedFileNamingAndTriggeringPolicyBase {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getCurrentPeriodsFileName() {
            // not used in this test
            return null;
        }

        @Override
        public void setContext(Context context) {
            // no‑op for test
        }

        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // not relevant for this test
            return false;
        }
    }

    @Test
    public void testGetCurrentPeriodsFileNameWithoutCompressionSuffix() throws Exception {
        // Arrange ------------------------------------------------------------
        DummyPolicy policy = new DummyPolicy();

        // a deterministic timestamp (2021‑06‑01 00:00:00 UTC)
        long fixedTimestamp = 1622505600000L;

        // inject the timestamp into the protected field `dateInCurrentPeriod`
        Field dateField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("dateInCurrentPeriod");
        dateField.setAccessible(true);
        dateField.setLong(policy, fixedTimestamp);

        // mock the DateTokenConverter that builds the file name
        DateTokenConverter mockConverter = Mockito.mock(DateTokenConverter.class);
        Mockito.when(mockConverter.convert(fixedTimestamp)).thenReturn("log-2021-06-01");

        // inject the mock into the protected field `fileNamePatternWithoutCompSuffix`
        Field patternField = TimeBasedFileNamingAndTriggeringPolicyBase.class
                .getDeclaredField("fileNamePatternWithoutCompSuffix");
        patternField.setAccessible(true);
        patternField.set(policy, mockConverter);

        // Act ----------------------------------------------------------------
        String actual = policy.getCurrentPeriodsFileNameWithoutCompressionSuffix();

        // Assert -------------------------------------------------------------
        assertEquals("log-2021-06-01", actual);
        // verify that the mock was indeed called with the expected timestamp
        Mockito.verify(mockConverter).convert(fixedTimestamp);
    }
}
