package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getCopyOfElementPath_Test {

    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the interpreter with a simple element path and an empty event list.
        ElementPath initialPath = new ElementPath("a/b");
        List<SaxEvent> emptyEvents = Collections.emptyList();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialPath, emptyEvents);
    }

    @Test
    void getCopyOfElementPath_returnsDistinctCopies() {
        // First copy
        ElementPath copy1 = interpreter.getCopyOfElementPath();
        assertNotNull(copy1, "First copy should not be null");
        // Second copy
        ElementPath copy2 = interpreter.getCopyOfElementPath();
        assertNotNull(copy2, "Second copy should not be null");
        // The two copies must be different objects (duplicate creates a new instance)
        assertNotSame(copy1, copy2, "Each call should return a new ElementPath instance");
    }

    /**
     * Normal behaviour – the returned copy must be equal (same content) but a
     * different instance.
     */
    @Test
    void getCopyOfElementPath_returnsEqualButDistinctCopy() throws Exception {
        ElementPath copy = interpreter.getCopyOfElementPath();
        assertNotNull(copy, "Copy must not be null");
        // Access the original elementPath via reflection for comparison.
        Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
        field.setAccessible(true);
        ElementPath original = (ElementPath) field.get(interpreter);
        // Equality of content (ElementPath implements proper equals()).
        assertEquals(original, copy, "Copy should be equal in content to the original");
        // Distinct object reference.
        assertNotSame(original, copy, "Copy must be a different instance");
    }

    /**
     * After obtaining the copy, mutating the original {@link ElementPath}
     * must not affect the already‑created copy – proving a deep copy.
     */
    @Test
    void copyRemainsUnchangedAfterOriginalIsMutated() throws Exception {
        // Obtain the copy.
        ElementPath copy = interpreter.getCopyOfElementPath();
        // Retrieve the original elementPath via reflection.
        Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
        field.setAccessible(true);
        ElementPath original = (ElementPath) field.get(interpreter);
        // Mutate the original – ElementPath does not expose a public mutator,
        // so we modify its internal list via reflection.
        Field elemsField = ElementPath.class.getDeclaredField("elements");
        elemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> elems = (List<String>) elemsField.get(original);
        elems.add("c");
        // The copy must still represent the original state ("a/b").
        assertEquals("a/b", copy.toString(), "Copy should retain the original path after mutation");
        assertEquals("a/b/c", original.toString(), "Original should reflect the mutation");
    }

    /**
     * When the internal {@code elementPath} field is {@code null},
     * {@code getCopyOfElementPath()} should throw a {@link NullPointerException}.
     */
    @Test
    void getCopyOfElementPath_nullElementPath_throwsNPE() throws Exception {
        // Inject null into the private field.
        Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
        field.setAccessible(true);
        field.set(interpreter, null);
        assertThrows(NullPointerException.class, interpreter::getCopyOfElementPath, "Calling getCopyOfElementPath() with a null elementPath should throw NPE");
    }

    /**
     * If {@link ElementPath#duplicate()} throws an {@link IllegalStateException},
     * the exception must propagate unchanged.
     */
    @Test
    void getCopyOfElementPath_duplicateThrowsIllegalStateException_propagates() throws Exception {
        // Create a mock ElementPath whose duplicate() throws IllegalStateException.
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockPath.duplicate()).thenThrow(new IllegalStateException("duplicate failed"));
        // Replace the interpreter's elementPath with the mock.
        Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
        field.setAccessible(true);
        field.set(interpreter, mockPath);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, interpreter::getCopyOfElementPath, "IllegalStateException from duplicate() should be propagated");
        assertEquals("duplicate failed", thrown.getMessage());
    }

    /**
     * If {@link ElementPath#duplicate()} throws a generic {@link RuntimeException},
     * the exception must propagate unchanged.
     */
    @Test
    void getCopyOfElementPath_duplicateThrowsRuntimeException_propagates() throws Exception {
        // Create a mock ElementPath whose duplicate() throws RuntimeException.
        ElementPath mockPath = Mockito.mock(ElementPath.class);
        Mockito.when(mockPath.duplicate()).thenThrow(new RuntimeException("generic failure"));
        // Replace the interpreter's elementPath with the mock.
        Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
        field.setAccessible(true);
        field.set(interpreter, mockPath);
        RuntimeException thrown = assertThrows(RuntimeException.class, interpreter::getCopyOfElementPath, "RuntimeException from duplicate() should be propagated");
        assertEquals("generic failure", thrown.getMessage());
    }
}
