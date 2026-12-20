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

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_setDocumentLocator_Test {

    private static Context context;

    private SaxEventRecorder recorder;

    @Mock
    private Locator mockLocator1;

    @Mock
    private Locator mockLocator2;

    @Mock
    private Locator mockLocatorWithLineInfo;

    @BeforeAll
    static void setupBeforeAll() {
        // a single shared Context instance for the whole test suite
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh recorder for each test to avoid cross‑test contamination
        // SaxEventRecorder has a constructor that accepts a Context (as per Logback source)
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC and make sure no lingering state interferes with other tests
        recorder = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // clear the static context reference
        context = null;
    }

    @Test
    void setDocumentLocator_storesGivenLocator() {
        // given
        // mockLocator1 is injected by Mockito
        // when
        recorder.setDocumentLocator(mockLocator1);
        // then
        Locator returned = recorder.getLocator();
        assertNotNull(returned, "Locator should not be null after setDocumentLocator");
        assertSame(mockLocator1, returned, "Returned Locator must be the same instance that was set");
    }

    @Test
    void setDocumentLocator_multipleCalls_lastLocatorWins() {
        // given
        recorder.setDocumentLocator(mockLocator1);
        // when
        recorder.setDocumentLocator(mockLocator2);
        // then
        Locator returned = recorder.getLocator();
        assertSame(mockLocator2, returned, "The most recent Locator should overwrite the previous one");
    }

    @Test
    void setDocumentLocator_nullClearsPreviousLocator() {
        // given: first store a non‑null locator
        recorder.setDocumentLocator(mockLocator1);
        assertNotNull(recorder.getLocator(), "Pre‑condition: locator should be stored");
        // when: set null
        recorder.setDocumentLocator(null);
        // then
        assertNull(recorder.getLocator(), "Locator should be null after setting null");
    }

    @Test
    void setDocumentLocator_preservesLocatorBehaviour_lineNumber() {
        // given: configure mock to return a specific line number
        final int expectedLine = 42;
        when(mockLocatorWithLineInfo.getLineNumber()).thenReturn(expectedLine);
        // when
        recorder.setDocumentLocator(mockLocatorWithLineInfo);
        // then
        Locator stored = recorder.getLocator();
        assertSame(mockLocatorWithLineInfo, stored, "Stored locator must be the exact mock instance");
        assertEquals(expectedLine, stored.getLineNumber(), "Stored locator should preserve its line number behavior");
        // verify that the mock's method was indeed called (optional, but demonstrates interaction)
        verify(mockLocatorWithLineInfo, atLeastOnce()).getLineNumber();
    }
}
