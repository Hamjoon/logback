package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Stack;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_popModel_Test {

    private ModelInterpretationContext mic;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context – the concrete implementation is not required for popModel()
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Supplies different counts of models to the parameterized test.
     */
    private static Stream<Integer> modelCountProvider() {
        // a few representative sizes
        return Stream.of(1, 2, 3, 5);
    }

    @Test
    void popModel_returnsPreviouslyPushedModel() {
        // given
        Model mockModel = mock(Model.class);
        mic.pushModel(mockModel);
        // when
        Model popped = mic.popModel();
        // then
        assertSame(mockModel, popped, "popModel should return the model that was pushed");
        assertTrue(mic.isModelStackEmpty(), "model stack should be empty after popping the only element");
    }

    @Test
    void popModel_onEmptyStack_throwsEmptyStackException() {
        // given: the model stack is empty (new instance)
        // when / then
        assertThrows(EmptyStackException.class, () -> mic.popModel(), "popModel should throw EmptyStackException when the stack is empty");
    }

    /**
     * Verify LIFO behaviour when three distinct models are pushed.
     * The method should return the models in reverse order of insertion.
     */
    @Test
    void popModel_multiplePushesLifoOrder() {
        // given three distinct mock models
        Model modelA = mock(Model.class, "modelA");
        Model modelB = mock(Model.class, "modelB");
        Model modelC = mock(Model.class, "modelC");
        mic.pushModel(modelA);
        mic.pushModel(modelB);
        mic.pushModel(modelC);
        // when & then: first pop returns modelC
        Model firstPop = mic.popModel();
        assertSame(modelC, firstPop, "First pop should return the last pushed model (modelC)");
        assertEquals(2, mic.modelStack.size(), "Stack size should be 2 after one pop");
        // second pop returns modelB
        Model secondPop = mic.popModel();
        assertSame(modelB, secondPop, "Second pop should return modelB");
        assertEquals(1, mic.modelStack.size(), "Stack size should be 1 after two pops");
        // third pop returns modelA
        Model thirdPop = mic.popModel();
        assertSame(modelA, thirdPop, "Third pop should return modelA");
        assertTrue(mic.isModelStackEmpty(), "Stack should be empty after popping all models");
    }

    /**
     * Verify that after popping once from a stack of two models,
     * the returned model is the one that was pushed last and the stack size is reduced to one.
     */
    @Test
    void popModel_twoModels_onePop() {
        // given two models
        Model first = mock(Model.class, "first");
        Model second = mock(Model.class, "second");
        mic.pushModel(first);
        // this should be on top
        mic.pushModel(second);
        // when
        Model popped = mic.popModel();
        // then
        assertSame(second, popped, "popModel should return the most recently pushed model (second)");
        assertEquals(1, mic.modelStack.size(), "Stack size should be 1 after a single pop");
        // peek to ensure the remaining model is the first one
        Model remaining = mic.peekModel();
        assertSame(first, remaining, "The remaining model on the stack should be the first one pushed");
    }

    /**
     * Parameterized test that pushes N models and then pops them all,
     * asserting LIFO order and that the stack becomes empty.
     */
    @ParameterizedTest(name = "popModel with {0} models")
    @MethodSource("modelCountProvider")
    void popModel_parameterizedLifo(int modelCount) {
        // given: create and push the requested number of distinct mock models
        Model[] models = new Model[modelCount];
        for (int i = 0; i < modelCount; i++) {
            models[i] = mock(Model.class, "model" + i);
            mic.pushModel(models[i]);
        }
        // when & then: pop all models and verify reverse order
        for (int i = modelCount - 1; i >= 0; i--) {
            Model popped = mic.popModel();
            assertSame(models[i], popped, "popModel should return model" + i + " as part of LIFO order");
            assertEquals(i, mic.modelStack.size(), "Stack size should be " + i + " after popping " + (modelCount - i) + " models");
        }
        // finally, the stack must be empty
        assertTrue(mic.isModelStackEmpty(), "After popping all models, the model stack should be empty");
    }
}
