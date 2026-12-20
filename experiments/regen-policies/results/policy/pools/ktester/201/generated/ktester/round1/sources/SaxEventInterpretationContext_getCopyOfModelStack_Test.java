package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getCopyOfModelStack_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    Model modelA;

    @Mock
    Model modelB;

    SaxEventInterpretationContext interpretationContext;

    @Mock
    Model modelC;

    /**
     * Simple mutable implementation of {@link Model} used to verify shallow‑copy semantics.
     * <p>
     * The real {@code Model} class in Logback is an abstract class.  This concrete
     * subclass provides only the minimal behaviour required for the tests – a mutable
     * {@code name} property.  All other abstract methods are left with empty bodies,
     * which is sufficient because the tests never invoke them.
     * </p>
     */
    private static class TestModel extends Model {

        private String name;

        TestModel(String name) {
            this.name = name;
        }

        // -----------------------------------------------------------------
        // The abstract methods of {@code Model} are deliberately given
        // no‑op implementations – the tests only need the ability to store
        // and retrieve a mutable field.
        // -----------------------------------------------------------------
        public void addChild(Model child) {
            // no‑op
        }

        public void setParent(Model parent) {
            // no‑op
        }

        public Model getParent() {
            return null;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        public void addProperty(String key, String value) {
            // no‑op
        }

        public String getProperty(String key) {
            return null;
        }

        public java.util.Map<String, String> getPropertyMap() {
            return java.util.Collections.emptyMap();
        }

        public java.util.List<Model> getChildren() {
            return java.util.Collections.emptyList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the object under test with the mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Populate the internal model stack with two mocked Model instances.
        interpretationContext.pushModel(modelA);
        interpretationContext.pushModel(modelB);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the stack to avoid cross‑test contamination.
        while (!interpretationContext.isModelStackEmpty()) {
            interpretationContext.popModel();
        }
    }

    /* --------------------------------------------------------------------- */
    private Stack<Model> getInternalStackViaReflection() {
        try {
            var field = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            field.setAccessible(true);
            // Suppress unchecked warning – we know the field type.
            @SuppressWarnings("unchecked")
            Stack<Model> internal = (Stack<Model>) field.get(interpretationContext);
            return internal;
        } catch (ReflectiveOperationException e) {
            fail("Unable to access internal modelStack for verification", e);
            // unreachable
            return null;
        }
    }

    @Test
    void getCopyOfModelStack_returnsASeparateStackWithSameElements() {
        // When
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // Then
        assertNotNull(copy, "The returned stack should not be null");
        assertEquals(2, copy.size(), "The copy should contain the same number of elements as the original");
        // The order must be preserved (Stack's iterator reflects insertion order)
        assertSame(modelA, copy.get(0), "First element should be the first model pushed");
        assertSame(modelB, copy.get(1), "Second element should be the second model pushed");
        // The copy must be a different instance from the internal stack.
        assertNotSame(copy, getInternalStackViaReflection(), "The returned stack must be a new instance");
    }

    @Test
    void modifyingReturnedCopyDoesNotAffectOriginalStack() {
        // When
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // remove the top element from the copy
        copy.pop();
        // Then
        assertEquals(1, copy.size(), "Copy should reflect the modification");
        assertEquals(2, interpretationContext.getCopyOfModelStack().size(), "Original internal stack must remain unchanged");
    }

    @Test
    void emptyInternalStack_returnsEmptyCopy() {
        // Arrange: clear the stack populated by @BeforeEach
        while (!interpretationContext.isModelStackEmpty()) {
            interpretationContext.popModel();
        }
        // When
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // Then
        assertNotNull(copy, "Copy should not be null even when internal stack is empty");
        assertTrue(copy.isEmpty(), "Copy should be empty when internal stack is empty");
        // Ensure a new instance is created
        assertNotSame(copy, getInternalStackViaReflection(), "Returned stack must be a distinct instance");
    }

    @Test
    void copyPreservesNullEntry() {
        // Arrange: push a null element followed by a non‑null model
        interpretationContext.pushModel(null);
        interpretationContext.pushModel(modelC);
        // When
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // Then
        assertEquals(4, copy.size(), "Copy should contain all elements (including previously added ones)");
        assertNull(copy.get(2), "Element at index 2 should be null (preserved from original stack)");
        assertSame(modelC, copy.get(3), "Element at index 3 should be the non‑null model");
    }

    @Test
    void internalModelStackNullThrowsNullPointerException() throws Exception {
        // Arrange: set the private field modelStack to null via reflection
        var field = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        field.setAccessible(true);
        field.set(interpretationContext, null);
        // When / Then
        assertThrows(NullPointerException.class, () -> interpretationContext.getCopyOfModelStack(), "Calling getCopyOfModelStack when internal stack is null should throw NPE");
    }

    @Test
    void returnedStackIsDistinctInstanceFromInternalStack() {
        // When
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // Then
        Stack<Model> internal = getInternalStackViaReflection();
        assertNotSame(copy, internal, "Returned stack must not be the same instance as internal stack");
    }

    @Test
    void duplicateModelReferencesArePreservedInCopy() {
        // Arrange: push the same mock three times
        interpretationContext.pushModel(modelA);
        interpretationContext.pushModel(modelA);
        interpretationContext.pushModel(modelA);
        // When
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // Then
        assertEquals(5, copy.size(), "Copy should contain all elements (including those from @BeforeEach)");
        // The three newly added references are at positions 2,3,4
        assertSame(modelA, copy.get(2), "First duplicate reference should be the same object");
        assertSame(modelA, copy.get(3), "Second duplicate reference should be the same object");
        assertSame(modelA, copy.get(4), "Third duplicate reference should be the same object");
    }

    @Test
    void copyUnaffectedByLaterOriginalChanges() {
        // Arrange: obtain a copy of the current stack (modelA, modelB)
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        // Act: mutate the original stack
        interpretationContext.pushModel(modelC);
        // remove modelC again
        interpretationContext.popModel();
        // Assert: the previously captured copy remains unchanged
        assertEquals(2, copy.size(), "Copy size should stay the same after original mutation");
        assertSame(modelA, copy.get(0), "First element of copy should still be modelA");
        assertSame(modelB, copy.get(1), "Second element of copy should still be modelB");
    }

    @Test
    void shallowCopyBehavior_SharedModelReferencesReflectChanges() {
        // Arrange: a mutable Model implementation
        TestModel mutableModel = new TestModel("initial");
        interpretationContext.pushModel(mutableModel);
        // When: obtain a copy and then mutate the model instance
        Stack<Model> copy = interpretationContext.getCopyOfModelStack();
        mutableModel.setName("changed");
        // Then: both stacks should see the updated name (shallow copy)
        TestModel fromOriginal = (TestModel) interpretationContext.peekModel();
        TestModel fromCopy = (TestModel) copy.peek();
        assertEquals("changed", fromOriginal.getName(), "Original stack should reflect the mutation");
        assertEquals("changed", fromCopy.getName(), "Copy stack should reflect the same mutation (shared reference)");
    }

    @Test
    void classCastExceptionWhenIncompatibleElementInStack() throws Exception {
        // Arrange: create a raw Stack containing a String and set it via reflection
        @SuppressWarnings("unchecked")
        Stack rawStack = new Stack();
        rawStack.add("I am not a Model");
        var field = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        field.setAccessible(true);
        field.set(interpretationContext, rawStack);
        // When / Then
        assertThrows(ClassCastException.class, () -> interpretationContext.getCopyOfModelStack(), "Adding an incompatible type should cause ClassCastException");
    }
}
