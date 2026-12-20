package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Fixed test for {@link HTMLLayoutBase#getPresentationFooter()}.
 * <p>
 * The original test failed because {@code HTMLLayoutBase} is abstract and
 * requires implementation of {@code getDefaultConverterSupplierMap()} in
 * addition to {@code getContentType()}.  This version provides a minimal
 * concrete subclass that implements the missing abstract method, allowing the
 * test to compile and run successfully.
 */
public class HTMLLayoutBase_getPresentationFooter_12_STest {

    @Test
    public void testGetPresentationFooter() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String getContentType() {
                // The concrete subclass (HTMLLayout) returns "text/html"
                return "text/html";
            }

            @Override
            protected Map getDefaultConverterSupplierMap() {
                // No converters are needed for this test; return an empty map.
                return Collections.emptyMap();
            }
        };

        // Invoke the method under test
        String footer = layout.getPresentationFooter();

        // Build the expected footer string using the same constants as the implementation
        String expected = "</table>" + CoreConstants.LINE_SEPARATOR
                        + "</body>" + CoreConstants.LINE_SEPARATOR
                        + "</html>" + CoreConstants.LINE_SEPARATOR;

        // Verify that the returned footer matches the expected value exactly
        assertEquals("Presentation footer should match the expected HTML closing tags with line separators",
                     expected, footer);
    }
}
