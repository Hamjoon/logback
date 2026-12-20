package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EchoLayoutTest {

    /**
     * Verify that {@link EchoLayout#doLayout(Object)} appends the platform line separator
     * to a normal, non‑null string.
     */
    @Test
    public void testDoLayoutAppendsLineSeparator() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "Hello, world!";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals("doLayout should append LINE_SEPARATOR", expected, layout.doLayout(input));
    }

    /**
     * Verify that the layout works with an arbitrary object type (Integer in this case)
     * and still appends the line separator.
     */
    @Test
    public void testDoLayoutWithNonStringObject() {
        EchoLayout<Integer> layout = new EchoLayout<>();
        Integer input = 42;
        String expected = input.toString() + CoreConstants.LINE_SEPARATOR;
        assertEquals("doLayout should convert non‑String objects via toString()", expected, layout.doLayout(input));
    }

    /**
     * Verify the behaviour when the supplied event is {@code null}.
     * The implementation uses string concatenation, which results in the literal
     * "null" followed by the line separator.
     */
    @Test
    public void testDoLayoutWithNullEvent() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals("doLayout should handle null events gracefully", expected, layout.doLayout(null));
    }

    /**
     * The {@link LayoutBase} implements {@link LifeCycle}.  These tests ensure that
     * the default lifecycle implementation works as expected.
     */
    @Test
    public void testLifecycleStartStop() {
        EchoLayout<String> layout = new EchoLayout<>();

        // Initially the layout is not started.
        assertFalse("Layout should not be started initially", layout.isStarted());

        // Starting the layout marks it as started.
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Starting again must keep the state started (idempotent).
        layout.start();
        assertTrue("Layout should remain started after second start()", layout.isStarted());

        // Stopping the layout clears the started flag.
        layout.stop();
        assertFalse("Layout should not be started after stop()", layout.isStarted());
    }

    /**
     * Verify that the header/footer setters and getters inherited from
     * {@link LayoutBase} work correctly.
     */
    @Test
    public void testHeaderFooterAccessors() {
        EchoLayout<String> layout = new EchoLayout<>();

        String fileHeader = "FILE_HEADER";
        String fileFooter = "FILE_FOOTER";
        String presentationHeader = "PRES_HEADER";
        String presentationFooter = "PRES_FOOTER";

        layout.setFileHeader(fileHeader);
        layout.setFileFooter(fileFooter);
        layout.setPresentationHeader(presentationHeader);
        layout.setPresentationFooter(presentationFooter);

        assertEquals("File header should be stored and returned", fileHeader, layout.getFileHeader());
        assertEquals("File footer should be stored and returned", fileFooter, layout.getFileFooter());
        assertEquals("Presentation header should be stored and returned", presentationHeader, layout.getPresentationHeader());
        assertEquals("Presentation footer should be stored and returned", presentationFooter, layout.getPresentationFooter());
    }

    /**
     * By default {@link LayoutBase#getContentType()} returns {@code null} unless the
     * subclass overrides it.  EchoLayout does not override, so we expect {@code null}.
     */
    @Test
    public void testDefaultContentTypeIsNull() {
        EchoLayout<String> layout = new EchoLayout<>();
        assertThat("Content type should be null by default", layout.getContentType(), nullValue());
    }

    /**
     * Ensure that the constant {@link CoreConstants#LINE_SEPARATOR} is non‑null and
     * matches the system property line separator.  This is a sanity check that the
     * test expectations are built on a reliable constant.
     */
    @Test
    public void testLineSeparatorConstant() {
        assertNotNull("CoreConstants.LINE_SEPARATOR must not be null", CoreConstants.LINE_SEPARATOR);
        assertThat("LINE_SEPARATOR should equal System line separator",
                CoreConstants.LINE_SEPARATOR, equalTo(System.getProperty("line.separator")));
    }
}
