package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.FileSize;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy; // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#getActiveFileName()}.
 */
public class TimeBasedRollingPolicy_getActiveFileName_8_SBDTest {

    @Test
    public void testGetActiveFileName() throws Exception {
        // Create a real policy instance and spy it so we can stub protected methods.
        TimeBasedRollingPolicy<Object> realPolicy = new TimeBasedRollingPolicy<>();
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> policy = Mockito.spy(realPolicy);

        // Mock the naming/triggering policy that supplies the generated file name.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNaming =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(mockNaming.getCurrentPeriodsFileNameWithoutCompressionSuffix())
                .thenReturn("generated.log");

        // Inject the mock naming policy via reflection (the field is protected).
        Field namingField = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingField.setAccessible(true);
        namingField.set(policy, mockNaming);

        // --------------------------------------------------------------------
        // Scenario 1: parent raw file property is set – should be returned.
        // --------------------------------------------------------------------
        Mockito.doReturn("parentFile.log").when(policy).getParentsRawFileProperty();

        String active1 = policy.getActiveFileName();
        assertEquals("parentFile.log", active1);

        // --------------------------------------------------------------------
        // Scenario 2: parent raw file property is null – generated name is used.
        // --------------------------------------------------------------------
        Mockito.doReturn(null).when(policy).getParentsRawFileProperty();

        String active2 = policy.getActiveFileName();
        assertEquals("generated.log", active2);
    }
}
