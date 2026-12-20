package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBDTest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is abstract, so we create an anonymous concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            // Provide a minimal implementation of the abstract method required by HTMLLayoutBase.
            @Override
            protected Map<String, Supplier<?>> getDefaultConverterSupplierMap() {
                // For the purpose of this test the map can be empty.
                return Collections.emptyMap();
            }
        };

        // Invoke the method under test.
        String footer = layout.getFileFooter();

        // Build the expected result using the same line separator constant
        // that the implementation uses.
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";

        // Verify that the returned footer matches the expected string exactly.
        assertEquals(
                "HTMLLayoutBase#getFileFooter should return a line separator followed by the HTML closing tags",
                expected,
                footer);
    }
}
