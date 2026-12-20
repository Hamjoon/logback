package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FixedWindowRollingPolicy_getMinIndex_6_SBTest {

    @Test
    public void testGetMinIndex() {
        // Create a new instance of FixedWindowRollingPolicy
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Verify the default minIndex (Logback's default is 1)
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());

        // Change the minIndex using the public setter
        int customMinIndex = 7;
        policy.setMinIndex(customMinIndex);

        // Verify that getMinIndex returns the value that was set
        assertEquals("getMinIndex should return the value set via setMinIndex",
                     customMinIndex, policy.getMinIndex());
    }
}
