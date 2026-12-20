package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EchoLayoutTest {

    /**
     * Verify that a normal non‑null event is echoed correctly
     * – the event's {@code toString()} value is returned followed by a single
     * line‑separator defined in {@link CoreConstants#LINE_SEPARATOR}.
     */
    @Test
    public void doLayout_AppendsLineSeparator_ToStringValue() {
        EchoLayout<String> layout = new EchoLayout<>();
        String event = "sample message";

        String result = layout.doLayout(event);

        assertThat(result, is(event + CoreConstants.LINE_SEPARATOR));
    }

    /**
     * When the event is {@code null} the string literal “null” is produced
     * (Java’s string concatenation converts {@code null} to “null”). The
     * result must still end with the line separator.
     */
    @Test
    public void doLayout_NullEvent_ReturnsLiteralNullPlusSeparator() {
        EchoLayout<Object> layout = new EchoLayout<>();

        String result = layout.doLayout(null);

        assertThat(result, is("null" + CoreConstants.LINE_SEPARATOR));
    }

    /**
     * An empty string should be returned as just the line separator.
     */
    @Test
    public void doLayout_EmptyString_ReturnsOnlySeparator() {
        EchoLayout<String> layout = new EchoLayout<>();

        String result = layout.doLayout("");

        assertThat(result, is("" + CoreConstants.LINE_SEPARATOR));
    }

    /**
     * Verify handling of a custom object whose {@code toString()} returns a
     * multi‑line value. The layout must *not* add extra line separators –
     * only a single one at the very end.
     */
    @Test
    public void doLayout_CustomObject_MultiLineToString() {
        EchoLayout<Object> layout = new EchoLayout<>();

        Object event = new Object() {
            @Override
            public String toString() {
                return "line1\nline2";
            }
        };

        String result = layout.doLayout(event);

        assertThat(result, is("line1\nline2" + CoreConstants.LINE_SEPARATOR));
        // ensure there is exactly one trailing separator
        assertThat(result, endsWith(CoreConstants.LINE_SEPARATOR));
        assertThat(result.substring(0, result.length() - CoreConstants.LINE_SEPARATOR.length())
                .contains(CoreConstants.LINE_SEPARATOR), is(true));
    }

    /**
     * The layout inherits the {@link LifeCycle} contract from {@link LayoutBase}.
     * By default it is not started. After calling {@code start()} it reports
     * as started, and after {@code stop()} it reports as not started.
     */
    @Test
    public void lifecycle_StartAndStop_BehaveAsExpected() {
        EchoLayout<String> layout = new EchoLayout<>();

        assertFalse("Initially not started", layout.isStarted());

        layout.start();
        assertTrue("After start() it should be started", layout.isStarted());

        layout.stop();
        assertFalse("After stop() it should not be started", layout.isStarted());
    }

    /**
     * The layout does not override any of the header/footer/content‑type
     * methods from {@link LayoutBase}. All of them should therefore return
     * {@code null} (the default in the base class).
     */
    @Test
    public void inheritedHeaderAndFooterMethods_ReturnNull() {
        EchoLayout<String> layout = new EchoLayout<>();

        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
        assertNull(layout.getContentType());
    }

    /**
     * Re‑using the same layout instance for many calls must always produce a
     * fresh result – there is no internal state that leaks between calls.
     */
    @Test
    public void doLayout_MultipleCalls_StatelessBehaviour() {
        EchoLayout<Integer> layout = new EchoLayout<>();

        String first = layout.doLayout(1);
        String second = layout.doLayout(2);
        String third = layout.doLayout(1); // repeat first value

        assertThat(first, is("1" + CoreConstants.LINE_SEPARATOR));
        assertThat(second, is("2" + CoreConstants.LINE_SEPARATOR));
        assertThat(third, is(first));
    }
}
