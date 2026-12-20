package ch.qos.logback.core.status;

import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Tests for {@link ViewStatusMessagesServletBase#printCSS(String, PrintWriter)}.
 */
public class ViewStatusMessagesServletBase_printCSS_2_STest {

    @Test
    public void testPrintCSS() {
        // Arrange: a concrete instance (the class is abstract) and a writer to capture output
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected String getPageTitle(HttpServletRequest request, HttpServletResponse response) {
                // Minimal implementation required for the abstract method.
                return "Test Title";
            }
        };
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);

        // Act: invoke the method under test
        String dummyLocalRef = "dummyRef";
        servlet.printCSS(dummyLocalRef, printWriter);
        printWriter.flush(); // ensure all data is written

        // Assert: capture the generated CSS and verify its structure/content
        String css = stringWriter.toString();

        // The CSS must be wrapped in a <style> element
        assertThat(css, startsWith("<style"));
        assertThat(css, containsString("</style>"));

        // It should contain a body selector (the method always prints a body rule)
        assertThat(css, containsString("body {"));

        // It should contain a class selector that Logback uses for its status page
        assertThat(css, containsString(".logback"));

        // The supplied localRef is not used for URL generation in the current implementation,
        // but we verify that the method does not accidentally embed it (i.e., the output
        // should not contain the dummy string). This guards against future regressions where
        // the method might start using the parameter incorrectly.
        assertThat(css, not(containsString(dummyLocalRef)));
    }
}
