package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.JoranException;
import org.xml.sax.Attributes;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_getLocator_Test {

    private static Context staticContext;

    private SaxEventRecorder recorder;

    @Mock
    private Locator mockLocator;

    @Mock
    private Locator mockLocator1;

    @Mock
    private Locator mockLocator2;

    @Mock
    private Locator mockLocatorA;

    @Mock
    private Locator mockLocatorB;

    @Mock
    private Locator mockLocatorC;

    @BeforeAll
    static void setupBeforeAll() {
        // A shared Context instance can be reused for all tests.
        staticContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh recorder for each test to avoid state leakage.
        recorder = new SaxEventRecorder(staticContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop references; helps GC in long test suites.
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        staticContext = null;
    }

    @Test
    void getLocator_returnsNullWhenNotSet() {
        // By default the locator field is not initialised.
        assertNull(recorder.getLocator(), "Locator should be null before setDocumentLocator is called");
    }

    @Test
    void setDocumentLocator_thenGetLocator_returnsSameInstance() {
        // Arrange: a mock Locator is already injected by @Mock.
        // Act: set the locator on the recorder.
        recorder.setDocumentLocator(mockLocator);
        // Assert: getLocator should return the exact same mock instance.
        Locator returned = recorder.getLocator();
        assertNotNull(returned, "Locator should not be null after being set");
        assertSame(mockLocator, returned, "Returned locator must be the same instance that was set");
        // Verify no unexpected interactions with the mock.
        verifyNoInteractions(mockLocator);
    }

    @Test
    void setDocumentLocator_multipleTimes_returnsMostRecent() {
        recorder.setDocumentLocator(mockLocator1);
        assertSame(mockLocator1, recorder.getLocator(), "First set should be reflected");
        recorder.setDocumentLocator(mockLocator2);
        assertSame(mockLocator2, recorder.getLocator(), "Second (most recent) set should overwrite the first");
    }

    @Test
    void setDocumentLocator_thenNull_clearsLocator() {
        recorder.setDocumentLocator(mockLocatorA);
        assertNotNull(recorder.getLocator(), "Locator should be non‑null after first set");
        recorder.setDocumentLocator(null);
        assertNull(recorder.getLocator(), "Locator must be null after being set to null");
    }

    @Test
    void setDocumentLocator_sameInstanceRepeated_returnsSameInstance() {
        recorder.setDocumentLocator(mockLocatorB);
        // same object again
        recorder.setDocumentLocator(mockLocatorB);
        Locator returned = recorder.getLocator();
        assertNotNull(returned, "Locator should still be non‑null");
        assertSame(mockLocatorB, returned, "Repeated setting with the same instance must preserve object identity");
    }

    @Test
    void locatorUnchangedAfterUnrelatedSaxCallbacks() {
        // Set a locator first.
        recorder.setDocumentLocator(mockLocatorC);
        Locator before = recorder.getLocator();
        // Trigger a handful of SAX callbacks that do NOT manipulate the locator.
        recorder.startDocument();
        // Minimal arguments for startElement/characters/endElement.
        recorder.startElement("", "root", "root", mock(Attributes.class));
        recorder.characters("text".toCharArray(), 0, 4);
        recorder.endElement("", "root", "root");
        // The locator should remain exactly the same instance.
        Locator after = recorder.getLocator();
        assertSame(before, after, "Locator must stay unchanged after unrelated SAX callbacks");
    }

    @Test
    void getLocatorAfterRecordEventsParsing_isNonNull() throws JoranException {
        // A simple XML with a line break so that the <child> element resides on line 2.
        String xml = "<root>\n<child>text</child>\n</root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes());
        // The method under test parses the XML; any parsing errors will cause the test to fail.
        recorder.recordEvents(is);
        // After parsing, the recorder should have received a Locator from the SAX parser.
        Locator locator = recorder.getLocator();
        assertNotNull(locator, "Locator should be non‑null after successful parsing");
        // Verify that the locator reports a line number >= 2 (the <child> element line).
        // Different SAX implementations may report the line of the *last* parsed token,
        // but it must be at least 2 for this XML.
        int lineNumber = locator.getLineNumber();
        assertTrue(lineNumber >= 2, () -> "Expected line number >= 2, but got " + lineNumber);
    }
}
