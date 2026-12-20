package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setUrl_6_STest {

    @Test
    public void testSetUrl() {
        // Arrange: create a fresh IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // Act & Assert: set a non‑null URL and verify it is stored correctly
        String url = "http://example.com/config.xml";
        includeModel.setUrl(url);
        assertEquals("The URL should be stored exactly as set", url, includeModel.getUrl());

        // Act & Assert: set a null URL and verify the getter returns null
        includeModel.setUrl(null);
        assertNull("Setting a null URL should result in a null getter value", includeModel.getUrl());
    }
}
