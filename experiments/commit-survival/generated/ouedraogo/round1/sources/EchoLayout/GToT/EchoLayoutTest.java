package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EchoLayout}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>All public methods (both declared in {@code EchoLayout} and inherited from {@code LayoutBase} / {@code Layout}).</li>
 *   <li>Typical usage scenarios.</li>
 *   <li>Edge‑case handling (null events, empty strings, objects with custom {@code toString()}, etc.).</li>
 *   <li>Lifecycle behaviour (start / stop) and default values of inherited getters.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used – only real objects that can be instantiated via the public API.</p>
 */
public class EchoLayoutTest {

    /*** --------------------------------------------------------------------
     *  1.  Public method list (for reference)
     *
     *  Declared in EchoLayout:
     *      String doLayout(E event)
     *
     *  Inherited from LayoutBase / Layout:
     *      void setContext(Context context)
     *      Context getContext()
     *      void start()
     *      void stop()
     *      boolean isStarted()
     *      String getFileHeader()
     *      String getPresentationHeader()
     *      String getPresentationFooter()
     *      String getFileFooter()
     *      String getContentType()
     *      void setFileHeader(String header)
     *      void setFileFooter(String footer)
     *      void setPresentationHeader(String header)
     *      void setPresentationFooter(String footer)
     * -------------------------------------------------------------------*/

    /*** --------------------------------------------------------------------
     *  2.  Basic functional tests for doLayout(E)
     * -------------------------------------------------------------------*/

    @Test
    public void doLayout_WithSimpleString_ShouldAppendLineSeparator() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "hello world";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }

    @Test
    public void doLayout_WithEmptyString_ShouldReturnOnlyLineSeparator() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "";
        String expected = CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }

    @Test
    public void doLayout_WithNullEvent_ShouldReturnLiteralNullPlusLineSeparator() {
        EchoLayout<Object> layout = new EchoLayout<>();
        // Java string concatenation treats null as the literal "null"
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(null));
    }

    @Test
    public void doLayout_WithObjectHavingCustomToString_ShouldUseThatRepresentation() {
        EchoLayout<Object> layout = new EchoLayout<>();
        Object custom = new Object() {
            @Override
            public String toString() {
                return "CustomObjectRepresentation";
            }
        };
        String expected = "CustomObjectRepresentation" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(custom));
    }

    @Test
    public void doLayout_WithStringContainingLineSeparator_ShouldPreserveOriginalSeparators() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "line1" + CoreConstants.LINE_SEPARATOR + "line2";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }

    /*** --------------------------------------------------------------------
     *  3.  Tests for inherited lifecycle methods
     * -------------------------------------------------------------------*/

    @Test
    public void lifecycle_StartAndStop_ShouldToggleIsStartedFlag() {
        EchoLayout<String> layout = new EchoLayout<>();
        // Initially not started
        assertFalse(layout.isStarted());

        layout.start();
        assertTrue(layout.isStarted());

        layout.stop();
        assertFalse(layout.isStarted());
    }

    @Test
    public void doLayout_ShouldWorkRegardlessOfLifecycleState() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "test";

        // Not started yet
        assertEquals(input + CoreConstants.LINE_SEPARATOR, layout.doLayout(input));

        layout.start();
        assertEquals(input + CoreConstants.LINE_SEPARATOR, layout.doLayout(input));

        layout.stop();
        assertEquals(input + CoreConstants.LINE_SEPARATOR, layout.doLayout(input));
    }

    /*** --------------------------------------------------------------------
     *  4.  Tests for default values of inherited getters / setters
     * -------------------------------------------------------------------*/

    @Test
    public void defaultHeaderFooterValues_ShouldBeNull() {
        EchoLayout<String> layout = new EchoLayout<>();

        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
        assertNull(layout.getContentType());
    }

    @Test
    public void setAndGetHeaderFooter_ShouldReturnAssignedValues() {
        EchoLayout<String> layout = new EchoLayout<>();

        layout.setFileHeader("FILE_HEADER");
        layout.setFileFooter("FILE_FOOTER");
        layout.setPresentationHeader("PRES_HEADER");
        layout.setPresentationFooter("PRES_FOOTER");

        assertEquals("FILE_HEADER", layout.getFileHeader());
        assertEquals("FILE_FOOTER", layout.getFileFooter());
        assertEquals("PRES_HEADER", layout.getPresentationHeader());
        assertEquals("PRES_FOOTER", layout.getPresentationFooter());
    }

    /*** --------------------------------------------------------------------
     *  5.  Edge‑case: using a mutable object that changes its toString() result
     * -------------------------------------------------------------------*/

    @Test
    public void doLayout_WithMutableObject_ShouldCaptureCurrentToStringValue() {
        EchoLayout<Object> layout = new EchoLayout<>();

        class Mutable {
            private String value = "first";

            @Override
            public String toString() {
                return value;
            }

            void setValue(String v) {
                this.value = v;
            }
        }

        Mutable mutable = new Mutable();
        // First call – should capture "first"
        assertEquals("first" + CoreConstants.LINE_SEPARATOR, layout.doLayout(mutable));

        // Change internal state
        mutable.setValue("second");
        // Second call – should capture "second"
        assertEquals("second" + CoreConstants.LINE_SEPARATOR, layout.doLayout(mutable));
    }

    /*** --------------------------------------------------------------------
     *  6.  Verify that EchoLayout does not alter the supplied event reference
     * -------------------------------------------------------------------*/

    @Test
    public void doLayout_ShouldNotModifyInputObject() {
        EchoLayout<StringBuilder> layout = new EchoLayout<>();
        StringBuilder sb = new StringBuilder("original");
        String result = layout.doLayout(sb);
        // Result must be the string representation plus line separator
        assertEquals(sb.toString() + CoreConstants.LINE_SEPARATOR, result);
        // The original StringBuilder must remain unchanged
        assertEquals("original", sb.toString());
    }
}
