package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getFileHeader_10_SBTest {

    @Test
    public void testGetFileHeader() throws Exception {
        // create a concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not used in this test
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // the abstract method required by HTMLLayoutBase
                return Collections.emptyMap();
            }
        };

        // set a custom title to verify it appears in the header
        layout.title = "TestTitle";

        // -----------------------------------------------------------------
        // Mock the (non‑public) CSSBuilder inner class via reflection
        // -----------------------------------------------------------------
        Class<?> cssBuilderClass = Class.forName(
                "ch.qos.logback.core.html.HTMLLayoutBase$CSSBuilder");
        Object mockCssBuilder = Mockito.mock(cssBuilderClass);

        // inject the mock into the layout instance
        Field cssField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssField.setAccessible(true);
        cssField.set(layout, mockCssBuilder);
        // -----------------------------------------------------------------

        // invoke the method under test
        String header = layout.getFileHeader();

        // verify the structure of the generated header
        assertThat(header, startsWith(
                "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""));
        assertThat(header, containsString("<title>TestTitle</title>"));
        assertThat(header, containsString("<body>"));
        assertThat(header, endsWith("<body>" + CoreConstants.LINE_SEPARATOR));

        // verify that the CSS builder was asked to add its CSS
        Mockito.verify(mockCssBuilder).addCss(Mockito.any(StringBuilder.class));
    }
}
