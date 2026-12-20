package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EchoLayoutTest {

    /**
     * -----------------------------------------------------------------------
     * Public methods of EchoLayout (including inherited ones)
     * -----------------------------------------------------------------------
     * 1. String doLayout(E event)
     * 2. void setContext(Context context)
     * 3. Context getContext()
     * 4. void start()
     * 5. void stop()
     * 6. boolean isStarted()
     * 7. String getFileHeader()
     * 8. String getPresentationHeader()
     * 9. String getPresentationFooter()
     * 10. String getFileFooter()
     * 11. String getContentType()
     * 12. void setFileHeader(String header)
     * 13. void setFileFooter(String footer)
     * 14. void setPresentationHeader(String header)
     * 15. void setPresentationFooter(String footer)
     * -----------------------------------------------------------------------
     */

    /* -------------------------------------------------
     * Basic test for doLayout – normal string input
     * ------------------------------------------------- */
    @Test
    public void testDoLayoutWithNormalString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "hello world";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }

    /* -------------------------------------------------
     * Edge case: null event – should produce the literal "null"
     * ------------------------------------------------- */
    @Test
    public void testDoLayoutWithNullEvent() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(null));
    }

    /* -------------------------------------------------
     * Edge case: empty string event
     * ------------------------------------------------- */
    @Test
    public void testDoLayoutWithEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String expected = CoreConstants.LINE_SEPARATOR; // "" + line separator
        assertEquals(expected, layout.doLayout(""));
    }

    /* -------------------------------------------------
     * Edge case: object with custom toString()
     * ------------------------------------------------- */
    private static class CustomObj {
        @Override
        public String toString() {
            return "CustomValue";
        }
    }

    @Test
    public void testDoLayoutWithCustomObject() {
        EchoLayout<CustomObj> layout = new EchoLayout<>();
        CustomObj obj = new CustomObj();
        String expected = "CustomValue" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(obj));
    }

    /* -------------------------------------------------
     * Edge case: toString() throws RuntimeException
     * ------------------------------------------------- */
    private static class BadToString {
        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    @Test(expected = RuntimeException.class)
    public void testDoLayoutWhenToStringThrows() {
        EchoLayout<BadToString> layout = new EchoLayout<>();
        layout.doLayout(new BadToString()); // should propagate exception
    }

    /* -------------------------------------------------
     * Tests for LifeCycle methods (start/stop/isStarted)
     * ------------------------------------------------- */
    @Test
    public void testLifeCycleStartStop() {
        EchoLayout<String> layout = new EchoLayout<>();
        // initially not started
        assertFalse(layout.isStarted());

        layout.start();
        assertTrue(layout.isStarted());

        layout.stop();
        assertFalse(layout.isStarted());
    }

    /* -------------------------------------------------
     * Tests for context handling (setContext / getContext)
     * ------------------------------------------------- */
    @Test
    public void testContextHandling() {
        EchoLayout<String> layout = new EchoLayout<>();

        // default context is null
        assertNull(layout.getContext());

        // set to null explicitly – should stay null
        layout.setContext(null);
        assertNull(layout.getContext());

        // Since we do not have a concrete Context implementation in the
        // test classpath, we verify that the method accepts any object that
        // implements the Context interface. We'll create a minimal stub.
        Context stubContext = new Context() {
            // All methods are default/no‑op – we only need the type.
        };
        layout.setContext(stubContext);
        assertSame(stubContext, layout.getContext());
    }

    /* -------------------------------------------------
     * Tests for header/footer getters and setters
     * ------------------------------------------------- */
    @Test
    public void testHeaderFooterSettersAndGetters() {
        EchoLayout<String> layout = new EchoLayout<>();

        // default values are null
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
        assertNull(layout.getContentType());

        // set values
        layout.setFileHeader("FILE_HEADER");
        layout.setFileFooter("FILE_FOOTER");
        layout.setPresentationHeader("PRES_HEADER");
        layout.setPresentationFooter("PRES_FOOTER");

        // verify getters
        assertEquals("FILE_HEADER", layout.getFileHeader());
        assertEquals("FILE_FOOTER", layout.getFileFooter());
        assertEquals("PRES_HEADER", layout.getPresentationHeader());
        assertEquals("PRES_FOOTER", layout.getPresentationFooter());
    }

    /* -------------------------------------------------
     * Edge case: setting headers/footers to null
     * ------------------------------------------------- */
    @Test
    public void testHeaderFooterSetToNull() {
        EchoLayout<String> layout = new EchoLayout<>();

        layout.setFileHeader(null);
        layout.setFileFooter(null);
        layout.setPresentationHeader(null);
        layout.setPresentationFooter(null);

        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
    }

    /* -------------------------------------------------
     * Test getContentType – default is null (no content type defined)
     * ------------------------------------------------- */
    @Test
    public void testGetContentTypeDefault() {
        EchoLayout<String> layout = new EchoLayout<>();
        assertNull(layout.getContentType());
    }

    /* -------------------------------------------------
     * Verify that doLayout always appends the exact line separator
     * ------------------------------------------------- */
    @Test
    public void testDoLayoutLineSeparatorExactMatch() {
        EchoLayout<String> layout = new EchoLayout<>();
        String result = layout.doLayout("test");
        assertThat(result, endsWith(CoreConstants.LINE_SEPARATOR));
        // ensure there is only one line separator appended
        String withoutSeparator = result.substring(0, result.length() - CoreConstants.LINE_SEPARATOR.length());
        assertEquals("test", withoutSeparator);
    }
}
