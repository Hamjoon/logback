package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getFileHeader_10_STest {

    @Test
    public void testGetFileHeader() {
        // Arrange – create a concrete HTMLLayout (subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();
        Context ctx = new ContextBase();
        layout.setContext(ctx);
        layout.setTitle("My Test Title");
        // a simple pattern – the exact pattern does not affect the header,
        // but we need a non‑null pattern for the layout to start correctly.
        layout.setPattern("%date %level %msg");
        layout.start();

        // Act – obtain the file header
        String header = layout.getFileHeader();

        // Assert – the header must contain the expected HTML fragments
        assertNotNull("Header should not be null", header);
        // Doctype
        assertThat(header, startsWith("<!DOCTYPE html"));
        // Title
        assertThat(header, containsString("<title>My Test Title</title>"));
        // Charset – HTMLLayoutBase uses the layout's charset (default UTF‑8)
        assertThat(header, containsString("charset=UTF-8"));
        // Opening tags for body and table
        assertThat(header, containsString("<body>"));
        assertThat(header, containsString("<table>"));
        // The header should end with the opening of the first data row
        assertThat(header.trim(), endsWith("<tr>"));
    }
}
