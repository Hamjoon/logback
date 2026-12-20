package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import java.net.URL;
import java.net.MalformedURLException;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_5_SBTest {

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws MalformedURLException {
        // Arrange: create a fresh Context and a test URL
        ContextBase context = new ContextBase();
        URL testUrl = new URL("file:/tmp/test-config.xml");

        // Act: invoke the method under test
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, testUrl);

        // Assert: the URL should be stored as the main watch URL in the context
        URL storedUrl = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertNotNull("The main watch URL should not be null after informContextOfURLUsedForConfiguration", storedUrl);
        assertEquals("The stored main watch URL should match the URL passed to informContextOfURLUsedForConfiguration",
                     testUrl, storedUrl);
    }
}
