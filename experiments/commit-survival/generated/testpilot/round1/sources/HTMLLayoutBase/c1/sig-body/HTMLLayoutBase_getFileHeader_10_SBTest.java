package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getFileHeader_10_SBTest {

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not used in this test
            }
        };

        // Set a custom title to verify it appears in the header
        layout.title = "TestTitle";

        // Replace the real CSSBuilder with a Mockito mock to verify interaction
        HTMLLayoutBase.CSSBuilder mockCssBuilder = Mockito.mock(HTMLLayoutBase.CSSBuilder.class);
        layout.cssBuilder = mockCssBuilder;

        // Invoke the method under test
        String header = layout.getFileHeader();

        // Verify the structure of the generated header
        assertThat(header, startsWith("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""));
        assertThat(header, containsString("<title>TestTitle</title>"));
        assertThat(header, containsString("<body>"));
        assertThat(header, endsWith("<body>" + CoreConstants.LINE_SEPARATOR));

        // Verify that the CSS builder was asked to add its CSS
        Mockito.verify(mockCssBuilder).addCss(Mockito.any(StringBuilder.class));
    }
}
