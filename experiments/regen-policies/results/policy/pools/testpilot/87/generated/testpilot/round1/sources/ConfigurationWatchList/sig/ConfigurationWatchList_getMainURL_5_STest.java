package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.URL;

/**
 * Tests for {@link ConfigurationWatchList#getMainURL()}.
 */
public class ConfigurationWatchList_getMainURL_5_STest {

    @Test
    public void testGetMainURL() throws Exception {
        // Arrange: create a watch list with a mocked ContextAwareBase
        ContextAwareBase mockContext = Mockito.mock(ContextAwareBase.class);
        ConfigurationWatchList watchList = new ConfigurationWatchList(mockContext);

        // Initially the main URL should be null
        assertNull("Main URL should be null before it is set", watchList.getMainURL());

        // Act: set a known URL as the main configuration file
        URL expectedUrl = new URL("file:/tmp/logback-test.xml");
        watchList.setMainURL(expectedUrl);

        // Assert: getMainURL should return the URL we just set
        assertSame("getMainURL should return the URL that was set as main", expectedUrl, watchList.getMainURL());
    }
}
