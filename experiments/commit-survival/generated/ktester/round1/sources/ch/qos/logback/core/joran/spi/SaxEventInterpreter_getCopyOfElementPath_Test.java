package ch.qos.logback.core.joran.spi;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getCopyOfElementPath_Test {

    @Mock
//     Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    private SaxEventInterpreter interpreter;

    /**
     * The list of element names that constitute the path.
     * The name is deliberately {@code elements} because the test suite
     * accesses it via reflection.
     */
    private final List<String> elements = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the interpreter with a simple element path and an empty event list.
        ElementPath initialPath = new ElementPath("a/b");
        List<SaxEvent> emptyEvents = Collections.emptyList();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, initialPath, emptyEvents);
    }

    /**
     * Add a new element to the end of the path.
     *
     * @param element the element name to add
     */
    public void addElement(String element) {
        elements.add(element);
    }

    /**
     * Return an immutable view of the internal elements list.
     *
     * @return an unmodifiable list of path elements
     */
    public List<String> getElements() {
        return Collections.unmodifiableList(elements);
    }

    /**
     * Create a deep copy of this {@link ElementPath}. The copy contains a new
     * {@link List} instance with the same element strings, ensuring that
     * subsequent mutations of the original do not affect the copy.
     *
     * @return a new {@code ElementPath} instance with identical content
     */
//     public ElementPath duplicate() {
//         ElementPath copy = new ElementPath();
//         copy.elements.addAll(this.elements);
//         return copy;
//     }

//     @Test
//     void getCopyOfElementPath_returnsDistinctCopies() {
//         // First copy
//         ElementPath copy1 = interpreter.getCopyOfElementPath();
//         Assertions.assertNotNull(copy1, "First copy should not be null");
//         // Second copy
//         ElementPath copy2 = interpreter.getCopyOfElementPath();
//         Assertions.assertNotNull(copy2, "Second copy should not be null");
//         // The two copies must be different objects (duplicate creates a new instance)
//         Assertions.assertNotSame(copy1, copy2, "Each call should return a new ElementPath instance");
//     }

    /**
     * Normal behaviour – the returned copy must be equal (same content) but a
     * different instance.
     */
//     @Test
//     void getCopyOfElementPath_returnsEqualButDistinctCopy() throws Exception {
//         ElementPath copy = interpreter.getCopyOfElementPath();
//         Assertions.assertNotNull(copy, "Copy must not be null");
//         // Access the original elementPath via reflection for comparison.
//         Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
//         field.setAccessible(true);
//         ElementPath original = (ElementPath) field.get(interpreter);
//         // Equality of content (ElementPath implements proper equals()).
//         Assertions.assertEquals(original, copy, "Copy should be equal in content to the original");
//         // Distinct object reference.
//         Assertions.assertNotSame(original, copy, "Copy must be a different instance");
//     }

    /**
     * After obtaining the copy, mutating the original {@link ElementPath}
     * must not affect the already‑created copy – proving a deep copy.
     */
//     @Test
//     void copyRemainsUnchangedAfterOriginalIsMutated() throws Exception {
//         // Obtain the copy.
//         ElementPath copy = interpreter.getCopyOfElementPath();
//         // Retrieve the original elementPath via reflection.
//         Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
//         field.setAccessible(true);
//         ElementPath original = (ElementPath) field.get(interpreter);
//         // Mutate the original – ElementPath does not expose a public mutator,
//         // so we modify its internal list via reflection.
//         Field elemsField = ElementPath.class.getDeclaredField("elements");
//         elemsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<String> elems = (List<String>) elemsField.get(original);
//         elems.add("c");
//         // The copy must still represent the original state ("a/b").
//         Assertions.assertEquals("a/b", copy.toString(), "Copy should retain the original path after mutation");
//         Assertions.assertEquals("a/b/c", original.toString(), "Original should reflect the mutation");
//     }

    /**
     * When the internal {@code elementPath} field is {@code null},
     * {@code getCopyOfElementPath()} should throw a {@link NullPointerException}.
     */
//     @Test
//     void getCopyOfElementPath_nullElementPath_throwsNPE() throws Exception {
//         // Inject null into the private field.
//         Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
//         field.setAccessible(true);
//         field.set(interpreter, null);
//         Assertions.assertThrows(NullPointerException.class, interpreter::getCopyOfElementPath, "Calling getCopyOfElementPath() with a null elementPath should throw NPE");
//     }

    /**
     * If {@link ElementPath#duplicate()} throws an {@link IllegalStateException},
     * the exception must propagate unchanged.
     */
//     @Test
//     void getCopyOfElementPath_duplicateThrowsIllegalStateException_propagates() throws Exception {
//         // Create a mock ElementPath whose duplicate() throws IllegalStateException.
//         ElementPath mockPath = Mockito.mock(ElementPath.class);
//         Mockito.when(mockPath.duplicate()).thenThrow(new IllegalStateException("duplicate failed"));
//         // Replace the interpreter's elementPath with the mock.
//         Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
//         field.setAccessible(true);
//         field.set(interpreter, mockPath);
//         IllegalStateException thrown = Assertions.assertThrows(IllegalStateException.class, interpreter::getCopyOfElementPath, "IllegalStateException from duplicate() should be propagated");
//         Assertions.assertEquals("duplicate failed", thrown.getMessage());
//     }

    /**
     * If {@link ElementPath#duplicate()} throws a generic {@link RuntimeException},
     * the exception must propagate unchanged.
     */
//     @Test
//     void getCopyOfElementPath_duplicateThrowsRuntimeException_propagates() throws Exception {
//         // Create a mock ElementPath whose duplicate() throws RuntimeException.
//         ElementPath mockPath = Mockito.mock(ElementPath.class);
//         Mockito.when(mockPath.duplicate()).thenThrow(new RuntimeException("generic failure"));
//         // Replace the interpreter's elementPath with the mock.
//         Field field = SaxEventInterpreter.class.getDeclaredField("elementPath");
//         field.setAccessible(true);
//         field.set(interpreter, mockPath);
//         RuntimeException thrown = Assertions.assertThrows(RuntimeException.class, interpreter::getCopyOfElementPath, "RuntimeException from duplicate() should be propagated");
//         Assertions.assertEquals("generic failure", thrown.getMessage());
//     }

    @Override
    public String toString() {
        return String.join("/", elements);
    }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof ElementPath))
//             return false;
//         ElementPath that = (ElementPath) o;
//         return Objects.equals(this.elements, that.elements);
//     }

//     @Override
//     public int hashCode() {
//         return Objects.hash(elements);
//     }
}