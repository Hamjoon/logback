package ch.qos.logback.core.rolling;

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

/**
 * Unit test for {@link FixedWindowRollingPolicy#getActiveFileName()}.
 */
public class FixedWindowRollingPolicy_getActiveFileName_4_SBDTest {

    @Test
    public void testGetActiveFileName() {
        // Create a spy so we can stub the protected method that supplies the raw file name.
        FixedWindowRollingPolicy policy = Mockito.spy(new FixedWindowRollingPolicy());

        // Define the value we expect to be returned from the protected helper.
        String expectedFileName = "myApp.log";

        // Stub the protected method getParentsRawFileProperty() to return the expected value.
        // The method is protected, but the test class resides in the same package,
        // allowing Mockito to access it.
        Mockito.doReturn(expectedFileName).when(policy).getParentsRawFileProperty();

        // Invoke the method under test.
        String actualFileName = policy.getActiveFileName();

        // Verify that the returned value matches the stubbed raw file property.
        assertEquals("getActiveFileName should delegate to getParentsRawFileProperty",
                     expectedFileName, actualFileName);
    }
}
