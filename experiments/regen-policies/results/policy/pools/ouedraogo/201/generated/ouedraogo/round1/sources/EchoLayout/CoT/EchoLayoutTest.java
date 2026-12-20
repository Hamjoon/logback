package ch.qos.logback.core.layout;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EchoLayoutTest {

    /**
     * List of public methods (including inherited) for EchoLayout<E>:
     *
     *  - String doLayout(E event)
     *  - void setContext(Context context)
     *  - Context getContext()
     *  - void start()
     *  - void stop()
     *  - boolean isStarted()
     *  - String getFileHeader()
     *  - String getPresentationHeader()
     *  - String getPresentationFooter()
     *  - String getFileFooter()
     *  - String getContentType()
     *  - void setFileHeader(String header)
     *  - void setFileFooter(String footer)
     *  - void setPresentationHeader(String header)
     *  - void setPresentationFooter(String footer)
     */

    /* -------------------------------------------------
     * Basic functionality tests for doLayout(...)
     * ------------------------------------------------- */

    @Test
    public void testDoLayout_AppendsLineSeparator_ToString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "Hello, World!";
        String result = layout.doLayout(input);
        assertThat(result, is(input + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testDoLayout_WithNullEvent_ProducesNullStringAndSeparator() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String result = layout.doLayout(null);
        // In Java, null + "foo" results in the string "nullfoo"
        assertThat(result, is("null" + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testDoLayout_WithEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String result = layout.doLayout("");
        assertThat(result, is("" + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testDoLayout_WithInteger() {
        EchoLayout<Integer> layout = new EchoLayout<>();
        Integer input = 42;
        String result = layout.doLayout(input);
        assertThat(result, is("42" + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testDoLayout_WithCustomObject() {
        EchoLayout<Object> layout = new EchoLayout<>();
        Object obj = new Object() {
            @Override
            public String toString() {
                return "CustomObject";
            }
        };
        String result = layout.doLayout(obj);
        assertThat(result, is("CustomObject" + CoreConstants.LINE_SEPARATOR));
    }

    @Test
    public void testDoLayout_EventContainingLineSeparator() {
        EchoLayout<String> layout = new EchoLayout<>();
        String inner = "line1" + CoreConstants.LINE_SEPARATOR + "line2";
        String result = layout.doLayout(inner);
        // The original line separator should be preserved and an extra one appended
        assertThat(result, is(inner + CoreConstants.LINE_SEPARATOR));
    }

    /* -------------------------------------------------
     * Edge‑case / lifecycle tests (inherited methods)
     * ------------------------------------------------- */

    @Test
    public void testLifecycle_StartAndStop() {
        EchoLayout<String> layout = new EchoLayout<>();
        // By default the layout should not be started
        assertFalse(layout.isStarted());

        layout.start();
        assertTrue(layout.isStarted());

        layout.stop();
        assertFalse(layout.isStarted());
    }

    @Test
    public void testContextManagement() {
        EchoLayout<String> layout = new EchoLayout<>();
        assertNull(layout.getContext());

        // Create a dummy Context implementation (Context is an interface in Logback)
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addStatus(Status status) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
            @Override public void reset() {}
        };

        layout.setContext(dummyContext);
        assertSame(dummyContext, layout.getContext());
    }

    @Test
    public void testHeaderAndFooterSettersAndGetters() {
        EchoLayout<String> layout = new EchoLayout<>();

        layout.setFileHeader("FILE_HEADER");
        layout.setFileFooter("FILE_FOOTER");
        layout.setPresentationHeader("PRES_HEADER");
        layout.setPresentationFooter("PRES_FOOTER");

        assertThat(layout.getFileHeader(), is("FILE_HEADER"));
        assertThat(layout.getFileFooter(), is("FILE_FOOTER"));
        assertThat(layout.getPresentationHeader(), is("PRES_HEADER"));
        assertThat(layout.getPresentationFooter(), is("PRES_FOOTER"));
    }

    @Test
    public void testGetContentType_DefaultIsNull() {
        EchoLayout<String> layout = new EchoLayout<>();
        // The base class does not define a default content type; expecting null
        assertNull(layout.getContentType());
    }
}
