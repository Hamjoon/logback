package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class IncludeModel_getUrl_5_STest {

    @Test
    public void testGetUrl() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // By default the URL should be null
        assertNull("URL should be null before any value is set", model.getUrl());

        // Define a test URL and set it on the model
        String testUrl = "http://example.com/config.xml";
        model.setUrl(testUrl);

        // Verify that getUrl returns the value that was set
        assertEquals("URL should match the value set via setUrl()", testUrl, model.getUrl());
    }
}
