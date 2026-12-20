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
        // Scenario 1: parentsRawFileProperty is non‑null → it should be returned.
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> spy = Mockito.spy(policy);

        // Stub the protected method to return a specific value.
        Mockito.doReturn("parentFile.log").when(spy).getParentsRawFileProperty();

        // The internal naming policy should never be consulted in this case,
        // but we still provide a harmless mock to avoid NPE if the code changes.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> dummyNamingPolicy =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Field namingField = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingField.setAccessible(true);
        namingField.set(spy, dummyNamingPolicy);

        String result1 = spy.getActiveFileName();
        assertEquals("parentFile.log", result1);

        // -----------------------------------------------------------------
        // Scenario 2: parentsRawFileProperty is null → delegate to the naming policy.
        // -----------------------------------------------------------------
        // Stub the protected method to return null.
        Mockito.doReturn(null).when(spy).getParentsRawFileProperty();

        // Mock the naming policy to return a known active file name.
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicyMock =
                Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(namingPolicyMock.getCurrentPeriodsFileNameWithoutCompressionSuffix())
                .thenReturn("active.log");

        // Inject the mock into the spy.
        namingField.set(spy, namingPolicyMock);

        String result2 = spy.getActiveFileName();
        assertEquals("active.log", result2);
    }
}
