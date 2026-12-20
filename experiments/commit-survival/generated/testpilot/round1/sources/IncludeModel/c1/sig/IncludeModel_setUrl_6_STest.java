package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setUrl_6_STest {

    @Test
    public void testSetUrl() {
        // Arrange: create a fresh IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // Act: set a non‑null URL
        String testUrl = "http://example.com/config.xml";
        includeModel.setUrl(testUrl);

        // Assert: the getter should return the exact value that was set
        assertEquals("The URL should be stored unchanged", testUrl, includeModel.getUrl());

        // Act: set a null URL (edge case)
        includeModel.setUrl(null);

        // Assert: the getter should now return null
        assertNull("Setting a null URL should result in a null value", includeModel.getUrl());
    }
}
