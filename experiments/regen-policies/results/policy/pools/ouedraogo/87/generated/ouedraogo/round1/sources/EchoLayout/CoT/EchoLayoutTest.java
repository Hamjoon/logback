package ch.qos.logback.core.layout;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EchoLayoutTest {

    /**
     * -----------------------------------------------------------------------
     *  List of public methods (including inherited ones) of EchoLayout<E>
     * -----------------------------------------------------------------------
     *
     * 1. String doLayout(E event)                         – declared in EchoLayout
     * 2. void setContext(Context context)                – inherited from LayoutBase / ContextAwareBase
     * 3. Context getContext()                             – inherited from LayoutBase / ContextAwareBase
     * 4. void start()                                     – inherited from LayoutBase / LifeCycle
     * 5. void stop()                                      – inherited from LayoutBase / LifeCycle
     * 6. boolean isStarted()                              – inherited from LayoutBase / LifeCycle
     * 7. String getFileHeader()                           – inherited from LayoutBase
     * 8. String getPresentationHeader()                   – inherited from LayoutBase
     * 9. String getPresentationFooter()                   – inherited from LayoutBase
     *10. String getFileFooter()                           – inherited from LayoutBase
     *11. String getContentType()                         – inherited from LayoutBase
     *12. void setFileHeader(String header)               – inherited from LayoutBase
     *13. void setFileFooter(String footer)               – inherited from LayoutBase
     *14. void setPresentationHeader(String header)      – inherited from LayoutBase
     *15. void setPresentationFooter(String footer)       – inherited from LayoutBase
     *
     * The tests below cover each of these public methods.
     */

    // -----------------------------------------------------------------------
    //  Basic functionality tests for doLayout(...)
    // -----------------------------------------------------------------------

    @Test
    public void testDoLayoutWithString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "Hello, World!";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals("doLayout should concatenate input and line separator",
                expected, layout.doLayout(input));
    }

    @Test
    public void testDoLayoutWithInteger() {
        EchoLayout<Integer> layout = new EchoLayout<>();
        Integer input = 12345;
        String expected = input.toString() + CoreConstants.LINE_SEPARATOR;
        assertEquals("doLayout should handle non‑String objects by using toString()",
                expected, layout.doLayout(input));
    }

    @Test
    public void testDoLayoutWithEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "";
        String expected = CoreConstants.LINE_SEPARATOR;
        assertEquals("Empty input should result in only the line separator",
                expected, layout.doLayout(input));
    }

    @Test
    public void testDoLayoutWithNull() {
        EchoLayout<Object> layout = new EchoLayout<>();
        // In Java, null + "something" results in the literal "nullsomething"
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals("null event should be converted to the string \"null\" plus line separator",
                expected, layout.doLayout(null));
    }

    // -----------------------------------------------------------------------
    //  Lifecycle related tests (start / stop / isStarted)
    // -----------------------------------------------------------------------

    @Test
    public void testLifecycleStartStop() {
        EchoLayout<String> layout = new EchoLayout<>();
        assertFalse("Initially the layout must not be started", layout.isStarted());

        layout.start();
        assertTrue("After start() the layout must be reported as started", layout.isStarted());

        layout.stop();
        assertFalse("After stop() the layout must be reported as not started", layout.isStarted());
    }

    // -----------------------------------------------------------------------
    //  Header / footer / content‑type related tests
    // -----------------------------------------------------------------------

    @Test
    public void testDefaultHeadersAndFootersAreNull() {
        EchoLayout<String> layout = new EchoLayout<>();

        assertNull("Default file header should be null", layout.getFileHeader());
        assertNull("Default presentation header should be null", layout.getPresentationHeader());
        assertNull("Default presentation footer should be null", layout.getPresentationFooter());
        assertNull("Default file footer should be null", layout.getFileFooter());
        assertNull("Default content type should be null", layout.getContentType());
    }

    @Test
    public void testSetAndGetFileHeader() {
        EchoLayout<String> layout = new EchoLayout<>();
        String header = "FILE_HEADER";
        layout.setFileHeader(header);
        assertEquals("File header should be returned correctly", header, layout.getFileHeader());
    }

    @Test
    public void testSetAndGetFileFooter() {
        EchoLayout<String> layout = new EchoLayout<>();
        String footer = "FILE_FOOTER";
        layout.setFileFooter(footer);
        assertEquals("File footer should be returned correctly", footer, layout.getFileFooter());
    }

    @Test
    public void testSetAndGetPresentationHeader() {
        EchoLayout<String> layout = new EchoLayout<>();
        String header = "PRESENTATION_HEADER";
        layout.setPresentationHeader(header);
        assertEquals("Presentation header should be returned correctly", header, layout.getPresentationHeader());
    }

    @Test
    public void testSetAndGetPresentationFooter() {
        EchoLayout<String> layout = new EchoLayout<>();
        String footer = "PRESENTATION_FOOTER";
        layout.setPresentationFooter(footer);
        assertEquals("Presentation footer should be returned correctly", footer, layout.getPresentationFooter());
    }

    // -----------------------------------------------------------------------
    //  Context handling tests (inherited from ContextAwareBase)
    // -----------------------------------------------------------------------

    @Test
    public void testContextSetAndGet() {
        EchoLayout<String> layout = new EchoLayout<>();
        // Use a minimal stub implementation of Context – we can use an anonymous class
        Context dummyContext = new Context() {
            // All methods are default/no‑op for the purpose of this test
            public String getName() { return "dummy"; }
            public void setName(String name) {}
            public void addStatus(Status status) {}
            public void addInfo(String msg) {}
            public void addInfo(String msg, Throwable ex) {}
            public void addWarn(String msg) {}
            public void addWarn(String msg, Throwable ex) {}
            public void addError(String msg) {}
            public void addError(String msg, Throwable ex) {}
            public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
            public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
            public void addLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
            public void removeLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
            public void start() {}
            public void stop() {}
            public boolean isStarted() { return true; }
        };

        layout.setContext(dummyContext);
        assertSame("The context retrieved must be the same instance that was set", dummyContext, layout.getContext());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case test: very large input string (performance / memory sanity)
    // -----------------------------------------------------------------------

    @Test
    public void testDoLayoutWithVeryLargeString() {
        EchoLayout<String> layout = new EchoLayout<>();
        // Build a large string (e.g., 100,000 'a's)
        StringBuilder sb = new StringBuilder(100_000);
        for (int i = 0; i < 100_000; i++) {
            sb.append('a');
        }
        String largeInput = sb.toString();

        String result = layout.doLayout(largeInput);
        assertThat("Result length should be input length plus line separator length",
                result.length(), is(largeInput.length() + CoreConstants.LINE_SEPARATOR.length()));
        assertTrue("Result must end with the line separator",
                result.endsWith(CoreConstants.LINE_SEPARATOR));
    }
}
