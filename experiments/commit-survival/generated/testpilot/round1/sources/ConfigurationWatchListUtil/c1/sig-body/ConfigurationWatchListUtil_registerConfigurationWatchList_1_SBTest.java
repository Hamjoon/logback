package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_SBTest {

    @Test
    public void testRegisterConfigurationWatchList() {
        // ----- Part 1: use a real Context implementation to verify storage -----
        Context realContext = new ContextBase();
        ConfigurationWatchList cwl = Mockito.mock(ConfigurationWatchList.class);

        // Before registration the key should not be present
        assertNull("ConfigurationWatchList should not be present before registration",
                realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));

        // Register the watch list
        ConfigurationWatchListUtil.registerConfigurationWatchList(realContext, cwl);

        // After registration the same instance should be stored under the expected key
        Object stored = realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("Stored ConfigurationWatchList should be the same instance that was registered",
                cwl, stored);

        // ----- Part 2: use a mock Context to verify interaction -----
        Context mockContext = Mockito.mock(Context.class);
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, cwl);

        // Verify that putObject was called exactly once with the correct arguments
        Mockito.verify(mockContext, Mockito.times(1))
                .putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);
    }
}
