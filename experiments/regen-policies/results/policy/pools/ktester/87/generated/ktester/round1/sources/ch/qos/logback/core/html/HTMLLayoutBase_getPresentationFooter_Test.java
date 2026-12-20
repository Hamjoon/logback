package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import static org.mockito.Mockito.*;

class HTMLLayoutBase_getPresentationFooter_Test {

    /**
     * Concrete instance of the abstract class used for testing.
     */
    private HTMLLayoutBase<String> layout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of HTMLLayoutBase.
        layout = new HTMLLayoutBase<String>() {

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The default converter map is not used by getPresentationFooter(),
                // so returning an empty map is sufficient.
                return Collections.emptyMap();
            }

            @Override
            public String doLayout(String event) {
                // Simple implementation sufficient for the tests – just return the event string.
                return event;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; helps GC in larger test suites.
        layout = null;
    }

    @Test
    void getPresentationFooter_returnsClosingTableTag() {
        // Given – the layout instance is already created in @BeforeEach.
        // When
        String footer = layout.getPresentationFooter();
        // Then
        assertEquals("</table>", footer, "HTMLLayoutBase#getPresentationFooter() should return the closing </table> tag");
    }

    @Test
    void getPresentationFooter_isIdempotent() {
        // Given
        String firstCall = layout.getPresentationFooter();
        // When
        String secondCall = layout.getPresentationFooter();
        // Then
        assertEquals(firstCall, secondCall, "Subsequent calls to getPresentationFooter() should return the same value");
    }

    /**
     * After configuring optional properties (pattern, title, cssBuilder) the method
     * must still return exactly "</table>".
     */
    @Test
    void getPresentationFooter_afterConfiguringProperties_stillReturnsClosingTag() {
        // Given – configure optional properties
        layout.setPattern("%msg");
        layout.setTitle("My Custom Title");
        layout.setCssBuilder(mock(CssBuilder.class));
        // When
        String footer = layout.getPresentationFooter();
        // Then
        assertEquals("</table>", footer, "Configuration of pattern, title or cssBuilder must not affect the footer");
    }

    /**
     * After the layout has been started (calling {@code start()}), the footer must
     * remain unchanged.
     */
    @Test
    void getPresentationFooter_afterStart_stillReturnsClosingTag() {
        // Given – start the layout (the start method may set internal flags)
        layout.start();
        // When
        String footer = layout.getPresentationFooter();
        // Then
        assertEquals("</table>", footer, "Calling start() must not modify the footer string");
    }

    /**
     * Call {@code getPresentationFooter()} twice consecutively and assert that both
     * returned strings are equal in content but are distinct objects (different
     * references).
     */
    @Test
    void getPresentationFooter_twiceReturnsEqualContentDifferentInstances() {
        // When
        String first = layout.getPresentationFooter();
        String second = layout.getPresentationFooter();
        // Then – content equality
        assertEquals(first, second, "Both calls should return the same string content");
        // And – distinct object references
        assertNotSame(first, second, "Each call should produce a distinct String instance");
    }

    /**
     * Ensure that the method never returns {@code null} under any circumstance.
     */
    @Test
    void getPresentationFooter_neverReturnsNull() {
        // When
        String footer = layout.getPresentationFooter();
        // Then
        assertNotNull(footer, "getPresentationFooter() must never return null");
    }
}
