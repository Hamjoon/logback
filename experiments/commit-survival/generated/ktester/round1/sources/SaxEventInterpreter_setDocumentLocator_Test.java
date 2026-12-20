package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_setDocumentLocator_Test {

    private SaxEventInterpreter interpreter;

    @Mock
    private Context // Context has a no‑arg constructor, but we can mock it
    mockContext;

    @Mock
    private RuleStore // RuleStore also has a no‑arg constructor, mock is fine
    mockRuleStore;

    @Mock
    private Locator // The Locator we will set
    mockLocator;

    @BeforeEach
    void setupBeforeEach() {
        // Minimal required arguments for the constructor
        // empty path
        ElementPath initialElementPath = new ElementPath();
        // no events yet
        List<SaxEvent> emptyEventList = new ArrayList<>();
        // Create the interpreter instance with mocked dependencies
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialElementPath, emptyEventList);
    }

    @AfterEach
    void teardownAfterEach() {
        interpreter = null;
    }

    @Test
    void setDocumentLocator_assignsLocatorCorrectly() {
        // WHEN
        interpreter.setDocumentLocator(mockLocator);
        // THEN
        assertSame(mockLocator, interpreter.getLocator(), "The locator set via setDocumentLocator should be returned by getLocator");
    }

    @Test
    void setDocumentLocator_allowsNullLocator() {
        // GIVEN – a previously set locator to ensure the field can be cleared
        interpreter.setDocumentLocator(mockLocator);
        assertNotNull(interpreter.getLocator(), "Pre‑condition: locator should be non‑null");
        // WHEN
        interpreter.setDocumentLocator(null);
        // THEN
        assertNull(interpreter.getLocator(), "Setting a null locator should result in getLocator returning null");
    }

    /**
     * Verify that a second call to {@code setDocumentLocator} overrides the
     * previously stored locator.
     *
     * <p>We first set one mock locator, then set a different mock locator,
     * and finally assert that {@code getLocator()} returns the second instance.
     */
    @Test
    void setDocumentLocator_overwritesPreviousLocator() {
        // GIVEN – first locator
        Locator firstLocator = mockLocator;
        interpreter.setDocumentLocator(firstLocator);
        assertSame(firstLocator, interpreter.getLocator(), "Pre‑condition: first locator should be stored");
        // AND – a second, distinct locator
        Locator secondLocator = Mockito.mock(Locator.class);
        // WHEN – set the second locator
        interpreter.setDocumentLocator(secondLocator);
        // THEN – the interpreter should now return the second locator
        assertSame(secondLocator, interpreter.getLocator(), "After a second call, getLocator should return the most recently set locator");
    }
}
