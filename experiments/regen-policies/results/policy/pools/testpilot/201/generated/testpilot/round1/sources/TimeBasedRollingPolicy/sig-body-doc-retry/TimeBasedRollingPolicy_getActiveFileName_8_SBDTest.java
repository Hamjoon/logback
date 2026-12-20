package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;

/**
 * Tests for {@link TimeBasedRollingPolicy#getActiveFileName()}.
 */
public class TimeBasedRollingPolicy_getActiveFileName_8_SBDTest {

    /**
     * A thin subclass that lets us control the value returned by
     * {@code getParentsRawFileProperty()}.
     */
    private static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy<Object> {
        /** value that will be returned by {@code getParentsRawFileProperty()} */
        String parentsRawFileProperty;

        @Override
        public String getParentsRawFileProperty() {
            return parentsRawFileProperty;
        }
    }

    @Test
    public void testGetActiveFileName() {
        // --------------------------------------------------------------------
        // Mock the naming & triggering policy – it supplies the file name when the
        // parent does not provide one.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(mockNamingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix())
               .thenReturn("2023-01-01.log");

        // --------------------------------------------------------------------
        // Create the policy under test and inject the mock.
        // --------------------------------------------------------------------
        TestableTimeBasedRollingPolicy policy = new TestableTimeBasedRollingPolicy();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);

        // --------------------------------------------------------------------
        // 1) When the parent supplies a file name, that name must be returned.
        // --------------------------------------------------------------------
        policy.parentsRawFileProperty = "parent.log";
        assertEquals("parent.log", policy.getActiveFileName());

        // --------------------------------------------------------------------
        // 2) When the parent does NOT supply a file name (null), the policy must
        //    fall back to the naming policy's current period file name.
        // --------------------------------------------------------------------
        policy.parentsRawFileProperty = null;
        assertEquals("2023-01-01.log", policy.getActiveFileName());
    }
}
