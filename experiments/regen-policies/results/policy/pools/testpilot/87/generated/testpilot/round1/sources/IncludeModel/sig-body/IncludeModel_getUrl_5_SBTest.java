package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link IncludeModel#getUrl()}.
 */
public class IncludeModel_getUrl_5_SBTest {

    @Test
    public void testGetUrl() throws Exception {
        // Create a fresh instance of IncludeModel
        IncludeModel model = new IncludeModel();

        // Use reflection to set the private 'url' field – this works even if the class
        // does not expose a public setter.
        Field urlField = IncludeModel.class.getDeclaredField("url");
        urlField.setAccessible(true);

        // 1. Verify that a non‑null URL is returned correctly.
        String expectedUrl = "http://example.com/resource.xml";
        urlField.set(model, expectedUrl);
        assertThat("The URL returned by getUrl() should match the value set via reflection",
                model.getUrl(), Matchers.is(expectedUrl));

        // 2. Verify that a null URL is handled gracefully.
        urlField.set(model, null);
        assertNull("The URL should be null when the underlying field is null", model.getUrl());
    }
}
