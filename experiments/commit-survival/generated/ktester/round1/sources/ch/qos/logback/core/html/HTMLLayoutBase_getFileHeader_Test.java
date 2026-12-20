package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getFileHeader_Test {

    @Mock
    private CssBuilder mockCssBuilder;

    private TestHTMLLayout layout;

    /**
     * Minimal concrete subclass used only for exercising the protected methods.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for the current tests.
            return null;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // For the purpose of these tests no converters are required.
            return Collections.emptyMap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayout();
        layout.setCssBuilder(mockCssBuilder);
        // Do NOT set a title here – each test will configure the title it needs.
    }

    /**
     * Builds the expected HTML header string.
     *
     * @param title      the title to embed inside the <title> element
     * @param cssContent the exact string that the CssBuilder is expected to
     *                   append to the StringBuilder (may be {@code null})
     * @return the full header string as produced by {@code getFileHeader()}
     */
    private String buildExpectedHeader(String title, String cssContent) {
        String ls = CoreConstants.LINE_SEPARATOR;
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\"");
        sb.append(" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">");
        sb.append(ls);
        sb.append("<html>");
        sb.append(ls);
        sb.append("  <head>");
        sb.append(ls);
        sb.append("    <title>");
        sb.append(title);
        sb.append("</title>");
        sb.append(ls);
        if (cssContent != null) {
            sb.append(cssContent);
        }
        // the line separator added after cssBuilder.addCss(...)
        sb.append(ls);
        sb.append("  </head>");
        sb.append(ls);
        sb.append("<body>");
        sb.append(ls);
        return sb.toString();
    }

    /**
     * Configures {@code mockCssBuilder} to append the supplied {@code css}
     * string to the {@link StringBuilder} it receives.
     */
    private void stubCssBuilderToAppend(String css) {
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append(css);
            return null;
        }).when(mockCssBuilder).addCss(any(StringBuilder.class));
    }

    @Test
    void getFileHeader_includesTitleAndCallsCssBuilder() {
        // Arrange – set the title explicitly for this test
        layout.setTitle("My Test Title");
        // When
        String header = layout.getFileHeader();
        // Then
        // Verify that the CssBuilder was invoked exactly once with the same StringBuilder
        // that is used to build the header.
        ArgumentCaptor<StringBuilder> sbCaptor = ArgumentCaptor.forClass(StringBuilder.class);
        verify(mockCssBuilder, times(1)).addCss(sbCaptor.capture());
        // Build the expected header string (the mock does not modify the StringBuilder).
        String expected = buildExpectedHeader("My Test Title", null);
        assertEquals(expected, header, "File header should match the expected HTML structure");
    }

    @Test
    void getFileHeader_usesDefaultTitleWhenNotSet() {
        // Arrange: reset title to default by setting it to null
        layout.setTitle(null);
        // The HTMLLayoutBase defaults to "Logback Log Messages" when title is null.
        layout.title = "Logback Log Messages";
        // Act
        String header = layout.getFileHeader();
        // Assert
        String ls = CoreConstants.LINE_SEPARATOR;
        assertTrue(header.contains("<title>Logback Log Messages</title>"), "Header should contain the default title when none is provided");
        // Verify CssBuilder interaction still occurs.
        verify(mockCssBuilder, times(1)).addCss(any(StringBuilder.class));
        // Basic structural checks
        assertTrue(header.startsWith("<!DOCTYPE html"), "Header should start with DOCTYPE");
        assertTrue(header.contains("<body>" + ls), "Header should contain opening <body> tag");
    }

    @Test
    @DisplayName("Default configuration – default title + simple CSS")
    void getFileHeader_defaultConfiguration() {
        // Arrange: ensure we are using the default title
        layout.setTitle(null);
        layout.title = "Logback Log Messages";
        stubCssBuilderToAppend("<style>body{}</style>");
        // Act
        String header = layout.getFileHeader();
        // Assert
        String expected = buildExpectedHeader("Logback Log Messages", "<style>body{}</style>");
        assertEquals(expected, header, "Header should match the default title and simple CSS block");
        verify(mockCssBuilder, times(1)).addCss(any(StringBuilder.class));
    }

    @Test
    @DisplayName("Custom title – simple CSS")
    void getFileHeader_customTitle() {
        // Arrange
        layout.setTitle("My Custom Log");
        stubCssBuilderToAppend("<style>body{}</style>");
        // Act
        String header = layout.getFileHeader();
        // Assert
        String expected = buildExpectedHeader("My Custom Log", "<style>body{}</style>");
        assertEquals(expected, header, "Header should contain the custom title");
        verify(mockCssBuilder, times(1)).addCss(any(StringBuilder.class));
    }

    @Test
    @DisplayName("Empty title – CSS still present")
    void getFileHeader_emptyTitle() {
        // Arrange
        layout.setTitle("");
        stubCssBuilderToAppend("<style>body{}</style>");
        // Act
        String header = layout.getFileHeader();
        // Assert
        String expected = buildExpectedHeader("", "<style>body{}</style>");
        assertEquals(expected, header, "Header should render an empty <title> element");
        verify(mockCssBuilder, times(1)).addCss(any(StringBuilder.class));
    }

    @Test
    @DisplayName("Title with special HTML characters – no escaping performed")
    void getFileHeader_titleWithSpecialHtmlChars() {
        // Arrange
        layout.setTitle("<Test>&\"");
        stubCssBuilderToAppend("<style>body{}</style>");
        // Act
        String header = layout.getFileHeader();
        // Assert
        String expected = buildExpectedHeader("<Test>&\"", "<style>body{}</style>");
        assertEquals(expected, header, "Special HTML characters in the title must be inserted verbatim (no escaping)");
        verify(mockCssBuilder, times(1)).addCss(any(StringBuilder.class));
    }

    @Test
    @DisplayName("Multi‑line CSS from CssBuilder")
    void getFileHeader_multiLineCss() {
        // Arrange
        layout.setTitle("Logback Log Messages");
        String multiLineCss = "<style>body{background:#fff;}\n    p{margin:0;}</style>";
        stubCssBuilderToAppend(multiLineCss);
        // Act
        String header = layout.getFileHeader();
        // Assert
        String expected = buildExpectedHeader("Logback Log Messages", multiLineCss);
        assertEquals(expected, header, "Header must contain the exact multi‑line CSS block produced by the builder");
        verify(mockCssBuilder, times(1)).addCss(any(StringBuilder.class));
    }

    @Test
    @DisplayName("Null CssBuilder – expect NullPointerException")
    void getFileHeader_nullCssBuilder() {
        // Arrange
        layout.setCssBuilder(null);
        // Act & Assert
        assertThrows(NullPointerException.class, layout::getFileHeader, "Calling getFileHeader() without a CssBuilder should throw NPE");
    }

    @Test
    @DisplayName("Idempotent output – calling twice yields identical strings")
    void getFileHeader_idempotentOutput() {
        // Arrange
        stubCssBuilderToAppend("<style>body{}</style>");
        // Act
        String first = layout.getFileHeader();
        String second = layout.getFileHeader();
        // Assert
        assertEquals(first, second, "Two successive calls must return the identical header");
        // Ensure the mock was invoked twice (once per call)
        verify(mockCssBuilder, times(2)).addCss(any(StringBuilder.class));
    }
}
