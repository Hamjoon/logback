package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import org.junit.Test;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_5_SBTest {

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        // Arrange: create a real Context and a test URL
        ContextBase context = new ContextBase();
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL testUrl = tempFile.toURI().toURL();

        // Act: invoke the method under test
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, testUrl);

        // Assert: the URL stored in the context's watch list matches the one we supplied
        URL storedUrl = ConfigurationWatchListUtil.getMainWatchURL(context);
        assertNotNull("The stored URL should not be null", storedUrl);
        assertEquals("The stored URL should be the same as the one passed to informContextOfURLUsedForConfiguration",
                testUrl, storedUrl);
    }
}
