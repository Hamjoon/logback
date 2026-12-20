package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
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

public class TimeBasedRollingPolicy_getMaxHistory_11_SBTest {

    @Test
    public void testGetMaxHistory() {
        // Arrange: create a TimeBasedRollingPolicy instance and configure maxHistory
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        int expectedMaxHistory = 7;
        policy.setMaxHistory(expectedMaxHistory);

        // Act: retrieve the maxHistory value
        int actualMaxHistory = policy.getMaxHistory();

        // Assert: the retrieved value matches the one that was set
        assertEquals("The maxHistory returned by getMaxHistory() should match the value set via setMaxHistory()", 
                     expectedMaxHistory, actualMaxHistory);
    }
}
