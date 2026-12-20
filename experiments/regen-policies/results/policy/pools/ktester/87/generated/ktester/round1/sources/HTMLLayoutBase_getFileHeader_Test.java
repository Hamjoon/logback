package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getFileHeader_Test {

    private TestHTMLLayout layout;

    @Mock
    private CssBuilder cssBuilderMock;

    /**
     * Minimal concrete implementation of HTMLLayoutBase for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        // HTMLLayoutBase is abstract because it requires an implementation of doLayout.
        // For the purpose of these tests we simply return an empty string.
        @Override
        public String doLayout(String event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestHTMLLayout();
        // By default we keep the title that the base class defines
        // ("Logback Log Messages") – individual tests will override it as needed.
        layout.setCssBuilder(cssBuilderMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        Mockito.reset(cssBuilderMock);
    }

    @Test
    void getFileHeader_returnsExpectedHtmlAndInvokesCssBuilder() {
        // When
        String header = layout.getFileHeader();
        // Then – basic structural checks
        assertNotNull(header, "Header should not be null");
        assertTrue(header.contains("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""), "Doctype declaration missing");
        assertTrue(header.contains("<html>"), "<html> tag missing");
        assertTrue(header.contains("<head>"), "<head> tag missing");
        assertTrue(header.contains("<title>MyCustomTitle</title>"), "Title not rendered correctly");
        assertTrue(header.contains("<body>"), "<body> tag missing");
        // Verify that CssBuilder.addCss was called exactly once with the same StringBuilder
        ArgumentCaptor<StringBuilder> captor = ArgumentCaptor.forClass(StringBuilder.class);
        verify(cssBuilderMock, times(1)).addCss(captor.capture());
        // The captured StringBuilder should already contain the title fragment before CSS is added
        StringBuilder sbPassed = captor.getValue();
        String partial = sbPassed.toString();
        assertTrue(partial.contains("<title>MyCustomTitle</title>"), "StringBuilder passed to CssBuilder should contain the title");
        // The line separator constant should be used throughout the header
        assertTrue(partial.contains(CoreConstants.LINE_SEPARATOR), "Header should contain line separators defined by CoreConstants");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void standardHeader_defaultTitleAndCssSnippet() {
        // Arrange – mock CssBuilder to append a known CSS snippet
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("<style>body{background:#fff;}</style>");
            return null;
        }).when(cssBuilderMock).addCss(any(StringBuilder.class));
        // Ensure the default title is used
        layout.setTitle("Logback Log Messages");
        // Act
        String header = layout.getFileHeader();
        // Assert – basic structural checks
        assertNotNull(header);
        assertTrue(header.startsWith("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""), "Header must start with the DOCTYPE declaration");
        assertTrue(header.contains("<title>Logback Log Messages</title>"), "Default title must be present");
        assertTrue(header.contains("<style>body{background:#fff;}</style>"), "CSS snippet must be inserted by CssBuilder");
        assertTrue(header.endsWith("<body>" + CoreConstants.LINE_SEPARATOR), "Header must end with <body> and a line separator");
        // Verify CssBuilder interaction
        verify(cssBuilderMock, times(1)).addCss(any(StringBuilder.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void standardHeader_emptyTitle() {
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("<style>body{background:#fff;}</style>");
            return null;
        }).when(cssBuilderMock).addCss(any(StringBuilder.class));
        // empty title
        layout.setTitle("");
        String header = layout.getFileHeader();
        assertTrue(header.contains("<title></title>"), "Header must contain an empty <title></title> element");
        assertTrue(header.contains("<style>body{background:#fff;}</style>"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void header_containsLiteralNullWhenTitleIsNull() {
        // CssBuilder does nothing – we only care about the title handling
        layout.setTitle(null);
        String header = layout.getFileHeader();
        assertTrue(header.contains("<title>null</title>"), "When title is null, StringBuilder appends the literal \"null\"");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFileHeader_throwsNPE_whenCssBuilderIsNull() {
        // deliberately break the contract
        layout.setCssBuilder(null);
        assertThrows(NullPointerException.class, layout::getFileHeader, "Calling getFileHeader with a null CssBuilder must throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(strings = { // three spaces
    "My <Log> \"Title\" & Test", // newline character
    "   ", "\n" })
    void header_containsSpecialTitleExactlyOnce(String specialTitle) {
        // Mock CssBuilder to add a trivial CSS block
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("<style>.dummy{}</style>");
            return null;
        }).when(cssBuilderMock).addCss(any(StringBuilder.class));
        layout.setTitle(specialTitle);
        String header = layout.getFileHeader();
        String expectedTitleTag = "<title>" + specialTitle + "</title>";
        assertTrue(header.contains(expectedTitleTag), "Header must contain the exact title: " + expectedTitleTag);
        // Ensure it appears only once
        assertEquals(1, header.split(expectedTitleTag, -1).length - 1, "Title tag should appear exactly once");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void cssBuilderAddsMultipleSnippetsInOrder() {
        // Mock to add two distinct style blocks
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("<style>.a{color:red;}</style>");
            sb.append("<style>.b{color:blue;}</style>");
            return null;
        }).when(cssBuilderMock).addCss(any(StringBuilder.class));
        layout.setTitle("Logback Log Messages");
        String header = layout.getFileHeader();
        assertTrue(header.indexOf("<style>.a{color:red;}</style>") < header.indexOf("<style>.b{color:blue;}</style>"), "First CSS snippet must appear before the second");
        assertTrue(header.contains("<style>.a{color:red;}</style>"));
        assertTrue(header.contains("<style>.b{color:blue;}</style>"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void cssBuilderDoesNothingProducesHeaderWithoutStyleTags() {
        // Default mock does nothing – no stubbing required
        layout.setTitle("Logback Log Messages");
        String header = layout.getFileHeader();
        assertFalse(header.contains("<style>"), "Header must not contain any <style> tags when CssBuilder adds nothing");
        // Still contains the mandatory parts
        assertTrue(header.contains("<title>Logback Log Messages</title>"));
        assertTrue(header.contains("<body>"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFileHeader_isIdempotent_andCounterRemainsZero() throws Exception {
        // Mock CssBuilder to add a simple snippet
        doAnswer(invocation -> {
            ((StringBuilder) invocation.getArgument(0)).append("<style>.x{}</style>");
            return null;
        }).when(cssBuilderMock).addCss(any(StringBuilder.class));
        layout.setTitle("Logback Log Messages");
        String first = layout.getFileHeader();
        String second = layout.getFileHeader();
        assertEquals(first, second, "Two consecutive calls must return identical strings");
        // Access protected counter via reflection
        Field counterField = HTMLLayoutBase.class.getDeclaredField("counter");
        counterField.setAccessible(true);
        long counterValue = (Long) counterField.get(layout);
        assertEquals(0L, counterValue, "Counter must remain 0 after header generation");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFileHeader_propagatesIllegalStateExceptionFromCssBuilder() {
        doThrow(new IllegalStateException("CSS failure")).when(cssBuilderMock).addCss(any(StringBuilder.class));
        layout.setTitle("Logback Log Messages");
        IllegalStateException ex = assertThrows(IllegalStateException.class, layout::getFileHeader, "Exception from CssBuilder must propagate unchanged");
        assertEquals("CSS failure", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void header_endsWithBodyAndLineSeparator() {
        // Simple CssBuilder that does nothing
        layout.setTitle("Logback Log Messages");
        String header = layout.getFileHeader();
        assertTrue(header.endsWith("<body>" + CoreConstants.LINE_SEPARATOR), "Header must end with <body> followed by the line separator");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFileHeader_propagatesNullPointerExceptionFromCssBuilder() {
        doThrow(new NullPointerException("null inside CSS")).when(cssBuilderMock).addCss(any(StringBuilder.class));
        layout.setTitle("Logback Log Messages");
        NullPointerException ex = assertThrows(NullPointerException.class, layout::getFileHeader, "NullPointerException from CssBuilder must propagate");
        assertEquals("null inside CSS", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getFileHeader_propagatesRuntimeExceptionFromCssBuilder() {
        doThrow(new RuntimeException("CSS failure")).when(cssBuilderMock).addCss(any(StringBuilder.class));
        layout.setTitle("Logback Log Messages");
        RuntimeException ex = assertThrows(RuntimeException.class, layout::getFileHeader, "RuntimeException from CssBuilder must propagate");
        assertEquals("CSS failure", ex.getMessage());
    }
}
