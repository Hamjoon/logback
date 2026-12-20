package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.xml.sax.Locator;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_setDocumentLocator_Test {

    private SaxEventInterpreter interpreter;

    @Mock
    private Context mockContext;

    @Mock
    private RuleStore mockRuleStore;

    @Mock
    private Locator mockLocator;

    private AutoCloseable mocks;

    /* -------------------------------------------------------------
     *  Helper class – a very small implementation of the Locator
     *  interface used only for identity / value checks in the tests.
     * ------------------------------------------------------------- */
    private static class MockLocator implements Locator {

        private final String systemId;

        private final int lineNumber;

        private final int columnNumber;

        MockLocator(String systemId, int lineNumber, int columnNumber) {
            this.systemId = systemId;
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override
        public String getPublicId() {
            return null;
        }

        @Override
        public String getSystemId() {
            return systemId;
        }

        @Override
        public int getLineNumber() {
            return lineNumber;
        }

        @Override
        public int getColumnNumber() {
            return columnNumber;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required because we use @Mock fields)
        mocks = MockitoAnnotations.openMocks(this);
        // Create a minimal, empty list of SaxEvent objects – the interpreter does not
        // need any real events for the setDocumentLocator test.
        List<SaxEvent> emptyEventList = new ArrayList<>();
        // ElementPath can be instantiated directly; the default constructor creates an empty path.
        ElementPath initialElementPath = new ElementPath();
        // Build the interpreter with mocked dependencies.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialElementPath, emptyEventList);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
        interpreter = null;
    }

    private static Stream<Arguments> provideLocatorAndExpectation() {
        MockLocator loc1 = new MockLocator("file.xml", 10, 5);
        MockLocator locNull = null;
        return Stream.of(// non‑null locator
        Arguments.of(loc1, loc1, "Non‑null locator should be stored and returned unchanged"), // null clears the field
        Arguments.of(locNull, null, "Passing null should clear the stored locator"));
    }

    @Test
    void setDocumentLocator_assignsLocatorCorrectly() {
        // GIVEN: a mock Locator instance (mockLocator) – already prepared by @Mock
        // WHEN: the method under test is invoked
        interpreter.setDocumentLocator(mockLocator);
        // THEN: the interpreter should return the same locator via its getter
        assertSame(mockLocator, interpreter.getLocator(), "Locator set via setDocumentLocator should be returned by getLocator");
    }

    /* -------------------------------------------------------------
     *  Parameterised test for the simple “set once and read back”
     *  scenarios (non‑null and null values).
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("provideLocatorAndExpectation")
    void setDocumentLocator_storesAndRetrievesCorrectly(Locator inputLocator, Locator expectedLocator, String description) {
        // WHEN: set the locator
        interpreter.setDocumentLocator(inputLocator);
        // THEN: the getter must return exactly the expected instance (identity check)
        assertSame(expectedLocator, interpreter.getLocator(), description);
    }

    /* -------------------------------------------------------------
     *  Test that a second call replaces the previously stored locator.
     * ------------------------------------------------------------- */
    @Test
    void setDocumentLocator_secondCallReplacesPreviousLocator() {
        // GIVEN: first locator
        MockLocator first = new MockLocator("first.xml", 1, 1);
        interpreter.setDocumentLocator(first);
        assertSame(first, interpreter.getLocator(), "First locator must be stored correctly");
        // WHEN: a second, different locator is set
        MockLocator second = new MockLocator("second.xml", 2, 2);
        interpreter.setDocumentLocator(second);
        // THEN: the getter returns the second instance, not the first one
        assertSame(second, interpreter.getLocator(), "Second locator should replace the first one");
        assertNotSame(first, interpreter.getLocator(), "First locator must no longer be referenced");
    }

    /* -------------------------------------------------------------
     *  Test that setting the same instance again does not create a new
     *  reference (the interpreter simply keeps the reference it already
     *  holds).
     * ------------------------------------------------------------- */
    @Test
    void setDocumentLocator_sameInstanceKeepsReference() {
        MockLocator same = new MockLocator("same.xml", 3, 3);
        interpreter.setDocumentLocator(same);
        assertSame(same, interpreter.getLocator(), "Initial set should store the locator");
        // Setting the exact same object again
        interpreter.setDocumentLocator(same);
        // The reference must still be the original one
        assertSame(same, interpreter.getLocator(), "Re‑setting with the same instance must keep the original reference");
    }
}