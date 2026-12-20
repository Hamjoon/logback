package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LayoutBase_getContentType_10_STest {

    @Test
    public void testGetContentType() {
        // Create a concrete instance of LayoutBase via an anonymous subclass
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // By default the content type should be null
        assertThat("Default content type should be null", layout.getContentType(), nullValue());

        // Set a specific content type and verify it is returned correctly
        String expected = "text/plain; charset=UTF-8";
        layout.setContentType(expected);
        assertThat("Content type should match the value set via setContentType", 
                   layout.getContentType(), is(expected));
    }
}
