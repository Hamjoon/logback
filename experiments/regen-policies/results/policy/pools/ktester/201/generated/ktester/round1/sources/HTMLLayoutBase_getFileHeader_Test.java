package ch.qos.logback.core.html;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class HTMLLayoutBase_getFileHeader_Test {

    /**
     * Mocked dependency used by {@code HTMLLayoutBase#getFileHeader()}
     */
    @Mock
    private CssBuilder cssBuilderMock;

    /**
     * Concrete instance of the abstract class under test
     */
    private HTMLLayoutBase<Object> layout;

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} required for testing.
     * The abstract method {@code getDefaultConverterSupplierMap} is irrelevant for
     * the header tests, so we return an empty map.  The {@code doLayout} method is
     * also required by {@link Layout}; it is never exercised in these tests,
     * therefore a simple stub implementation is sufficient.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return new HashMap<>();
        }

        @Override
        public String doLayout(Object event) {
            // Not used in the header‑related tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of HTMLLayoutBase
        layout = new TestHTMLLayout();
        // Inject the mocked CssBuilder and a known title
        layout.setCssBuilder(cssBuilderMock);
        layout.setTitle("Test Title");
    }

    /**
     * Provides test data for {@link #getFileHeader_normalCases}.
     *
     * Each {@code Arguments} entry contains:
     * <ul>
     *   <li>description – readable name for the case</li>
     *   <li>title – value passed to {@code setTitle}</li>
     *   <li>cssToAdd – string that the mocked CssBuilder will append</li>
     *   <li>expectedHeader – the exact string that {@code getFileHeader}
     *        should return (line separators are system‑dependent)</li>
     * </ul>
     */
    private static Stream<Arguments> normalHeaderProvider() {
        // same constant used by the class
        String ls = CoreConstants.LINE_SEPARATOR;
        // Helper to build the expected header
        java.util.function.BiFunction<String, String, String> build = (title, css) -> {
            StringBuilder sb = new StringBuilder();
            sb.append("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\"");
            sb.append(" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">").append(ls);
            sb.append("<html>").append(ls);
            sb.append("  <head>").append(ls);
            sb.append("    <title>").append(title).append("</title>").append(ls);
            if (css != null) {
                sb.append(css);
            }
            // line separator added after cssBuilder.addCss(...)
            sb.append(ls);
            sb.append("  </head>").append(ls);
            sb.append("<body>").append(ls);
            return sb.toString();
        };
        return Stream.of(// Default behaviour – default title + default CSS
        Arguments.of("HTMLLayoutBase#getFileHeader - Default behavior", "Logback Log Messages", "<style>body{}</style>", build.apply("Logback Log Messages", "<style>body{}</style>")), // Custom title – CSS unchanged
        Arguments.of("HTMLLayoutBase#getFileHeader - Custom title", "My Custom Log Title", "<style>body{}</style>", build.apply("My Custom Log Title", "<style>body{}</style>")), // Empty title
        Arguments.of("HTMLLayoutBase#getFileHeader - Empty title", "", "<style>body{}</style>", build.apply("", "<style>body{}</style>")), // Null title – StringBuilder will append the literal "null"
        Arguments.of("HTMLLayoutBase#getFileHeader - Null title", null, "<style>body{}</style>", build.apply("null", "<style>body{}</style>")), // Custom CssBuilder that adds two style blocks
        Arguments.of("HTMLLayoutBase#getFileHeader - Custom CssBuilder with multiple style blocks", "Logback Log Messages", "<style>body{background:#fff;}</style>" + ls + "<style>p{color:red;}</style>", build.apply("Logback Log Messages", "<style>body{background:#fff;}</style>" + ls + "<style>p{color:red;}</style>")), // CssBuilder that adds no CSS (empty implementation)
        Arguments.of("HTMLLayoutBase#getFileHeader - CssBuilder that adds no CSS", "Logback Log Messages", "", build.apply("Logback Log Messages", "")));
    }

    @Test
    void getFileHeader_containsExpectedHtmlAndInvokesCssBuilder() {
        // WHEN
        String header = layout.getFileHeader();
        // THEN – verify the structure of the generated header
        assertTrue(header.startsWith("<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""), "Header should start with the DOCTYPE declaration");
        assertTrue(header.contains("<title>Test Title</title>"), "Header should contain the title set via setTitle()");
        assertTrue(header.contains("<body>"), "Header should contain opening <body> tag");
        // Verify that the CssBuilder was asked to add its CSS to the same StringBuilder
        ArgumentCaptor<StringBuilder> sbCaptor = ArgumentCaptor.forClass(StringBuilder.class);
        verify(cssBuilderMock, times(1)).addCss(sbCaptor.capture());
        // The captured StringBuilder should contain everything up to the point where
        // addCss was called (i.e., the header built so far).  We simply ensure it is not null.
        assertNotNull(sbCaptor.getValue(), "CssBuilder should receive a non‑null StringBuilder");
    }

    @Test
    void getFileHeader_respectsCustomTitle() {
        // GIVEN
        layout.setTitle("My Custom Title");
        // WHEN
        String header = layout.getFileHeader();
        // THEN
        assertTrue(header.contains("<title>My Custom Title</title>"), "Header should reflect the custom title");
        verify(cssBuilderMock, times(1)).addCss(any(StringBuilder.class));
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the normal (non‑exceptional) cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalHeaderProvider")
    void getFileHeader_normalCases(String description, String title, String cssToAdd, String expectedHeader) {
        // -----------------------------------------------------------------
        // Arrange – create a mock CssBuilder that appends the supplied CSS
        // -----------------------------------------------------------------
        CssBuilder cssBuilderMock = mock(CssBuilder.class);
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            if (cssToAdd != null) {
                sb.append(cssToAdd);
            }
            return null;
        }).when(cssBuilderMock).addCss(any(StringBuilder.class));
        layout.setCssBuilder(cssBuilderMock);
        // may be null or empty
        layout.setTitle(title);
        // -------------------------------------------------
        // Act
        // -------------------------------------------------
        String actual = layout.getFileHeader();
        // -------------------------------------------------
        // Assert – compare the whole string (including line‑separators)
        // -------------------------------------------------
        assertEquals(expectedHeader, actual, description);
        // Verify that the builder was invoked exactly once
        verify(cssBuilderMock, times(1)).addCss(any(StringBuilder.class));
    }

    @Test
    void getFileHeader_nullCssBuilder_throwsNPE() {
        // Arrange – explicitly set cssBuilder to null
        layout.setCssBuilder(null);
        layout.setTitle("Logback Log Messages");
        // Act & Assert – NPE must propagate
        assertThrows(NullPointerException.class, layout::getFileHeader, "Calling getFileHeader with a null CssBuilder should throw NullPointerException");
    }

    @Test
    void getFileHeader_cssBuilderThrowsUncheckedException_propagates() {
        // Arrange – mock that throws IllegalStateException when addCss is invoked
        CssBuilder throwingBuilder = mock(CssBuilder.class);
        doThrow(new IllegalStateException("boom")).when(throwingBuilder).addCss(any(StringBuilder.class));
        layout.setCssBuilder(throwingBuilder);
        layout.setTitle("Logback Log Messages");
        // Act & Assert – the IllegalStateException must not be caught
        IllegalStateException ex = assertThrows(IllegalStateException.class, layout::getFileHeader, "Exception from CssBuilder should propagate");
        assertEquals("boom", ex.getMessage());
    }
}
