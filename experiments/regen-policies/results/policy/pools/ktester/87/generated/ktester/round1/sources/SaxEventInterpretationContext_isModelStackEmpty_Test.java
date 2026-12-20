package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Stack;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_isModelStackEmpty_Test {

    /**
     * The class under test.
     */
    private SaxEventInterpretationContext interpretationContext;

    /**
     * Dependencies that are injected into the constructor.
     */
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * A dummy model used to populate the internal stack.
     */
    @Mock
    private Model mockModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test case.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    @DisplayName("isModelStackEmpty() returns true when the model stack is empty")
    void testIsModelStackEmptyWhenEmpty() {
        // Given: a newly created SaxEventInterpretationContext (its stack is empty by construction)
        // When
        boolean result = interpretationContext.isModelStackEmpty();
        // Then
        assertTrue(result, "The model stack should be reported as empty");
    }

    @Test
    @DisplayName("isModelStackEmpty() returns false when the model stack contains at least one model")
    void testIsModelStackEmptyWhenNotEmpty() {
        // Given: push a model onto the stack so that it is no longer empty
        interpretationContext.pushModel(mockModel);
        // When
        boolean result = interpretationContext.isModelStackEmpty();
        // Then
        assertFalse(result, "The model stack should be reported as not empty after pushing a model");
    }

    @Test
    @DisplayName("isModelStackEmpty() throws NullPointerException when internal modelStack is null")
    void testIsModelStackEmptyWhenStackIsNull() throws Exception {
        // Given: force the private field 'modelStack' to be null via reflection
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, null);
        // When / Then: invoking the method should raise NPE
        assertThrows(NullPointerException.class, () -> interpretationContext.isModelStackEmpty(), "Calling isModelStackEmpty() with a null stack should throw NullPointerException");
    }

    @Test
    @DisplayName("isModelStackEmpty() propagates exception thrown by Stack.isEmpty()")
    void testIsModelStackEmptyWhenStackThrowsException() throws Exception {
        // Given: replace the internal stack with a custom implementation that throws
        // IllegalStateException from isEmpty()
        Stack<Model> explodingStack = new Stack<Model>() {

            @Override
            public boolean isEmpty() {
                throw new IllegalStateException("Explosive isEmpty()");
            }
        };
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(interpretationContext, explodingStack);
        // When / Then: the IllegalStateException should be propagated unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> interpretationContext.isModelStackEmpty(), "The IllegalStateException from Stack.isEmpty() should propagate");
        assertEquals("Explosive isEmpty()", thrown.getMessage());
    }
}
