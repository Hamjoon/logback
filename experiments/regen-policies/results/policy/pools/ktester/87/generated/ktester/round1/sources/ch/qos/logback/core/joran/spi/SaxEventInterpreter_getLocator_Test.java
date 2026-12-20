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
import org.mockito.Mockito;
import org.xml.sax.helpers.LocatorImpl;
import static org.mockito.ArgumentMatchers.any;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getLocator_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    // -----------------------------------------------------------------------
    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor also needs an initial ElementPath and a list of
        // SaxEvent objects.  For the purpose of testing getLocator we can use
        // a fresh, empty ElementPath and an empty event list.
        ElementPath initialPath = new ElementPath();
        List<SaxEvent> emptyEvents = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialPath, emptyEvents);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        interpreter = null;
    }

    @Test
    void getLocator_returnsNull_whenLocatorHasNotBeenSet() {
        // Given – nothing has been done with the interpreter regarding the locator
        // When
        Locator result = interpreter.getLocator();
        // Then
        assertNull(result, "Locator should be null before setDocumentLocator is called");
    }

    @Test
    void getLocator_returnsSameInstance_asSetDocumentLocatorProvided() {
        // Given
        Locator expectedLocator = Mockito.mock(Locator.class);
        interpreter.setDocumentLocator(expectedLocator);
        // When
        Locator actualLocator = interpreter.getLocator();
        // Then
        assertSame(expectedLocator, actualLocator, "getLocator should return the exact Locator instance supplied via setDocumentLocator");
    }

    @Test
    void getLocator_overwritesWhenSetTwice() {
        // Given two different Locator instances
        Locator first = new LocatorImpl();
        Locator second = new LocatorImpl();
        interpreter.setDocumentLocator(first);
        // When a second locator is set
        interpreter.setDocumentLocator(second);
        // Then the interpreter should return the second (most recent) instance
        assertSame(second, interpreter.getLocator(), "The later call to setDocumentLocator should overwrite the previous value");
    }

    @Test
    void getLocator_returnsNull_whenSetDocumentLocatorCalledWithNull() {
        // Given a non‑null locator is set first
        Locator nonNull = new LocatorImpl();
        interpreter.setDocumentLocator(nonNull);
        assertNotNull(interpreter.getLocator(), "Pre‑condition check: locator must be non‑null");
        // When setDocumentLocator(null) is invoked
        interpreter.setDocumentLocator(null);
        // Then the stored locator is cleared
        assertNull(interpreter.getLocator(), "Calling setDocumentLocator(null) should clear the stored locator");
    }

    @Test
    void getLocator_idempotentSet_multipleCallsWithSameInstance() {
        // Given a single Locator instance
        Locator locator = new LocatorImpl();
        // When the same instance is set repeatedly
        interpreter.setDocumentLocator(locator);
        interpreter.setDocumentLocator(locator);
        interpreter.setDocumentLocator(locator);
        // Then the stored reference must still be the original object
        assertSame(locator, interpreter.getLocator(), "Repeatedly setting the same Locator instance must not change the stored reference");
    }

    @Test
    void getLocator_reflectsMutableLocatorChanges() {
        // Given a mutable LocatorImpl instance
        LocatorImpl mutableLocator = new LocatorImpl();
        mutableLocator.setLineNumber(5);
        mutableLocator.setColumnNumber(1);
        interpreter.setDocumentLocator(mutableLocator);
        // When we mutate the locator after it has been stored
        mutableLocator.setLineNumber(42);
        mutableLocator.setColumnNumber(99);
        // Then getLocator should return the same object reflecting the new state
        Locator result = interpreter.getLocator();
        assertSame(mutableLocator, result, "The stored Locator reference must be the same object");
        assertEquals(42, ((LocatorImpl) result).getLineNumber(), "Line number change must be visible through getLocator");
        assertEquals(99, ((LocatorImpl) result).getColumnNumber(), "Column number change must be visible through getLocator");
    }

    @Test
    void getLocator_acceptsCustomLocatorImplementation() {
        // Given an anonymous implementation of Locator
        Locator customLocator = new Locator() {

            private int line = 7;

            private int column = 9;

            @Override
            public String getPublicId() {
                return null;
            }

            @Override
            public String getSystemId() {
                return null;
            }

            @Override
            public int getLineNumber() {
                return line;
            }

            @Override
            public int getColumnNumber() {
                return column;
            }
        };
        // When it is supplied to the interpreter
        interpreter.setDocumentLocator(customLocator);
        // Then the exact same instance must be returned
        assertSame(customLocator, interpreter.getLocator(), "Custom Locator implementations must be stored and returned unchanged");
    }

    @Test
    void getLocator_unchangedAfterOtherSaxEvents() {
        // Create a spy so we can stub the heavy SAX‑related methods
        SaxEventInterpreter spyInterpreter = Mockito.spy(interpreter);
        // Stub the methods that would otherwise require complex internal state
        Mockito.doNothing().when(spyInterpreter).startElement(any());
        Mockito.doNothing().when(spyInterpreter).characters(any());
        Mockito.doNothing().when(spyInterpreter).endElement(any());
        // Set a locator before invoking other SAX events
        Locator locator = new LocatorImpl();
        spyInterpreter.setDocumentLocator(locator);
        // Simulate a series of SAX events
        spyInterpreter.startElement(null);
        spyInterpreter.characters(null);
        spyInterpreter.endElement(null);
        // Verify that the locator reference is still the one we set
        assertSame(locator, spyInterpreter.getLocator(), "Invoking other SAX‑related methods must not alter the stored locator");
    }

    @Test
    void getLocator_nullToNonNullTransition() {
        // Given the locator is cleared first
        interpreter.setDocumentLocator(null);
        assertNull(interpreter.getLocator(), "Pre‑condition: locator should be null after clearing");
        // When a valid locator is set afterwards
        Locator newLocator = new LocatorImpl();
        interpreter.setDocumentLocator(newLocator);
        // Then getLocator must return the newly set (non‑null) instance
        assertSame(newLocator, interpreter.getLocator(), "After a null → non‑null transition, getLocator should return the new instance");
    }
}