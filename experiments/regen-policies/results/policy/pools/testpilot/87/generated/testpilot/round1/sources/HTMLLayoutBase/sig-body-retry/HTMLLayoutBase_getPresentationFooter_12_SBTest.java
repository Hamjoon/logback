package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPresentationFooter_12_SBTest {

    @Test
    public void testGetPresentationFooter() {
        // HTMLLayoutBase is abstract, so we create an anonymous concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // The concrete implementation can simply return an empty map for this test.
                return Collections.emptyMap();
            }
        };

        String footer = layout.getPresentationFooter();
        assertEquals("</table>" + CoreConstants.LINE_SEPARATOR, footer);
    }
}
