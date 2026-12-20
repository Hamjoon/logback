package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Stack;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_popModel_Test {

    /**
     * The class under test.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Mocked dependencies required by the constructor.
     */
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * Sample models used in the tests.
     */
    @Mock
    private Model modelA;

    @Mock
    private Model modelB;

    @Mock
    private Model modelC;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the references; the mock objects are sufficient.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Supplies different stack configurations for the parameterized test above.
     */
    private static Stream<Arguments> provideStackScenarios() {
        // First scenario – a two‑element stack: A (bottom) then B (top)
        Model a = mock(Model.class);
        Model b = mock(Model.class);
        Stack<Model> twoElementStack = new Stack<>();
        // bottom
        twoElementStack.push(a);
        // top
        twoElementStack.push(b);
        // Second scenario – a single‑element stack (optional, shown for completeness)
        Model c = mock(Model.class);
        Stack<Model> singleElementStack = new Stack<>();
        singleElementStack.push(c);
        return Stream.of(Arguments.of("Two-element stack (A bottom, B top)", twoElementStack, // first pop should return B
        b, // second pop should return A
        a), Arguments.of("Single-element stack (C only)", singleElementStack, // first pop returns C
        c, // second pop should fail with EmptyStackException
        null));
    }

    @Test
    @DisplayName("popModel() returns the top model and removes it from the stack")
    void popModel_returnsTopModelAndRemovesIt() {
        // given – push two models onto the stack (modelA at bottom, modelB on top)
        interpretationContext.pushModel(modelA);
        interpretationContext.pushModel(modelB);
        // when – pop the top model
        Model popped = interpretationContext.popModel();
        // then – the popped model is the one that was on top
        assertSame(modelB, popped, "popModel should return the model that was on top of the stack");
        // the stack should now contain only the first model
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should not be empty after popping one of two elements");
        assertSame(modelA, interpretationContext.peekModel(), "After popping, the remaining top of the stack should be the first model pushed");
    }

    @Test
    @DisplayName("popModel() on an empty stack throws EmptyStackException")
    void popModel_onEmptyStack_throwsEmptyStackException() {
        // given – an empty stack (no push performed)
        // when / then – popping should raise the standard EmptyStackException
        assertThrows(EmptyStackException.class, () -> interpretationContext.popModel(), "popModel should propagate EmptyStackException when the stack is empty");
    }

    @Test
    @DisplayName("popModel() with a single model returns it and empties the stack")
    void popModel_singleModel_returnsModelAndEmptiesStack() {
        // given – push a single model
        interpretationContext.pushModel(modelA);
        // when – pop it
        Model popped = interpretationContext.popModel();
        // then – the returned model is the one we pushed and the stack is empty
        assertSame(modelA, popped, "popModel should return the only model present");
        assertTrue(interpretationContext.isModelStackEmpty(), "After popping the sole model, the stack must be empty");
    }

    @Test
    @DisplayName("popModel() respects LIFO order with multiple models")
    void popModel_multipleModels_LIFOorder() {
        // given – push three models (A bottom, B middle, C top)
        interpretationContext.pushModel(modelA);
        interpretationContext.pushModel(modelB);
        interpretationContext.pushModel(modelC);
        // when – first pop
        Model firstPop = interpretationContext.popModel();
        // then – topmost (C) is returned, remaining stack has B on top
        assertSame(modelC, firstPop, "First pop should return the last pushed model (C)");
        assertSame(modelB, interpretationContext.peekModel(), "After first pop, the new top should be the second‑last pushed model (B)");
        // when – second pop
        Model secondPop = interpretationContext.popModel();
        // then – B is returned, A remains on top
        assertSame(modelB, secondPop, "Second pop should return the next model (B)");
        assertSame(modelA, interpretationContext.peekModel(), "After second pop, the remaining top should be the first pushed model (A)");
    }

    @Test
    @DisplayName("popModel() after push and peek returns the same instance")
    void popModel_afterPushAndPeek_returnsSameInstance() {
        // given – push a model and peek to confirm it's on top
        interpretationContext.pushModel(modelA);
        Model peeked = interpretationContext.peekModel();
        assertSame(modelA, peeked, "peekModel should return the model that was just pushed");
        // when – pop the model
        Model popped = interpretationContext.popModel();
        // then – the popped model is the same instance and the stack is empty
        assertSame(modelA, popped, "popModel should return the same instance that was peeked");
        assertTrue(interpretationContext.isModelStackEmpty(), "The stack must be empty after popping the only element");
    }

    @Test
    @DisplayName("popModel() throws NullPointerException when internal stack is null")
    void popModel_nullInternalStack_throwsNPE() throws Exception {
        // given – force the private field 'modelStack' to null via reflection
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, null);
        // when / then – invoking popModel should result in NPE
        assertThrows(NullPointerException.class, () -> interpretationContext.popModel(), "If the internal modelStack is null, popModel should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideStackScenarios")
    @DisplayName("popModel() parameterized LIFO checks")
    void popModel_parameterizedLIFO(String description, Stack<Model> initialStack, Model expectedFirstPop, Model expectedSecondPop) {
        // given – replace the internal stack with a prepared one
        try {
            Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
            stackField.setAccessible(true);
            // clone the supplied stack to avoid side‑effects on the source data
            @SuppressWarnings("unchecked")
            Stack<Model> clone = (Stack<Model>) initialStack.clone();
            stackField.set(interpretationContext, clone);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        // when – first pop
        Model first = interpretationContext.popModel();
        // then – verify the first result (may be null)
        assertSame(expectedFirstPop, first, "First pop should match expected model");
        // when – second pop (if an expected value is supplied)
        if (expectedSecondPop != null) {
            Model second = interpretationContext.popModel();
            assertSame(expectedSecondPop, second, "Second pop should match expected model");
        } else {
            // otherwise the stack should be exhausted and an EmptyStackException is expected
            assertThrows(EmptyStackException.class, () -> interpretationContext.popModel(), "Second pop should fail with EmptyStackException when stack is exhausted");
        }
    }
}
