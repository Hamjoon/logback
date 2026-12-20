package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_setDocumentLocator_Test {

    /**
     * The Logback context required by {@link SaxEventRecorder}.
     */
    private Context context;

    /**
     * Instance under test.
     */
    private SaxEventRecorder recorder;

    /**
     * Mocked Locator supplied to the method under test.
     */
    @Mock
    private Locator firstLocator;

    /**
     * Second mock used to verify replacement behaviour.
     */
    @Mock
    private Locator secondLocator;

    /**
     * Holds the auto‑closeable mock initialization.
     */
    private AutoCloseable mocks;

    /**
     * Simple concrete implementation of {@link Locator} used for
     * verification that the recorder stores the exact instance and that
     * the instance's accessor methods work as expected.
     */
    private static class SimpleLocator implements Locator {

        private final String systemId;

        private final int lineNumber;

        private final int columnNumber;

        SimpleLocator(String systemId, int lineNumber, int columnNumber) {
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

    /* --------------------------------------------------------------
     *  Helper mock class used in a couple of tests where a simple
     *  concrete implementation is preferable to a Mockito mock.
     * -------------------------------------------------------------- */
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
    void setupBeforeEach() throws Exception {
        // Initialise Mockito annotations.
        mocks = MockitoAnnotations.openMocks(this);
        // Create a minimal Context implementation.
        context = new ContextBase();
        // Create the recorder instance using the constructor that accepts only a Context.
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
        // Help GC – not strictly required but keeps the test tidy.
        recorder = null;
        context = null;
    }

    @Test
    void setDocumentLocator_storesProvidedLocator() {
        // GIVEN: a fresh SaxEventRecorder (already created in @BeforeEach)
        // and a mocked Locator (firstLocator).
        // WHEN: we invoke the method under test.
        recorder.setDocumentLocator(firstLocator);
        // THEN: the recorder should return the same Locator via getLocator().
        assertSame(firstLocator, recorder.getLocator(), "Recorder should return the exact Locator instance that was set");
    }

    @Test
    void setDocumentLocator_multipleCalls_replacePreviousLocator() {
        // GIVEN: a recorder with an initial locator.
        recorder.setDocumentLocator(firstLocator);
        assertSame(firstLocator, recorder.getLocator(), "Initial locator should be stored correctly");
        // WHEN: we call setDocumentLocator again with a different Locator.
        recorder.setDocumentLocator(secondLocator);
        // THEN: the new Locator replaces the old one.
        assertSame(secondLocator, recorder.getLocator(), "Recorder should replace the previous Locator with the new one");
        assertNotSame(firstLocator, recorder.getLocator(), "The old Locator should no longer be returned");
    }

    @Test
    void setDocumentLocator_acceptsNullWithoutThrowing() {
        // GIVEN: a recorder that may already have a locator.
        recorder.setDocumentLocator(firstLocator);
        assertNotNull(recorder.getLocator(), "Pre‑condition: locator should be non‑null");
        // WHEN: null is supplied.
        recorder.setDocumentLocator(null);
        // THEN: the internal locator becomes null but no exception is thrown.
        assertNull(recorder.getLocator(), "Recorder should allow null to be set and return null thereafter");
    }

    @Test
    void setDocumentLocator_storesConcreteLocator_andPreservesValues() {
        // GIVEN: a concrete Locator implementation with known values.
        SimpleLocator concreteLocator = new SimpleLocator("test.xml", 42, 7);
        // WHEN: we store it.
        recorder.setDocumentLocator(concreteLocator);
        // THEN: getLocator returns the exact same instance.
        Locator retrieved = recorder.getLocator();
        assertSame(concreteLocator, retrieved, "Recorder must return the same SimpleLocator instance that was set");
        // AND: the accessor methods of the stored instance still return the original values.
        assertEquals(42, retrieved.getLineNumber(), "Line number should be preserved");
        assertEquals(7, retrieved.getColumnNumber(), "Column number should be preserved");
        assertEquals("test.xml", retrieved.getSystemId(), "System ID should be preserved");
    }

    @Test
    void setDocumentLocator_nullClearsPreviouslyStoredLocator() {
        // GIVEN: a non‑null locator already stored.
        SimpleLocator first = new SimpleLocator("first.xml", 1, 1);
        recorder.setDocumentLocator(first);
        assertNotNull(recorder.getLocator(), "Pre‑condition: locator should be non‑null");
        // WHEN: we call setDocumentLocator(null).
        recorder.setDocumentLocator(null);
        // THEN: the stored locator becomes null.
        assertNull(recorder.getLocator(), "Recorder should return null after being cleared with a null argument");
    }

    @Test
    void setDocumentLocator_repeatedSameInstance_hasNoSideEffect() {
        // GIVEN: a mock locator instance.
        Locator mockLocator = new MockLocator("repeat.xml", 3, 3);
        // WHEN: we set it twice consecutively.
        recorder.setDocumentLocator(mockLocator);
        recorder.setDocumentLocator(mockLocator);
        // THEN: getLocator still returns the same instance (reference equality).
        assertSame(mockLocator, recorder.getLocator(), "Repeated setting of the same Locator should not change the stored reference");
    }

    @Test
    void setDocumentLocator_doesNotInvokeMethodsOnProvidedLocator() {
        // GIVEN: a mock Locator that throws on any method call.
        Locator hostileMock = mock(Locator.class, invocation -> {
            throw new RuntimeException("should not be called");
        });
        // WHEN: we store the mock. No method on the mock should be invoked.
        recorder.setDocumentLocator(hostileMock);
        // THEN: the recorder returns the exact mock instance.
        assertSame(hostileMock, recorder.getLocator(), "Recorder must store and return the mock Locator unchanged");
        // AND: verify that no interaction with the mock occurred.
        verifyNoInteractions(hostileMock);
    }
}
