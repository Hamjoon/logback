package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.xml.sax.helpers.LocatorImpl;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_setDocumentLocator_Test {

    // Dependencies required by SaxEventInterpreter
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    List<SaxEvent> mockSaxEvents;

    // A real (empty) ElementPath instance – it has a no‑arg constructor
    ElementPath elementPath;

    // Instance under test
    SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ElementPath for each test
        elementPath = new ElementPath();
        // Build the interpreter with mocked dependencies
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, mockSaxEvents);
    }

    private static Stream<Arguments> provideLocatorScenarios() {
        // non‑null instance
        Locator first = new LocatorImpl();
        // Scenario 1: set a non‑null locator
        Arguments a1 = Arguments.of(first, first, "Non‑null locator should be stored and returned");
        // Scenario 2: set null (clears any previous value)
        Arguments a2 = Arguments.of(null, null, "Null locator should clear the stored reference");
        return Stream.of(a1, a2);
    }

    @Test
    void setDocumentLocator_assignsLocator() {
        // GIVEN
        Locator locator = mock(Locator.class);
        // WHEN
        interpreter.setDocumentLocator(locator);
        // THEN
        assertSame(locator, interpreter.getLocator(), "The locator set via setDocumentLocator should be returned by getLocator");
    }

    // --------------------------------------------------------------------- //
    @Test
    void setDocumentLocator_assignsNonNullLocator() {
        // GIVEN
        Locator locator = new LocatorImpl();
        // WHEN
        interpreter.setDocumentLocator(locator);
        // THEN
        assertSame(locator, interpreter.getLocator(), "The locator set via setDocumentLocator should be returned by getLocator");
    }

    // --------------------------------------------------------------------- //
    @Test
    void setDocumentLocator_acceptsNull_andClearsPreviousLocator() {
        // GIVEN a non‑null locator already stored
        Locator first = new LocatorImpl();
        interpreter.setDocumentLocator(first);
        assertNotNull(interpreter.getLocator(), "Pre‑condition: locator should be stored");
        // WHEN a null locator is supplied
        interpreter.setDocumentLocator(null);
        // THEN the internal reference must be cleared
        assertNull(interpreter.getLocator(), "After setting a null locator, getLocator() should return null");
    }

    // --------------------------------------------------------------------- //
    @Test
    void setDocumentLocator_overwritesPreviousLocator() {
        // GIVEN two distinct locator instances
        Locator firstLocator = new LocatorImpl();
        Locator secondLocator = new LocatorImpl();
        // WHEN the first locator is set
        interpreter.setDocumentLocator(firstLocator);
        // AND the second locator is set afterwards
        interpreter.setDocumentLocator(secondLocator);
        // THEN the interpreter must expose the most recent locator
        assertSame(secondLocator, interpreter.getLocator(), "The most recent locator should overwrite the previous one");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "{index}: setDocumentLocator({0}) => expectedLocator={1}")
    @MethodSource("provideLocatorScenarios")
    void setDocumentLocator_parameterized(Locator inputLocator, Locator expectedLocator, String description) {
        // WHEN
        interpreter.setDocumentLocator(inputLocator);
        // THEN
        assertSame(expectedLocator, interpreter.getLocator(), description);
    }
}
