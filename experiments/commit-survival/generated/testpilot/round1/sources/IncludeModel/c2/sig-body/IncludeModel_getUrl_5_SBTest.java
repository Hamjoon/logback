package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getUrl_5_SBTest {

    @Test
    public void testGetUrl() {
        // Create an instance of IncludeModel
        IncludeModel includeModel = new IncludeModel();

        // By default the url should be null
        assertNull("URL should be null before it is set", includeModel.getUrl());

        // Define a test URL
        String testUrl = "http://example.com/config.xml";

        // Set the URL using the public setter (assumed to exist)
        includeModel.setUrl(testUrl);

        // Verify that getUrl returns the value that was set
        assertEquals("URL returned by getUrl() should match the value set via setUrl()", testUrl, includeModel.getUrl());

        // Change the URL to another value and verify again
        String anotherUrl = "file:/opt/logback/extra.xml";
        includeModel.setUrl(anotherUrl);
        assertEquals("URL should reflect the most recent value set", anotherUrl, includeModel.getUrl());
    }
}
