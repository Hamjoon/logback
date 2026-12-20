package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getUrl_5_STest {

    @Test
    public void testGetUrl() {
        // Create a fresh IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // By default the URL should be null
        assertNull("URL should be null before it is set", includeModel.getUrl());

        // Set a URL and verify that getUrl returns the same value
        String expectedUrl = "http://example.com/config.xml";
        includeModel.setUrl(expectedUrl);
        assertEquals("getUrl should return the URL that was set", expectedUrl, includeModel.getUrl());

        // Change the URL to another value and verify again
        String anotherUrl = "file:/etc/logback-test.xml";
        includeModel.setUrl(anotherUrl);
        assertEquals("getUrl should reflect the most recent URL set", anotherUrl, includeModel.getUrl());
    }
}
