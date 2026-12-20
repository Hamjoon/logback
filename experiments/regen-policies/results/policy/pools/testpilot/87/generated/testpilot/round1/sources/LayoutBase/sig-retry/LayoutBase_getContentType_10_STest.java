package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LayoutBase_getContentType_10_STest {

    @Test
    public void testGetContentType() throws Exception {
        // Create a concrete instance of LayoutBase via an anonymous subclass
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // By default the content type should be null
        assertThat("Default content type should be null", layout.getContentType(), nullValue());

        // Set a specific content type using reflection (LayoutBase does not expose a public setter)
        String expected = "text/plain; charset=UTF-8";
        Field contentTypeField = LayoutBase.class.getDeclaredField("contentType");
        contentTypeField.setAccessible(true);
        contentTypeField.set(layout, expected);

        // Verify that the getter returns the value we set
        assertThat("Content type should match the value set via reflection",
                layout.getContentType(), is(expected));
    }
}
