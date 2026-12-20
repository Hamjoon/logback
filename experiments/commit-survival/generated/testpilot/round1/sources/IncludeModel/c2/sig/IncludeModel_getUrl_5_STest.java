package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getUrl_5_STest {

    @Test
    public void testGetUrl() {
        // Arrange: create an IncludeModel and set a known URL
        IncludeModel includeModel = new IncludeModel();
        String expectedUrl = "http://example.com/config.xml";
        includeModel.setUrl(expectedUrl);

        // Act: retrieve the URL via the getter
        String actualUrl = includeModel.getUrl();

        // Assert: the getter should return the exact value that was set
        assertEquals("The URL returned by getUrl() should match the value set via setUrl()", 
                     expectedUrl, actualUrl);
    }
}
