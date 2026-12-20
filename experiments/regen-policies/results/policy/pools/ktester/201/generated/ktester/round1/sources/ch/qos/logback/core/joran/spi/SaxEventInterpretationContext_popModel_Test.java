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

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_popModel_Test {

    /**
     * Mocked {@link Context} required by the constructor.
     */
    @Mock
    Context mockContext;

    /**
     * Mocked {@link SaxEventInterpreter} required by the constructor.
     */
    @Mock
    SaxEventInterpreter mockInterpreter;

    /**
     * Instance under test.
     */
    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test case.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        interpretationContext = null;
    }

    /**
     * Provides test data for normal operation scenarios.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>a description (used only for readability in the test name),</li>
     *   <li>an array of models to push (bottom → top),</li>
     *   <li>the expected model that {@code popModel()} should return,</li>
     *   <li>the expected size of the stack after the pop.</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalOperationProvider() {
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        Model modelC = mock(Model.class);
        return Stream.of(// single element case
        org.junit.jupiter.params.provider.Arguments.of("single element", new Model[] { modelA }, modelA, 0), // three‑element LIFO case (modelC is top)
        org.junit.jupiter.params.provider.Arguments.of("three elements LIFO", new Model[] { modelA, modelB, modelC }, modelC, 2));
    }

    @Test
    @DisplayName("popModel() returns the model that was pushed and empties the stack")
    void popModel_returnsPushedModel_andEmptiesStack() {
        // GIVEN
        Model model = mock(Model.class);
        interpretationContext.pushModel(model);
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should contain the pushed model before pop");
        // WHEN
        Model popped = interpretationContext.popModel();
        // THEN
        assertSame(model, popped, "popModel() should return the same instance that was pushed");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after the model has been popped");
    }

    @Test
    @DisplayName("popModel() throws EmptyStackException when the stack is empty")
    void popModel_throwsWhenStackEmpty() {
        // GIVEN
        assertTrue(interpretationContext.isModelStackEmpty(), "Pre‑condition: the model stack must be empty");
        // WHEN / THEN
        assertThrows(EmptyStackException.class, () -> interpretationContext.popModel(), "popModel() should throw EmptyStackException when the stack is empty");
    }

    @Test
    @DisplayName("popModel() follows LIFO order for multiple models")
    void popModel_obeysLifoOrder() {
        // GIVEN
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        interpretationContext.pushModel(first);
        interpretationContext.pushModel(second);
        // WHEN
        // should be 'second'
        Model poppedFirst = interpretationContext.popModel();
        // should be 'first'
        Model poppedSecond = interpretationContext.popModel();
        // THEN
        assertSame(second, poppedFirst, "First pop should return the most recently pushed model");
        assertSame(first, poppedSecond, "Second pop should return the earlier pushed model");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping all models");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("normalOperationProvider")
    @DisplayName("popModel() returns the correct model and updates stack size")
    void popModel_normalOperation(String description, Model[] toPush, Model expectedPopped, int expectedSizeAfterPop) {
        // GIVEN: push the supplied models in order (bottom → top)
        for (Model m : toPush) {
            interpretationContext.pushModel(m);
        }
        assertFalse(interpretationContext.isModelStackEmpty(), "Pre‑condition: stack must contain elements before pop");
        // WHEN
        Model popped = interpretationContext.popModel();
        // THEN
        assertSame(expectedPopped, popped, "popModel() should return the model that was on top of the stack");
        // Verify the remaining size by checking emptiness or peeking the top element
        if (expectedSizeAfterPop == 0) {
            assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping the only element");
        } else {
            assertFalse(interpretationContext.isModelStackEmpty(), "Stack should not be empty when expected size > 0");
            // The new top should be the element that was just below the popped one
            Model expectedNewTop = toPush[toPush.length - 2];
            assertSame(expectedNewTop, interpretationContext.peekModel(), "After pop, the new top of the stack should be the previous element");
        }
    }

    @Test
    @DisplayName("isModelStackEmpty() returns true after popping the only element")
    void popModel_sideEffect_isEmptyAfterSinglePop() {
        // GIVEN
        Model only = mock(Model.class);
        interpretationContext.pushModel(only);
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should contain the element before pop");
        // WHEN
        interpretationContext.popModel();
        // THEN
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack must be empty after popping the sole element");
    }

    @Test
    @DisplayName("peekModel() returns the new top after popping the previous top")
    void popModel_sideEffect_peekAfterPop() {
        // GIVEN a stack of three models: A (bottom), B, C (top)
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        Model modelC = mock(Model.class);
        interpretationContext.pushModel(modelA);
        interpretationContext.pushModel(modelB);
        interpretationContext.pushModel(modelC);
        assertSame(modelC, interpretationContext.peekModel(), "Top before pop should be modelC");
        // WHEN
        Model popped = interpretationContext.popModel();
        // THEN
        assertSame(modelC, popped, "popModel() should return modelC");
        assertSame(modelB, interpretationContext.peekModel(), "After popping modelC, peekModel() should return modelB");
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should still contain two elements");
    }

    @Test
    @DisplayName("popModel() throws NullPointerException when internal modelStack is null")
    void popModel_nullStack_throwsNPE() throws Exception {
        // GIVEN: force the private field 'modelStack' to null via reflection
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> interpretationContext.popModel(), "If internal modelStack is null, popModel() should throw NullPointerException");
    }
}
