package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IncludeModel_setUrl_6_SBTest {

    @Test
    public void testSetUrl() throws Exception {
        // Arrange
        IncludeModel model = new IncludeModel();
        String expectedUrl = "http://example.com/config.xml";

        // Act – set a non‑null URL
        model.setUrl(expectedUrl);

        // Assert – verify the private field was updated
        Field urlField = IncludeModel.class.getDeclaredField("url");
        urlField.setAccessible(true);
        String actualUrl = (String) urlField.get(model);
        assertEquals("The URL should be stored correctly after setUrl()", expectedUrl, actualUrl);

        // Act – set a null URL
        model.setUrl(null);

        // Assert – verify the field is now null
        String actualNull = (String) urlField.get(model);
        assertNull("The URL field should be null after setting null", actualNull);
    }
}
