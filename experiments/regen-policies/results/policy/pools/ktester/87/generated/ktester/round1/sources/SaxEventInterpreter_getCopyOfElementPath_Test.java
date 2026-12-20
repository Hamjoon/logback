package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getCopyOfElementPath_Test {

    // Mocks for the dependencies required by SaxEventInterpreter
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    // Instance under test and its collaborators
    private SaxEventInterpreter interpreter;

    private ElementPath initialPath;

    private List<SaxEvent> emptyEventList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete ElementPath that will be duplicated.
        // The constructor {@code new ElementPath(String)} builds a path from a
        // slash‑separated string (e.g. "a/b").
        initialPath = new ElementPath("a/b");
        // An empty list of SaxEvent objects – the interpreter does not need any
        // events for the getCopyOfElementPath() test.
        emptyEventList = new ArrayList<>();
        // Build the interpreter with mocked Context and RuleStore.
        // The real SaxEventInterpreter has a constructor taking (Context,
        // RuleStore, ElementPath, List<SaxEvent>).  This mirrors the production
        // code used in Logback.
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialPath, emptyEventList);
    }

    @Test
    void getCopyOfElementPath_returnsDuplicate() {
        // When
        ElementPath copy = interpreter.getCopyOfElementPath();
        // Then
        assertNotNull(copy, "The returned ElementPath should not be null");
        assertNotSame(initialPath, copy, "The returned ElementPath should be a different instance (a duplicate)");
        // Additional sanity check – the copy should be of the expected type.
        assertEquals(ElementPath.class, copy.getClass(), "The returned object should be an instance of ElementPath");
    }

    // --------------------------------------------------------------------- //
    @Test
    void getCopyOfElementPath_returnsDuplicateWithSameContent() {
        // When
        ElementPath copy = interpreter.getCopyOfElementPath();
        // Then – the copy must not be the same reference
        assertNotNull(copy, "The returned ElementPath should not be null");
        assertNotSame(initialPath, copy, "The returned ElementPath should be a different instance (a duplicate)");
        // And the content must be equal.  ElementPath overrides toString() to
        // return the slash‑separated representation, which is sufficient for
        // an equality check in this context.
        assertEquals(initialPath.toString(), copy.toString(), "The duplicated ElementPath should contain the same path elements as the original");
    }

    // --------------------------------------------------------------------- //
    @Test
    void getCopyOfElementPath_modifyingCopyDoesNotAffectOriginal() {
        // When – obtain a duplicate
        ElementPath copy = interpreter.getCopyOfElementPath();
        // Mutate the copy.  ElementPath provides a push(String) method that
        // adds a new element to the end of the path.
        copy.push("c");
        // Then – the original must stay unchanged
        assertEquals("a/b", initialPath.toString(), "Original ElementPath must remain unchanged after the copy is mutated");
        assertEquals("a/b/c", copy.toString(), "Copy should reflect the mutation while original stays the same");
    }

    // --------------------------------------------------------------------- //
    @Test
    void getCopyOfElementPath_whenElementPathIsNull_throwsNullPointerException() throws Exception {
        // Use reflection to set the private field 'elementPath' to null.
        Field elementPathField = SaxEventInterpreter.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        elementPathField.set(interpreter, null);
        // Expect a NullPointerException when invoking the method.
        assertThrows(NullPointerException.class, () -> interpreter.getCopyOfElementPath(), "Calling getCopyOfElementPath() with a null elementPath should throw NPE");
    }
}
