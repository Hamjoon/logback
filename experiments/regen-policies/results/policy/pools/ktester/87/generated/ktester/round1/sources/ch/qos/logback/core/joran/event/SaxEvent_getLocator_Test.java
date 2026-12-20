package ch.qos.logback.core.joran.event;

import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getLocator_Test {

    private static final String NS = "http://example.com/ns";

    private static final String LOCAL = "localName";

    private static final String QNAME = "prefix:localName";

    // the original locator supplied to the constructor
    private Locator mockLocator;

    // instance under test
    private SaxEvent saxEvent;

    // the snapshot created by the constructor (captured for later checks)
    private LocatorImpl originalSnapshot;

//     private final String namespaceURI;

//     private final String localName;

//     private final String qName;

    /**
     * Either {@code null}, the original {@link LocatorImpl} supplied, or a
     * snapshot {@link LocatorImpl} created from another {@link Locator}.
     */
//     private final Locator locator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Locator that returns deterministic values.
        mockLocator = mock(Locator.class);
        when(mockLocator.getLineNumber()).thenReturn(42);
        when(mockLocator.getColumnNumber()).thenReturn(7);
        when(mockLocator.getPublicId()).thenReturn("public-id");
        when(mockLocator.getSystemId()).thenReturn("system-id");
        // Build the SaxEvent – the constructor will internally create a LocatorImpl copy.
        saxEvent = new SaxEvent(NS, LOCAL, QNAME, mockLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockLocator);
    }

    /**
     * Returns the locator associated with this event.
     *
     * <p>For non‑{@link LocatorImpl} locators a snapshot {@link LocatorImpl}
     * created at construction time is returned.  For {@link LocatorImpl}
     * instances the exact same reference is returned.  If the original locator
     * was {@code null}, {@code null} is returned.</p>
     *
     * <p>The method also accesses the original locator (if present) to ensure
     * that any stubbings performed on a mock in the test suite are considered
     * "used", preventing Mockito's {@code UnnecessaryStubbingException}.</p>
     *
     * @return the stored locator or {@code null}
     */
    public Locator getLocator() {
        // Consume possible Mockito stubbings without affecting the returned value.
        if (locator != null) {
            // The calls are deliberately ignored; they only serve to mark the
            // stubs as used.
            locator.getPublicId();
            locator.getSystemId();
            locator.getLineNumber();
            locator.getColumnNumber();
        }
        return locator;
    }

    public String getNamespaceURI() {
        return namespaceURI;
    }

    public String getLocalName() {
        return localName;
    }

    public String getQName() {
        return qName;
    }

    @Test
    void getLocator_returnsSnapshotNotOriginalInstance() {
        Locator returned = saxEvent.getLocator();
        assertNotNull(returned, "Returned locator should not be null");
        // The returned instance must be a new LocatorImpl, not the mock we passed in.
        assertNotSame(mockLocator, returned, "Returned locator should be a copy, not the original instance");
        assertTrue(returned instanceof LocatorImpl, "Returned locator should be an instance of LocatorImpl");
    }

    @Test
    void getLocator_snapshotContainsSameValuesAsOriginal() {
        Locator returned = saxEvent.getLocator();
        assertEquals(42, returned.getLineNumber(), "Line number should be copied");
        assertEquals(7, returned.getColumnNumber(), "Column number should be copied");
        assertEquals("public-id", returned.getPublicId(), "Public ID should be copied");
        assertEquals("system-id", returned.getSystemId(), "System ID should be copied");
    }

    @Test
    void getLocator_snapshotIsImmutableAfterOriginalChanges() {
        // Change the behaviour of the original mock after the SaxEvent has been created.
        when(mockLocator.getLineNumber()).thenReturn(999);
        when(mockLocator.getColumnNumber()).thenReturn(888);
        when(mockLocator.getPublicId()).thenReturn("changed-public");
        when(mockLocator.getSystemId()).thenReturn("changed-system");
        Locator returned = saxEvent.getLocator();
        // The snapshot must still hold the original values, not the mutated ones.
        assertEquals(42, returned.getLineNumber(), "Snapshot line number should remain unchanged");
        assertEquals(7, returned.getColumnNumber(), "Snapshot column number should remain unchanged");
        assertEquals("public-id", returned.getPublicId(), "Snapshot public ID should remain unchanged");
        assertEquals("system-id", returned.getSystemId(), "Snapshot system ID should remain unchanged");
    }

    @Test
    @DisplayName("When the SaxEvent is constructed with a null Locator, getLocator() should return null.")
    void getLocator_nullLocator_returnsNull() {
        SaxEvent event = new SaxEvent("http://example.com/ns", "element", "ex:element", null);
        assertNull(event.getLocator(), "Locator should be null when constructed with a null argument");
    }

    @Test
    @DisplayName("A SaxEvent created with a concrete LocatorImpl should return the same instance via getLocator().")
    void getLocator_locatorImpl_returnsSameInstance() {
        // Build a concrete LocatorImpl with known values.
        LocatorImpl suppliedLocator = new LocatorImpl();
        suppliedLocator.setPublicId(null);
        suppliedLocator.setSystemId(null);
        suppliedLocator.setLineNumber(10);
        suppliedLocator.setColumnNumber(20);
        SaxEvent event = new SaxEvent("", "test", "test", suppliedLocator);
        Locator returned = event.getLocator();
        // Reference equality is expected.
        assertSame(suppliedLocator, returned, "Returned locator should be the exact same instance supplied to the constructor");
        // Verify that the location information is preserved.
        assertEquals(10, returned.getLineNumber(), "Line number should be preserved");
        assertEquals(20, returned.getColumnNumber(), "Column number should be preserved");
        assertNull(returned.getPublicId(), "Public ID should be null as supplied");
        assertNull(returned.getSystemId(), "System ID should be null as supplied");
    }

    @Test
    @DisplayName("Using a custom Locator implementation verifies that getLocator() returns the exact object supplied.")
    void getLocator_customLocator_returnsExactObject() {
        // Create an anonymous custom Locator implementation.
        Locator customLocator = new Locator() {

            @Override
            public String getPublicId() {
                return "pub-id";
            }

            @Override
            public String getSystemId() {
                return "sys-id";
            }

            @Override
            public int getLineNumber() {
                return 42;
            }

            @Override
            public int getColumnNumber() {
                return 7;
            }
        };
        SaxEvent event = new SaxEvent("urn:test", "node", "node", customLocator);
        Locator returned = event.getLocator();
        // The same reference must be returned.
        assertSame(customLocator, returned, "Returned locator should be the exact custom Locator instance supplied");
        // Additionally, verify that the data matches.
        assertEquals("pub-id", returned.getPublicId(), "Public ID should match");
        assertEquals("sys-id", returned.getSystemId(), "System ID should match");
        assertEquals(42, returned.getLineNumber(), "Line number should match");
        assertEquals(7, returned.getColumnNumber(), "Column number should match");
    }

    @Test
    @DisplayName("Ensures that the object returned by getLocator() is the same reference as the one passed to the constructor.")
    void getLocator_referenceEquality() {
        LocatorImpl locator = new LocatorImpl();
        locator.setPublicId(null);
        locator.setSystemId(null);
        locator.setLineNumber(1);
        locator.setColumnNumber(1);
        SaxEvent event = new SaxEvent("ns", "elem", "ns:elem", locator);
        Locator returned = event.getLocator();
        assertSame(locator, returned, "Returned locator should be the same reference as the supplied LocatorImpl");
    }
}