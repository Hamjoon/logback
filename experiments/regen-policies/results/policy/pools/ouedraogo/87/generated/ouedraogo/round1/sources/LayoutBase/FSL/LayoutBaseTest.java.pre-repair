package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test suite for {@link LayoutBase}.  Since {@code LayoutBase} is abstract,
 * a minimal concrete subclass is defined locally for the purpose of exercising
 * the non‑abstract behaviour (state handling, getters/setters, lifecycle, etc.).
 */
public class LayoutBaseTest {

    /**
     * Minimal concrete implementation of {@code LayoutBase} that simply returns
     * the supplied event as the layout output.  This class lives inside the test
     * source file and does not belong to the production library.
     */
    private static class DummyLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // trivial implementation – just echo the event
            return event;
        }
    }

    @Test
    public void testDefaultState() {
        DummyLayout layout = new DummyLayout();

        // By default the layout is not started
        assertFalse("Layout should not be started initially", layout.isStarted());

        // All header/footer fields default to null
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());

        // Content type is constant
        assertEquals("text/plain", layout.getContentType());
    }

    @Test
    public void testLifecycleMethods() {
        DummyLayout layout = new DummyLayout();

        layout.start();
        assertTrue("After start() the layout must be started", layout.isStarted());

        layout.stop();
        assertFalse("After stop() the layout must not be started", layout.isStarted());

        // Re‑start to ensure idempotent behaviour
        layout.start();
        assertTrue(layout.isStarted());
    }

    @Test
    public void testHeaderAndFooterSettersAndGetters() {
        DummyLayout layout = new DummyLayout();

        // Set non‑null values
        layout.setFileHeader("FILE_HEADER");
        layout.setFileFooter("FILE_FOOTER");
        layout.setPresentationHeader("PRES_HEADER");
        layout.setPresentationFooter("PRES_FOOTER");

        assertEquals("FILE_HEADER", layout.getFileHeader());
        assertEquals("FILE_FOOTER", layout.getFileFooter());
        assertEquals("PRES_HEADER", layout.getPresentationHeader());
        assertEquals("PRES_FOOTER", layout.getPresentationFooter());

        // Overwrite with empty strings – should be returned unchanged
        layout.setFileHeader("");
        layout.setFileFooter("");
        layout.setPresentationHeader("");
        layout.setPresentationFooter("");

        assertEquals("", layout.getFileHeader());
        assertEquals("", layout.getFileFooter());
        assertEquals("", layout.getPresentationHeader());
        assertEquals("", layout.getPresentationFooter());

        // Set null values explicitly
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
    public void testContextPropagation() {
        DummyLayout layout = new DummyLayout();

        // Create a mock Context – we only need it to be returned by getContext()
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Verify that the same instance is returned
        assertSame("Context set via setContext should be returned by getContext", mockContext, layout.getContext());
    }

    @Test
    public void testDoLayoutBehavior() {
        DummyLayout layout = new DummyLayout();

        // Normal string
        String input = "sample event";
        assertEquals(input, layout.doLayout(input));

        // Empty string
        assertEquals("", layout.doLayout(""));

        // Null handling – our dummy implementation will simply return null
        assertNull(layout.doLayout(null));
    }

    @Test
    public void testMultipleStartStopSequences() {
        DummyLayout layout = new DummyLayout();

        // Start/stop sequence #1
        layout.start();
        assertTrue(layout.isStarted());
        layout.stop();
        assertFalse(layout.isStarted());

        // Start/stop sequence #2 (repeat)
        layout.start();
        assertTrue(layout.isStarted());
        layout.start(); // calling start again should keep it started
        assertTrue(layout.isStarted());
        layout.stop();
        assertFalse(layout.isStarted());
        layout.stop(); // calling stop again should keep it stopped
        assertFalse(layout.isStarted());
    }

    @Test
    public void testContentTypeIsImmutable() {
        DummyLayout layout = new DummyLayout();

        // Content type is defined as a constant string; ensure it never changes
        String first = layout.getContentType();
        layout.setFileHeader("any");
        layout.start();
        String second = layout.getContentType();

        assertEquals("Content type must stay constant", first, second);
        assertEquals("Expected default content type", "text/plain", first);
    }

    @Test
    public void testInheritedStatusManagerMethodsDoNotThrow() {
        // This test simply ensures that the inherited methods from ContextAwareBase
        // are callable without NPEs when no context is set.
        DummyLayout layout = new DummyLayout();

        // These methods are no‑ops in the base class but must be present
        layout.addInfo("info message");
        layout.addWarn("warn message");
        layout.addError("error message");

        // When a mock context is present, the status manager should be reachable
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        layout.setContext(mockContext);

        // Now add a status and verify interaction with the mock status manager
        Status mockStatus = Mockito.mock(Status.class);
        layout.addStatus(mockStatus);
        Mockito.verify(mockStatusManager).add(mockStatus);
    }
}
