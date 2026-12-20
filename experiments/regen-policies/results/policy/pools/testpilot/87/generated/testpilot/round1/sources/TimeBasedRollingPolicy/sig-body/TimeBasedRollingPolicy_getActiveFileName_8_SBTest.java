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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedRollingPolicy#getActiveFileName()}.
 */
public class TimeBasedRollingPolicy_getActiveFileName_8_SBTest {

    @Test
    public void testGetActiveFileName() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a real TimeBasedRollingPolicy instance and inject a
        // mock TimeBasedFileNamingAndTriggeringPolicy that returns a known
        // file name when the parent property is absent.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(mockNamingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix())
               .thenReturn("default.log");

        // The field is protected in the actual Logback source; we set it via reflection
        // to avoid any visibility issues.
        Field namingField = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingField.setAccessible(true);
        namingField.set(policy, mockNamingPolicy);

        // -----------------------------------------------------------------
        // Act & Assert – case 1: parentsRawFileProperty is null → delegate value.
        // -----------------------------------------------------------------
        String activeFileWhenParentNull = policy.getActiveFileName();
        assertEquals("default.log", activeFileWhenParentNull);

        // -----------------------------------------------------------------
        // Act & Assert – case 2: parentsRawFileProperty is non‑null.
        // We create a spy of the policy and stub the protected method
        // getParentsRawFileProperty() to return a custom value.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> spyPolicy = Mockito.spy(policy);
        Mockito.doReturn("parent.log").when(spyPolicy).getParentsRawFileProperty();

        String activeFileWhenParentSet = spyPolicy.getActiveFileName();
        assertEquals("parent.log", activeFileWhenParentSet);
    }
}
