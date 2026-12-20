package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EmptyStackException;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_popModel_Test {

    // ------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    // ------------------------------------------------------------------------
    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // The real class has a constructor that accepts a Context and an interpreter.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // The Stack inside SaxEventInterpretationContext is private; we simply
        // discard the instance so that the next test gets a clean one.
        interpretationContext = null;
    }

    /**
     * Supplies the arguments for {@link #popModel_whenStackHasElements}.
     *
     * <p>Two scenarios:
     * <ul>
     *   <li>Single model pushed – pop returns that model.</li>
     *   <li>Two models pushed – pop returns the second (top) model, first remains.</li>
     * </ul>
     */
    private static Stream<Arguments> provideStackHasElementsCases() {
        Model model1 = mock(Model.class);
        Model model2 = mock(Model.class);
        return Stream.of(arguments(List.of(model1), model1, "Push a single Model, then pop – should return that Model."), arguments(List.of(model1, model2), model2, "Push two Models, then pop – should return the second (top) Model."));
    }

    @Test
    void popModel_returnsPreviouslyPushedModel() {
        // GIVEN – a model that has been pushed onto the internal stack
        Model mockModel = mock(Model.class);
        interpretationContext.pushModel(mockModel);
        // WHEN – the popModel method is invoked
        Model popped = interpretationContext.popModel();
        // THEN – the popped model is the same instance that was pushed
        assertSame(mockModel, popped, "popModel should return the model that was most recently pushed");
        // The stack should now be empty
        assertTrue(interpretationContext.isModelStackEmpty(), "After popping the only element, the model stack must be empty");
    }

    @Test
    void popModel_throwsEmptyStackException_whenStackIsEmpty() {
        // GIVEN – an empty model stack (new context is already empty)
        // WHEN / THEN – calling popModel on an empty stack should raise
        // java.util.EmptyStackException
        assertThrows(EmptyStackException.class, () -> interpretationContext.popModel(), "popModel should throw EmptyStackException when the stack is empty");
    }

    @Test
    void popModel_behavesCorrectly_withMultiplePushes() {
        // GIVEN – several models pushed in order
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        Model third = mock(Model.class);
        interpretationContext.pushModel(first);
        interpretationContext.pushModel(second);
        interpretationContext.pushModel(third);
        // WHEN – pop three times
        Model poppedThird = interpretationContext.popModel();
        Model poppedSecond = interpretationContext.popModel();
        Model poppedFirst = interpretationContext.popModel();
        // THEN – LIFO order is respected
        assertSame(third, poppedThird, "First pop should return the last pushed model");
        assertSame(second, poppedSecond, "Second pop should return the second pushed model");
        assertSame(first, poppedFirst, "Third pop should return the first pushed model");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack must be empty after popping all pushed models");
    }

    /**
     * Parameterized test that pushes one or more {@link Model} instances onto the
     * internal stack and verifies that {@code popModel()} returns the element
     * at the top (LIFO) while leaving the remaining elements untouched.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideStackHasElementsCases")
    void popModel_whenStackHasElements(List<Model> modelsToPush, Model expectedReturnedModel, String description) {
        // GIVEN – push the supplied models in the order they appear in the list
        modelsToPush.forEach(interpretationContext::pushModel);
        // WHEN – pop once
        Model actual = interpretationContext.popModel();
        // THEN – the popped model must be the one that was on top of the stack
        assertSame(expectedReturnedModel, actual, "popModel should return the most recently pushed model (LIFO).");
        // Additional verification: if more than one model was pushed, the next
        // element should now be on top of the stack.
        if (modelsToPush.size() > 1) {
            Model expectedNext = modelsToPush.get(modelsToPush.size() - 2);
            assertSame(expectedNext, interpretationContext.peekModel(), "After popping, the next model should become the top of the stack.");
        } else {
            // Stack should be empty when only a single element was pushed.
            assertTrue(interpretationContext.isModelStackEmpty(), "Stack must be empty after popping the sole element.");
        }
    }

    // ------------------------------------------------------------------------
    @Test
    void popModel_whenStackEmpty() {
        // GIVEN – a freshly created context whose stack is empty
        // WHEN / THEN – invoking popModel must throw EmptyStackException
        assertThrows(EmptyStackException.class, interpretationContext::popModel, "popModel should throw EmptyStackException when the stack is empty.");
    }

    // ------------------------------------------------------------------------
    @Test
    void popModel_whenModelStackNull() throws Exception {
        // GIVEN – forcibly set the private 'modelStack' field to null via reflection
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, null);
        // WHEN / THEN – calling popModel now results in NullPointerException
        assertThrows(NullPointerException.class, interpretationContext::popModel, "popModel should throw NullPointerException when internal modelStack is null.");
    }
}
