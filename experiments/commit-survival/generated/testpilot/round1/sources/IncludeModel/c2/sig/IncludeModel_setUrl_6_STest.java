package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setUrl_6_STest {

    @Test
    public void testSetUrl() {
        IncludeModel model = new IncludeModel();

        // Test setting a normal URL
        String url = "http://example.com/config.xml";
        model.setUrl(url);
        assertEquals("The URL should be stored exactly as set", url, model.getUrl());

        // Test setting a different URL
        String anotherUrl = "file:/opt/app/logback.xml";
        model.setUrl(anotherUrl);
        assertEquals("The URL should be updated to the new value", anotherUrl, model.getUrl());

        // Test setting null (allowed by the setter)
        model.setUrl(null);
        assertNull("The URL should be null after setting null", model.getUrl());
    }
}
