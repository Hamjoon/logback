package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Stack;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_popModel_Test {

    @Mock
    Context // mocked Logback Context
    mockContext;

    @Mock
    Model // a dummy Model instance
    mockModel;

    // the class under test
    ModelInterpretationContext mic;

    @Mock
    Model // first dummy Model instance
    mockModel1;

    @Mock
    Model // second dummy Model instance
    mockModel2;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test case.
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    @DisplayName("popModel() returns the top Model and removes it from the stack")
    void popModel_returnsAndRemovesTopModel() {
        // given: a model is pushed onto the MIC's model stack
        mic.pushModel(mockModel1);
        assertFalse(mic.isModelStackEmpty(), "Precondition: model stack should contain the pushed model");
        // when: popModel() is invoked
        Model popped = mic.popModel();
        // then: the returned model is the same instance that was pushed
        assertSame(mockModel1, popped, "popModel should return the model that was on top of the stack");
        // and: the model stack is now empty
        assertTrue(mic.isModelStackEmpty(), "After popping, the model stack should be empty");
    }

    @Test
    @DisplayName("popModel() throws EmptyStackException when the model stack is empty")
    void popModel_throwsWhenStackEmpty() {
        // given: the model stack is empty (default state after construction)
        // when/then: invoking popModel() should propagate the EmptyStackException
        assertThrows(EmptyStackException.class, () -> mic.popModel(), "popModel should throw EmptyStackException when the model stack is empty");
    }

    @Test
    @DisplayName("popModel() respects LIFO order when multiple models are pushed")
    void popModel_respectsLifoOrder() {
        // given: two different models are pushed onto the stack
        mic.pushModel(mockModel1);
        // this becomes the top element
        mic.pushModel(mockModel2);
        // when: popModel() is called once
        Model firstPop = mic.popModel();
        // then: the returned model is the most recently pushed one (mockModel2)
        assertSame(mockModel2, firstPop, "popModel should return the last model pushed (LIFO behavior)");
        // and: the stack is not empty – the first model is still present
        assertFalse(mic.isModelStackEmpty(), "Stack should still contain the first model after one pop");
        // when: popModel() is called a second time
        Model secondPop = mic.popModel();
        // then: the second pop returns the first model (mockModel1)
        assertSame(mockModel1, secondPop, "Second popModel should return the remaining model in the stack");
        // and: the stack is empty again
        assertTrue(mic.isModelStackEmpty(), "Stack should be empty after popping all models");
    }

    @Test
    @DisplayName("popModel() throws NullPointerException if internal modelStack is null")
    void popModel_throwsWhenInternalStackNull() throws Exception {
        // given: force the private field modelStack to be null via reflection
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // when/then: calling popModel() should result in NPE because it tries to invoke pop()
        assertThrows(NullPointerException.class, () -> mic.popModel(), "popModel should throw NullPointerException when internal modelStack is null");
    }
}
