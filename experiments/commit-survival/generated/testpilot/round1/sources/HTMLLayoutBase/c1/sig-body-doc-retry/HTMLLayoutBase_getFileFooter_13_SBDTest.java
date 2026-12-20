package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class HTMLLayoutBase_getFileFooter_13_SBDTest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is abstract, so we create an anonymous concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Provide a minimal implementation; the map is not used in this test.
                return new HashMap<>();
            }
        };

        String actualFooter = layout.getFileFooter();

        // The implementation appends a line separator followed by the closing tags.
        String expectedFooter = System.getProperty("line.separator") + "</body></html>";

        assertEquals(
                "HTMLLayoutBase#getFileFooter should return a line separator followed by </body></html>",
                expectedFooter,
                actualFooter);
    }
}
