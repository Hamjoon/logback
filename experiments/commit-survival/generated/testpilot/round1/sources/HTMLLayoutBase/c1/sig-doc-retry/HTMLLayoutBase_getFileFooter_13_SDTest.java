package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SDTest {

    @Test
    public void testGetFileFooter() {
        // HTMLLayoutBase is abstract; provide a minimal concrete implementation.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the concrete implementation is irrelevant for this test.
                return new HashMap<>();
            }
        };

        String actualFooter = layout.getFileFooter();

        String expectedFooter = "</table>" + CoreConstants.LINE_SEPARATOR
                + "</body>" + CoreConstants.LINE_SEPARATOR
                + "</html>" + CoreConstants.LINE_SEPARATOR;

        assertEquals("HTMLLayoutBase#getFileFooter() should return the standard HTML footer",
                expectedFooter, actualFooter);
    }
}
