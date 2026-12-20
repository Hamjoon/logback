package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEvent_getLocator_Test {

    private static final String NS_URI = "http://example.com/ns";

    private static final String LOCAL_NAME = "localName";

    private static final String Q_NAME = "qName";

    private Locator mockLocator;

    private SaxEvent saxEvent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Locator and stub its getters (kept for compatibility with the original framework).
        mockLocator = mock(Locator.class);
        when(mockLocator.getLineNumber()).thenReturn(42);
        when(mockLocator.getColumnNumber()).thenReturn(7);
        when(mockLocator.getPublicId()).thenReturn("public-id");
        when(mockLocator.getSystemId()).thenReturn("system-id");
        // Instantiate the class under test with the mock – this instance is *not* used in the
        // parameterized tests below but satisfies the original setup contract.
        saxEvent = new SaxEvent(NS_URI, LOCAL_NAME, Q_NAME, mockLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        mockLocator = null;
        saxEvent = null;
    }

    /**
     * Supplies test data for {@link #getLocator_returnsSameInstanceAndPreservesState}.
     *
     * @return a stream of arguments: {@link LocatorImpl}, expected line, expected column
     */
    private static Stream<Arguments> provideNonNullLocatorCases() {
        LocatorImpl loc1 = new LocatorImpl();
        loc1.setLineNumber(10);
        loc1.setColumnNumber(20);
        LocatorImpl loc2 = new LocatorImpl();
        loc2.setLineNumber(42);
        loc2.setColumnNumber(7);
        return Stream.of(// case 1 from the JSON specification
        Arguments.of(loc1, 10, 20), // case 3 from the JSON specification
        Arguments.of(loc2, 42, 7));
    }

    @Test
    void getLocator_returnsSnapshotOfProvidedLocator() {
        // When
        Locator result = saxEvent.getLocator();
        // Then
        assertNotNull(result, "Locator should not be null");
        assertTrue(result instanceof LocatorImpl, "Returned Locator should be an instance of LocatorImpl");
        LocatorImpl impl = (LocatorImpl) result;
        assertEquals(42, impl.getLineNumber(), "Line number should be copied from the original Locator");
        assertEquals(7, impl.getColumnNumber(), "Column number should be copied from the original Locator");
        assertEquals("public-id", impl.getPublicId(), "Public ID should be copied from the original Locator");
        assertEquals("system-id", impl.getSystemId(), "System ID should be copied from the original Locator");
    }

    @Test
    void getLocator_isIndependentFromLaterChangesToOriginalLocator() {
        // Change the mock's behavior after the SaxEvent has been constructed.
        when(mockLocator.getLineNumber()).thenReturn(999);
        when(mockLocator.getColumnNumber()).thenReturn(888);
        when(mockLocator.getPublicId()).thenReturn("new-public");
        when(mockLocator.getSystemId()).thenReturn("new-system");
        // When
        Locator result = saxEvent.getLocator();
        // Then – the snapshot should still contain the original values.
        assertTrue(result instanceof LocatorImpl);
        LocatorImpl impl = (LocatorImpl) result;
        assertEquals(42, impl.getLineNumber(), "Snapshot should retain original line number");
        assertEquals(7, impl.getColumnNumber(), "Snapshot should retain original column number");
        assertEquals("public-id", impl.getPublicId(), "Snapshot should retain original public ID");
        assertEquals("system-id", impl.getSystemId(), "Snapshot should retain original system ID");
    }

    @Test
    void getLocator_returnsSameInstanceOnRepeatedCalls() {
        Locator firstCall = saxEvent.getLocator();
        Locator secondCall = saxEvent.getLocator();
        assertSame(firstCall, secondCall, "Multiple calls should return the same Locator instance");
    }

    /**
     * Parameterized test that verifies:
     * <ul>
     *   <li>The same {@link LocatorImpl} instance supplied to the constructor is returned.</li>
     *   <li>The returned instance preserves its line and column numbers.</li>
     * </ul>
     *
     * @param locator        the {@link LocatorImpl} passed to the {@link SaxEvent} constructor
     * @param expectedLine   the expected line number stored in the locator
     * @param expectedColumn the expected column number stored in the locator
     */
    @ParameterizedTest(name = "Locator line={1}, column={2}")
    @MethodSource("provideNonNullLocatorCases")
    void getLocator_returnsSameInstanceAndPreservesState(LocatorImpl locator, int expectedLine, int expectedColumn) {
        // Arrange – create a SaxEvent with a concrete (non‑null) locator.
        SaxEvent event = new SaxEvent(NS_URI, LOCAL_NAME, Q_NAME, locator);
        // Act – retrieve the locator via the method under test.
        Locator result = event.getLocator();
        // Assert – the exact same instance should be returned.
        assertSame(locator, result, "getLocator() must return the same Locator instance that was passed to the constructor");
        // Additionally, verify that the internal state (line/column) is unchanged.
        assertEquals(expectedLine, ((LocatorImpl) result).getLineNumber(), "Line number should be preserved");
        assertEquals(expectedColumn, ((LocatorImpl) result).getColumnNumber(), "Column number should be preserved");
    }

    /**
     * Verifies that when the {@code SaxEvent} is constructed with a {@code null} locator,
     * {@link SaxEvent#getLocator()} returns {@code null}.
     */
    @Test
    void getLocator_returnsNullWhenLocatorIsNull() {
        // Arrange – construct the event with all parameters set to null, especially the locator.
        SaxEvent event = new SaxEvent(null, null, null, null);
        // Act
        Locator result = event.getLocator();
        // Assert
        assertNull(result, "getLocator() should return null when the event was created with a null locator");
    }
}
