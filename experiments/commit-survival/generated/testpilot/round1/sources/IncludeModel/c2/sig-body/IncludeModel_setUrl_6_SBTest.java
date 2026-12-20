package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link IncludeModel#setUrl(String)}.
 */
public class IncludeModel_setUrl_6_SBTest {

    @Test
    public void testSetUrl() throws Exception {
        // Arrange
        IncludeModel model = new IncludeModel();
        String expectedUrl = "http://example.com/config.xml";

        // Act
        model.setUrl(expectedUrl);

        // Assert – use reflection to read the private 'url' field
        Field urlField = IncludeModel.class.getDeclaredField("url");
        urlField.setAccessible(true);
        Object actualUrl = urlField.get(model);

        assertThat(actualUrl, Matchers.equalTo(expectedUrl));
    }
}
