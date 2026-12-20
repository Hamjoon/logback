package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getPresentationFooter_12_SBTest {

    @Test
    public void testGetPresentationFooter() {
        // HTMLLayoutBase is abstract; provide minimal concrete implementation
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationBody(Object event) {
                return "";
            }
        };

        // Invoke the method under test
        String footer = layout.getPresentationFooter();

        // Verify the contract
        assertNotNull("Footer should not be null", footer);
        assertEquals("Footer should close the table element", "</table>", footer);

        // Ensure repeated calls produce the same result (stateless implementation)
        assertEquals("Repeated call should return the same footer", "</table>", layout.getPresentationFooter());
    }
}
