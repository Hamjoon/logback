package ch.qos.logback.core.html;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getFileHeader_10_SDTest {

    @Test
    public void testGetFileHeader() {
        // Arrange – create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();
        layout.setContext(new ContextBase());

        // Use a custom title to verify that the title is reflected in the header
        String customTitle = "MyCustomLogTitle";
        layout.setTitle(customTitle);

        // Initialise the layout (required before calling getFileHeader)
        layout.start();

        // Act – obtain the file header
        String header = layout.getFileHeader();

        // Assert – basic structural checks
        assertNotNull("Header must not be null", header);
        assertThat(header, startsWith("<!DOCTYPE html"));
        assertThat(header, containsString("<title>" + customTitle + "</title>"));
        assertThat(header, containsString("<table"));
        assertThat(header, containsString("<head"));
        assertThat(header, containsString("<body"));
        // The header should be the same on subsequent calls (idempotent)
        assertEquals("Subsequent calls must return the same header", header, layout.getFileHeader());
    }
}
