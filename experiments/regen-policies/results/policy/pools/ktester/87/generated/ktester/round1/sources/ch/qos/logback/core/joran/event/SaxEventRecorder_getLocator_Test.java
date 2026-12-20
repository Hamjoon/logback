package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getLocator_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @Mock
    private Locator mockLocator;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and SaxEventRecorder before each test
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references to help GC (not strictly necessary)
        recorder = null;
        context = null;
    }

    @Test
    void getLocator_returnsNullWhenNotSet() {
        // Given: a newly created recorder (setUp already performed)
        // When: we retrieve the locator without having called setDocumentLocator
        Locator result = recorder.getLocator();
        // Then: the result should be null
        assertNull(result, "Locator should be null when not explicitly set");
    }

    @Test
    void getLocator_returnsLocatorAfterSetDocumentLocator() {
        // Given: a mock Locator instance
        assertNotNull(mockLocator, "Mockito should have injected a mock Locator");
        // When: we set the locator on the recorder
        recorder.setDocumentLocator(mockLocator);
        // Then: getLocator should return the same instance
        Locator result = recorder.getLocator();
        assertSame(mockLocator, result, "Locator returned by getLocator should be the same instance set via setDocumentLocator");
    }

    @Test
    void getLocator_returnsNullWhenSetDocumentLocatorCalledWithNull() {
        // Given: the recorder has a previously set non‑null locator
        recorder.setDocumentLocator(mockLocator);
        assertNotNull(recorder.getLocator(), "Precondition check: locator should be non‑null after first set");
        // When: we set the locator to null
        recorder.setDocumentLocator(null);
        // Then: getLocator should now return null
        assertNull(recorder.getLocator(), "Locator should be null after setDocumentLocator(null) is called");
    }

    @Test
    void getLocator_returnsMostRecentLocatorWhenSetMultipleTimes() {
        // Given: two distinct mock Locator instances
        Locator secondLocator = Mockito.mock(Locator.class);
        assertNotNull(mockLocator, "First mock locator must be non‑null");
        assertNotNull(secondLocator, "Second mock locator must be non‑null");
        // When: we set the first locator
        recorder.setDocumentLocator(mockLocator);
        // Then: getLocator returns the first locator
        assertSame(mockLocator, recorder.getLocator(), "After first setDocumentLocator, getLocator should return the first locator");
        // When: we set a second locator, overriding the first
        recorder.setDocumentLocator(secondLocator);
        // Then: getLocator returns the second (most recent) locator
        assertSame(secondLocator, recorder.getLocator(), "After a second setDocumentLocator, getLocator should return the most recent locator");
    }
}
