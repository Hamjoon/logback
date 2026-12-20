package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getUrl_5_SBTest {

    @Test
    public void testGetUrl() {
        // Arrange: create an IncludeModel and set a known URL
        IncludeModel includeModel = new IncludeModel();
        String expectedUrl = "http://example.com/config.xml";

        // The IncludeModel class provides a setter for the URL; if it does not exist,
        // reflection could be used, but the typical Logback API includes setUrl(String).
        includeModel.setUrl(expectedUrl);

        // Act: retrieve the URL via the getter
        String actualUrl = includeModel.getUrl();

        // Assert: the getter should return exactly the value that was set
        assertEquals("The URL returned by getUrl() should match the value set via setUrl()", 
                     expectedUrl, actualUrl);

        // Additional sanity check: ensure that a newly created model without a URL returns null
        IncludeModel emptyModel = new IncludeModel();
        assertNull("A fresh IncludeModel without a URL should return null from getUrl()", 
                   emptyModel.getUrl());
    }
}
