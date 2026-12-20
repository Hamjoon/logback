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

/**
 * Tests for {@link TimeBasedRollingPolicy#getActiveFileName()}.
 */
public class TimeBasedRollingPolicy_getActiveFileName_8_SBDTest {

    @Test
    public void testGetActiveFileName() throws Exception {
        // --------------------------------------------------------------------
        // Mock the naming policy that supplies the period‑based file name.
        // --------------------------------------------------------------------
        TimeBasedFileNamingAndTriggeringPolicy mockNamingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(mockNamingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix())
               .thenReturn("periodFile.log");

        // --------------------------------------------------------------------
        // Helper to inject the mock into a TimeBasedRollingPolicy instance.
        // --------------------------------------------------------------------
        java.lang.reflect.Field namingField = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingField.setAccessible(true);

        // --------------------------------------------------------------------
        // Scenario 1: the parent supplies a non‑null file name.
        // --------------------------------------------------------------------
        TimeBasedRollingPolicy policyWithParent = new TimeBasedRollingPolicy() {
            @Override
            protected String getParentsRawFileProperty() {
                return "parentFile.log";
            }
        };
        namingField.set(policyWithParent, mockNamingPolicy);
        assertEquals("parentFile.log", policyWithParent.getActiveFileName());

        // --------------------------------------------------------------------
        // Scenario 2: the parent does NOT supply a file name (null).
        // --------------------------------------------------------------------
        TimeBasedRollingPolicy policyWithoutParent = new TimeBasedRollingPolicy() {
            @Override
            protected String getParentsRawFileProperty() {
                return null;
            }
        };
        namingField.set(policyWithoutParent, mockNamingPolicy);
        assertEquals("periodFile.log", policyWithoutParent.getActiveFileName());
    }
}
