package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getCopyOfModelStack_Test {

    // --------------------------------------------------------------------- //
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    // --------------------------------------------------------------------- //
    SaxEventInterpretationContext ictx;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test needs a Context and a SaxEventInterpreter.
        // Both are mocked because their behaviour is irrelevant for the
        // getCopyOfModelStack() method.
        ictx = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    // --------------------------------------------------------------------- //
    private Stack<Model> getInternalStackViaReflection() {
        try {
            var field = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Stack<Model> stack = (Stack<Model>) field.get(ictx);
            return stack;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access internal modelStack for test verification", e);
        }
    }

    // Helper – set the internal stack to null (used for the exception test)
    private void setInternalStackToNullViaReflection() {
        try {
            Field f = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            f.set(ictx, null);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to set internal modelStack to null", e);
        }
    }

    private static Stream<Arguments> modelStackProvider() {
        Model a = mock(Model.class);
        Model b = mock(Model.class);
        Model c = mock(Model.class);
        return Stream.of(Arguments.of(1, List.of(a)), Arguments.of(2, List.of(a, b)), Arguments.of(3, List.of(a, b, c)));
    }

    @Test
    void getCopyOfModelStack_returnsEmptyCopyWhenStackIsEmpty() {
        // GIVEN – the model stack is empty (the constructor creates an empty Stack)
        // WHEN
        Stack<Model> copy = ictx.getCopyOfModelStack();
        // THEN
        assertNotNull(copy, "The returned copy must not be null");
        assertTrue(copy.isEmpty(), "The copy should be empty when the original stack is empty");
        // Ensure it is a different instance
        assertNotSame(copy, getInternalStackViaReflection(), "The copy must be a new Stack instance");
    }

    @Test
    void getCopyOfModelStack_returnsIndependentCopyWithSameElements() {
        // GIVEN – push two distinct Model mocks onto the internal stack
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        ictx.pushModel(modelA);
        ictx.pushModel(modelB);
        // WHEN
        Stack<Model> copy = ictx.getCopyOfModelStack();
        // THEN – the copy contains the same elements in the same order
        assertEquals(2, copy.size(), "Copy should contain exactly two elements");
        assertSame(modelA, copy.get(0), "First element should be the first pushed model");
        assertSame(modelB, copy.get(1), "Second element should be the second pushed model");
        // AND – the copy is a different Stack instance
        assertNotSame(copy, getInternalStackViaReflection(), "Returned Stack must not be the same object as the internal stack");
        // AND – mutating the copy must not affect the original stack
        // remove the top element from the copy
        copy.pop();
        assertEquals(2, ictx.getCopyOfModelStack().size(), "Original stack size must remain unchanged after mutating the copy");
    }

    @Test
    void getCopyOfModelStack_returnsIndependentCopyWithSameElements_TwoElements() {
        // GIVEN – push two distinct Model mocks onto the internal stack
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        ictx.pushModel(modelA);
        ictx.pushModel(modelB);
        // WHEN
        Stack<Model> copy = ictx.getCopyOfModelStack();
        // THEN – the copy contains the same elements in the same order
        assertEquals(2, copy.size(), "Copy should contain exactly two elements");
        assertSame(modelA, copy.get(0), "First element should be the first pushed model");
        assertSame(modelB, copy.get(1), "Second element should be the second pushed model");
        // AND – the copy is a different Stack instance
        assertNotSame(copy, getInternalStackViaReflection(), "Returned Stack must not be the same object as the internal stack");
        // AND – mutating the copy must not affect the original stack
        // remove the top element from the copy
        copy.pop();
        assertEquals(2, ictx.getCopyOfModelStack().size(), "Original stack size must remain unchanged after mutating the copy");
    }

    /**
     * Parameterised test that verifies the copy contains the same elements
     * (including order) for 1, 2 and 3 pushed models.
     */
    @ParameterizedTest(name = "{index} => numberOfModels={0}")
    @MethodSource("modelStackProvider")
    void getCopyOfModelStack_preservesOrderAndSize(int numberOfModels, List<Model> models) {
        // GIVEN – push the supplied models onto the internal stack
        models.forEach(ictx::pushModel);
        // WHEN
        Stack<Model> copy = ictx.getCopyOfModelStack();
        // THEN – size matches
        assertEquals(numberOfModels, copy.size(), "Copy size must match the number of pushed models");
        // AND – order is preserved (Stack#get(i) returns element at index i)
        for (int i = 0; i < numberOfModels; i++) {
            assertSame(models.get(i), copy.get(i), "Element at position " + i + " must be the same as the pushed model");
        }
        // AND – copy is a distinct instance
        assertNotSame(copy, getInternalStackViaReflection(), "Returned Stack must be a new instance");
    }

    @Test
    void getCopyOfModelStack_copyRemainsUnchangedAfterInternalMutation() {
        // GIVEN – push a single model and obtain a copy
        Model modelA = mock(Model.class);
        ictx.pushModel(modelA);
        Stack<Model> copy = ictx.getCopyOfModelStack();
        // WHEN – mutate the internal stack
        Model modelB = mock(Model.class);
        ictx.pushModel(modelB);
        // THEN – the previously obtained copy is unaffected
        assertEquals(1, copy.size(), "Copy size must stay unchanged after internal mutation");
        assertSame(modelA, copy.peek(), "Copy must still contain the original element");
    }

    @Test
    void getCopyOfModelStack_internalStackUnchangedAfterCopyMutation() {
        // GIVEN – push two models and obtain a copy
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        ictx.pushModel(modelA);
        ictx.pushModel(modelB);
        Stack<Model> copy = ictx.getCopyOfModelStack();
        // WHEN – mutate the copy (pop top element)
        copy.pop();
        // THEN – internal stack still contains both elements
        Stack<Model> internal = getInternalStackViaReflection();
        assertEquals(2, internal.size(), "Internal stack must retain its original size");
        assertSame(modelA, internal.get(0));
        assertSame(modelB, internal.get(1));
    }

    @Test
    void getCopyOfModelStack_copiesNullElementsPreservingOrder() {
        // GIVEN – push model, null, model
        Model modelX = mock(Model.class);
        Model modelY = mock(Model.class);
        ictx.pushModel(modelX);
        ictx.pushModel(null);
        ictx.pushModel(modelY);
        // WHEN
        Stack<Model> copy = ictx.getCopyOfModelStack();
        // THEN – copy contains the same sequence including the null
        assertEquals(3, copy.size(), "Copy must contain three elements");
        assertSame(modelX, copy.get(0), "First element must be modelX");
        assertNull(copy.get(1), "Second element must be null");
        assertSame(modelY, copy.get(2), "Third element must be modelY");
    }

    @Test
    void getCopyOfModelStack_throwsNPEWhenInternalStackIsNull() {
        // GIVEN – force the internal stack to be null via reflection
        setInternalStackToNullViaReflection();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ictx.getCopyOfModelStack(), "Calling getCopyOfModelStack() with a null internal stack should throw NPE");
    }
}