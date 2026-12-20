package ch.qos.logback.core.html;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.pattern.Converter;

/**
 * Test for {@link HTMLLayoutBase#getPresentationFooter()}.
 *
 * <p>The {@code HTMLLayoutBase} class is abstract and, as of Logback 1.5.x,
 * declares two abstract methods:
 *
 * <ul>
 *   <li>{@code getPresentationHeader()}</li>
 *   <li>{@code getDefaultConverterMap()}</li>
 * </ul>
 *
 * The original test only implemented {@code getPresentationHeader()}, causing a
 * compilation error. This fixed version provides a minimal concrete subclass
 * that implements both abstract methods, allowing the test to focus solely on
 * the footer generation logic.
 */
public class HTMLLayoutBase_getPresentationFooter_12_SBTest {

    @Test
    public void testGetPresentationFooter() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                // Header is irrelevant for this test.
                return "";
            }

            @Override
            public Map<String, Converter<Object>> getDefaultConverterMap() {
                // No converters are needed for this test; return an empty map.
                return new HashMap<>();
            }
        };

        // Invoke the method under test.
        String footer = layout.getPresentationFooter();

        // Verify that the footer correctly closes the table element.
        assertEquals("</table>", footer);
    }
}
