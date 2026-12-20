package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Fixed test for {@link HTMLLayoutBase#getPresentationFooter()}.
 * The abstract {@code HTMLLayoutBase} now has its additional abstract method
 * {@code getDefaultConverterSupplierMap()} overridden with a minimal stub.
 */
public class HTMLLayoutBase_getPresentationFooter_12_SBTest {

    @Test
    public void testGetPresentationFooter() {
        // Provide a minimal concrete implementation of the abstract class
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationBody(Object event) {
                return "";
            }

            // New abstract method introduced in HTMLLayoutBase – return an empty map.
            @Override
            protected Map<String, Supplier<?>> getDefaultConverterSupplierMap() {
                return Collections.emptyMap();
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
