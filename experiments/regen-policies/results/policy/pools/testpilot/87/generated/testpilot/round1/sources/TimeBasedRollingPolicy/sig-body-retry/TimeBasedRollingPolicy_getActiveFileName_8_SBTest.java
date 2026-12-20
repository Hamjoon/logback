package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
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

        // inject the naming policy via reflection
        Field namingField = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingField.setAccessible(true);
        namingField.set(policy, mockNamingPolicy);

        // -----------------------------------------------------------------
        // Arrange – inject a mock parent FileAppender that returns null for
        // rawFileProperty(). This mimics the situation where the parent does
        // not define a raw file property.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockParent = Mockito.mock(FileAppender.class);
        Mockito.when(mockParent.rawFileProperty()).thenReturn(null);

        Field parentField = TimeBasedRollingPolicy.class
                .getSuperclass()               // RollingPolicyBase
                .getDeclaredField("parent");
        parentField.setAccessible(true);
        parentField.set(policy, mockParent);

        // -----------------------------------------------------------------
        // Act & Assert – case 1: parentsRawFileProperty is null → delegate value.
        // -----------------------------------------------------------------
        String activeFileWhenParentNull = policy.getActiveFileName();
        assertEquals("default.log", activeFileWhenParentNull);

        // -----------------------------------------------------------------
        // Arrange – change the mock parent to return a concrete file name.
        // -----------------------------------------------------------------
        Mockito.when(mockParent.rawFileProperty()).thenReturn("parent.log");

        // -----------------------------------------------------------------
        // Act & Assert – case 2: parentsRawFileProperty is non‑null.
        // -----------------------------------------------------------------
        String activeFileWhenParentSet = policy.getActiveFileName();
        assertEquals("parent.log", activeFileWhenParentSet);
    }
}
