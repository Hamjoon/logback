package ch.qos.logback.core.html;

// Required imports
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link HTMLLayoutBase#getPresentationHeader()}.
 */
public class HTMLLayoutBase_getPresentationHeader_11_SBTest {

    @Test
    public void testGetPresentationHeader() {
        // Use an anonymous concrete instance of HTMLLayoutBase.
        // The generic type parameter can be any Object because we only test the header generation.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {};
        layout.setContext(new ContextBase());
        layout.start();                     // initialise the layout (parses pattern, etc.)

        String header = layout.getPresentationHeader();

        // 1. The header must start with the horizontal rule.
        assertTrue("Header should start with <hr/>", header.startsWith("<hr/>"));

        // 2. It must contain the date paragraph (the exact date varies, so we only check the prefix).
        assertThat(header, Matchers.containsString("<p>Log session start time "));

        // 3. The empty paragraph that follows the date.
        assertThat(header, Matchers.containsString("</p><p></p>"));

        // 4. The opening of the HTML table with the expected attribute.
        assertThat(header, Matchers.containsString("<table cellspacing=\"0\">"));

        // 5. At least one table row (the header row) should be present.
        assertThat(header, Matchers.containsString("<tr"));

        // 6. The layout uses the line separator defined by CoreConstants.
        assertThat(header, Matchers.containsString(CoreConstants.LINE_SEPARATOR));
    }
}
