package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setUrl_6_SBTest {

    @Test
    public void testSetUrl() {
        // Arrange
        IncludeModel model = new IncludeModel();
        String expectedUrl = "http://example.com/config.xml";

        // Act: set a non‑null URL
        model.setUrl(expectedUrl);

        // Assert: the getter should return the same value
        assertEquals("The URL should be stored correctly", expectedUrl, model.getUrl());

        // Act: set a null URL
        model.setUrl(null);

        // Assert: the getter should now return null
        assertNull("The URL should be null after setting null", model.getUrl());
    }
}
