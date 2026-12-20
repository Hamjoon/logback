package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;

/**
 * Fixed test for {@link HTMLLayoutBase#getFileFooter()}.
 * <p>
 * The original test failed because {@code HTMLLayoutBase} is abstract and
 * requires an implementation of {@code getDefaultConverterMap()}.  The test
 * now provides a minimal concrete subclass that returns an empty map,
 * which is sufficient for exercising {@code getFileFooter()}.
 * </p>
 */
public class HTMLLayoutBase_getFileFooter_13_STest {

    @Test
    public void testGetFileFooter() {
        // Create a concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public Map<String, Converter<?>> getDefaultConverterMap() {
                // The footer generation does not depend on converters,
                // so an empty map is acceptable for the test.
                return Collections.emptyMap();
            }
        };

        // Invoke the method under test.
        String footer = layout.getFileFooter();

        // Build the expected footer string according to the implementation contract.
        String expected = "</table>" + CoreConstants.LINE_SEPARATOR
                        + "</body>" + CoreConstants.LINE_SEPARATOR
                        + "</html>" + CoreConstants.LINE_SEPARATOR;

        // Verify the exact string.
        assertEquals(
                "File footer should match the expected HTML closing tags with line separators",
                expected,
                footer
        );

        // Additional sanity checks using Hamcrest matchers.
        assertThat("Footer must end with a line separator", footer,
                Matchers.endsWith(CoreConstants.LINE_SEPARATOR));
        assertThat("Footer must contain the closing </html> tag", footer,
                Matchers.containsString("</html>"));
    }
}
