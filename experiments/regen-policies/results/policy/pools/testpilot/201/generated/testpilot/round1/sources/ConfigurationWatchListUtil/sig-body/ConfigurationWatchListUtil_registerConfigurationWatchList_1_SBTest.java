package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationWatchListUtil#registerConfigurationWatchList(Context, ConfigurationWatchList)}.
 */
public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_SBTest {

    @Test
    public void testRegisterConfigurationWatchList() {
        // Arrange: a real Context implementation and a mock ConfigurationWatchList
        Context context = new ContextBase();
        ConfigurationWatchList cwl = Mockito.mock(ConfigurationWatchList.class);

        // Act: register the watch list
        ConfigurationWatchListUtil.registerConfigurationWatchList(context, cwl);

        // Assert: the watch list is stored under the expected key
        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be stored in the context", stored);
        assertSame("Stored object must be the same instance that was registered", cwl, stored);
    }
}
