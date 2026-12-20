package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoLayoutTest {

    /*** -----------------------------------------------------------------------
     *  List of public methods (including inherited ones) that belong to EchoLayout
     *  -----------------------------------------------------------------------
     *
     *  1. String doLayout(E event)
     *
     *  Inherited from LayoutBase / Layout / ContextAwareBase / LifeCycle
     *
     *  2. void setContext(Context context)
     *  3. Context getContext()
     *  4. void start()
     *  5. void stop()
     *  6. boolean isStarted()
     *  7. String getFileHeader()
     *  8. String getPresentationHeader()
     *  9. String getPresentationFooter()
     * 10. String getFileFooter()
     * 11. String getContentType()
     * 12. void setFileHeader(String header)
     * 13. void setFileFooter(String footer)
     * 14. void setPresentationHeader(String header)
     * 15. void setPresentationFooter(String footer)
     * ----------------------------------------------------------------------- ***/

    /* -------------------------------------------------
     *  Basic tests for doLayout(E)
     * ------------------------------------------------- */

    @Test
    public void testDoLayoutWithString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "Hello, world!";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }

    @Test
    public void testDoLayoutWithEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "";
        String expected = CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }

    @Test
    public void testDoLayoutWithNullEvent() {
        EchoLayout<Object> layout = new EchoLayout<>();
        // Java concatenates "null" when a null reference is added to a String
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(null));
    }

    private static class ToStringReturnsNull {
        @Override
        public String toString() {
            return null;   // deliberately return null
        }
    }

    @Test
    public void testDoLayoutObjectWithNullToString() {
        EchoLayout<Object> layout = new EchoLayout<>();
        Object obj = new ToStringReturnsNull();
        // The concatenation will treat the null result of toString() as the string "null"
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(obj));
    }

    /* -------------------------------------------------
     *  Lifecycle related tests (start / stop / isStarted)
     * ------------------------------------------------- */

    @Test
    public void testLifecycleStartStop() {
        EchoLayout<Object> layout = new EchoLayout<>();
        // By default a LayoutBase is not started
        assertFalse(layout.isStarted());

        layout.start();
        assertTrue(layout.isStarted());

        layout.stop();
        assertFalse(layout.isStarted());
    }

    /* -------------------------------------------------
     *  Context handling tests
     * ------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        EchoLayout<Object> layout = new EchoLayout<>();
        // No concrete Context implementation is provided; using null is acceptable
        layout.setContext(null);
        assertNull(layout.getContext());

        // If a real Context implementation were available we would test it here.
    }

    /* -------------------------------------------------
     *  Header / Footer getter‑setter tests
     * ------------------------------------------------- */

    @Test
    public void testFileHeaderSetterGetter() {
        EchoLayout<Object> layout = new EchoLayout<>();
        assertNull(layout.getFileHeader());

        String header = "FILE-HEADER";
        layout.setFileHeader(header);
        assertEquals(header, layout.getFileHeader());

        layout.setFileHeader(null);
        assertNull(layout.getFileHeader());
    }

    @Test
    public void testFileFooterSetterGetter() {
        EchoLayout<Object> layout = new EchoLayout<>();
        assertNull(layout.getFileFooter());

        String footer = "FILE-FOOTER";
        layout.setFileFooter(footer);
        assertEquals(footer, layout.getFileFooter());

        layout.setFileFooter(null);
        assertNull(layout.getFileFooter());
    }

    @Test
    public void testPresentationHeaderSetterGetter() {
        EchoLayout<Object> layout = new EchoLayout<>();
        assertNull(layout.getPresentationHeader());

        String header = "PRESENTATION-HEADER";
        layout.setPresentationHeader(header);
        assertEquals(header, layout.getPresentationHeader());

        layout.setPresentationHeader(null);
        assertNull(layout.getPresentationHeader());
    }

    @Test
    public void testPresentationFooterSetterGetter() {
        EchoLayout<Object> layout = new EchoLayout<>();
        assertNull(layout.getPresentationFooter());

        String footer = "PRESENTATION-FOOTER";
        layout.setPresentationFooter(footer);
        assertEquals(footer, layout.getPresentationFooter());

        layout.setPresentationFooter(null);
        assertNull(layout.getPresentationFooter());
    }

    @Test
    public void testGetContentTypeDefault() {
        EchoLayout<Object> layout = new EchoLayout<>();
        // LayoutBase returns null by default for content type unless overridden
        assertNull(layout.getContentType());
    }

    /* -------------------------------------------------
     *  Edge‑case validation for doLayout concerning line separator
     * ------------------------------------------------- */

    @Test
    public void testDoLayoutAddsExactlyOneLineSeparator() {
        EchoLayout<String> layout = new EchoLayout<>();
        String result = layout.doLayout("test");
        // The result must end with the LINE_SEPARATOR and must not contain it elsewhere
        assertTrue(result.endsWith(CoreConstants.LINE_SEPARATOR));
        String withoutSeparator = result.substring(0, result.length() - CoreConstants.LINE_SEPARATOR.length());
        assertEquals("test", withoutSeparator);
    }
}
