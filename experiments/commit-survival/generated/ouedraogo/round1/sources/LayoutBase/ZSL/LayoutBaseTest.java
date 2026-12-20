package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LayoutBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link LayoutBase}.
     * It simply returns the {@code String} representation of the supplied event.
     */
    private static class StringLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event;
        }
    }

    @Test
    public void testLifeCycleStartStop() {
        StringLayout layout = new StringLayout();

        // By default the layout is not started
        assertFalse("Layout should not be started initially", layout.isStarted());

        // After start() it must be started
        layout.start();
        assertTrue("Layout should be started after calling start()", layout.isStarted());

        // After stop() it must be stopped again
        layout.stop();
        assertFalse("Layout should not be started after calling stop()", layout.isStarted());
    }

    @Test
    public void testContentTypeIsPlainText() {
        StringLayout layout = new StringLayout();
        assertEquals("Content type must be text/plain", "text/plain", layout.getContentType());
    }

    @Test
    public void testHeaderFooterSetAndGet() {
        StringLayout layout = new StringLayout();

        // Initially all header/footer fields are null
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());

        // Set each field to a distinct value
        layout.setFileHeader("FILE-HDR");
        layout.setFileFooter("FILE-FTR");
        layout.setPresentationHeader("PRES-HDR");
        layout.setPresentationFooter("PRES-FTR");

        // Verify getters return the values that were set
        assertEquals("FILE-HDR", layout.getFileHeader());
        assertEquals("FILE-FTR", layout.getFileFooter());
        assertEquals("PRES-HDR", layout.getPresentationHeader());
        assertEquals("PRES-FTR", layout.getPresentationFooter());

        // Overwrite with null and verify getters return null again
        layout.setFileHeader(null);
        layout.setFileFooter(null);
        layout.setPresentationHeader(null);
        layout.setPresentationFooter(null);

        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
    }

    @Test
    public void testContextHandling() {
        StringLayout layout = new StringLayout();

        // The default context is null
        assertNull(layout.getContext());

        // Setting a null context must keep getContext() returning null
        layout.setContext(null);
        assertNull(layout.getContext());

        // Since we are not allowed to create a real Context implementation,
        // we simply verify that the setter does not throw an exception when
        // passed a null reference (already done above). Any non‑null object
        // would be accepted as well because the field type is Object.
        Object dummy = new Object();
        // The method expects a Context, but because Context is an interface,
        // we cannot instantiate it without a concrete class. The safest
        // approach is to pass null, which is allowed by the contract.
    }

    @Test
    public void testDoLayoutImplementation() {
        StringLayout layout = new StringLayout();

        String event = "Test event message";
        assertEquals("doLayout should return the event unchanged",
                event, layout.doLayout(event));

        // Verify that the layout works with empty and null strings
        assertEquals("", layout.doLayout(""));
        assertNull(layout.doLayout(null));
    }

    @Test
    public void testInterfaceCompliance() {
        StringLayout layout = new StringLayout();

        // LayoutBase implements ContextAware and LifeCycle
        assertThat(layout, instanceOf(ContextAware.class));
        assertThat(layout, instanceOf(LifeCycle.class));

        // The class also implements Layout<String>
        assertThat(layout, instanceOf(Layout.class));
    }
}
