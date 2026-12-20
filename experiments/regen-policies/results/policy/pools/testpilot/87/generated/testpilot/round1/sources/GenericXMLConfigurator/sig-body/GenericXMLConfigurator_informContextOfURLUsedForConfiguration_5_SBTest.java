package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.net.URL;
import java.net.MalformedURLException;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_5_SBTest {

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws MalformedURLException {
        // Arrange: create a fresh Context and a test URL
        Context context = new ContextBase();
        URL testUrl = new URL("file:/tmp/test-config.xml");

        // Act: invoke the method under test
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, testUrl);

        // Assert: the URL should be stored in the context's ConfigurationWatchListUtil
        URL storedUrl = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertNotNull("The stored URL should not be null", storedUrl);
        assertEquals("The stored URL should be the same as the one supplied", testUrl, storedUrl);
    }
}
