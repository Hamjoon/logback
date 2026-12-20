package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EmptyStackException;
import java.util.Stack;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_peekObject_Test {

    /**
     * The class under test.
     */
    private ModelInterpretationContext mic;

    /**
     * A mock {@link Context} required by the constructor of {@link ModelInterpretationContext}.
     */
    @Mock
    private Context mockContext;

    /**
     * Sample objects that will be pushed onto the internal stack.
     */
    private final String firstObject = "first";

    private final Integer secondObject = 42;

    /**
     * Simple POJO used for the mixed‑type test.
     */
    private static class CustomPojo {

        private final String value;

        CustomPojo(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomPojo{" + "value='" + value + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC in long test suites.
        mic = null;
    }

    @Test
    void peekObject_returnsTopElement_withoutRemovingIt() {
        // given – push two distinct objects onto the internal stack
        mic.pushObject(firstObject);
        mic.pushObject(secondObject);
        // when – peek the top element
        Object peeked = mic.peekObject();
        // then – the returned object is the last one pushed
        assertSame(secondObject, peeked, "peekObject should return the most recently pushed object");
        // and – the stack size is unchanged (still 2)
        Stack<Object> stack = mic.getObjectStack();
        assertEquals(2, stack.size(), "peekObject must not remove the element from the stack");
        assertSame(secondObject, stack.peek(), "the element on the stack should still be the last pushed one");
    }

    @Test
    void peekObject_onEmptyStack_throwsEmptyStackException() {
        // given – a fresh ModelInterpretationContext whose stack is empty
        // when / then – calling peekObject should throw EmptyStackException
        assertThrows(EmptyStackException.class, () -> mic.peekObject(), "peekObject on an empty stack must throw EmptyStackException");
    }

    @Test
    void peekObject_nullHandling_returnsNullWithoutException() {
        // given – push a null reference onto the stack
        mic.pushObject(null);
        // when – peek the top element
        Object peeked = mic.peekObject();
        // then – null is returned and the stack size stays 1
        assertNull(peeked, "peekObject should return null when the top element is null");
        assertEquals(1, mic.getObjectStack().size(), "Stack size must remain unchanged");
    }

    @Test
    void peekObject_multiplePeeks_returnSameObjectEachTime() {
        // given – push two distinct objects
        mic.pushObject(firstObject);
        mic.pushObject(secondObject);
        // when – peek twice
        Object firstPeek = mic.peekObject();
        Object secondPeek = mic.peekObject();
        // then – both peeks return the same instance and stack size is unchanged
        assertSame(secondObject, firstPeek, "First peek should return the top element");
        assertSame(secondObject, secondPeek, "Second peek should return the same top element");
        assertEquals(2, mic.getObjectStack().size(), "Stack size must stay constant after multiple peeks");
    }

    @Test
    void peekObject_afterPop_returnsNewTopElement() {
        // given – push three integers
        mic.pushObject(1);
        mic.pushObject(2);
        mic.pushObject(3);
        // when – pop once, then peek
        // should be 3
        Object popped = mic.popObject();
        assertEquals(3, popped);
        Object peeked = mic.peekObject();
        // then – peek returns the new top (2) and stack size is 2
        assertEquals(2, peeked);
        assertEquals(2, mic.getObjectStack().size(), "Stack should contain two elements after pop and peek");
    }

    @Test
    void peekObject_complexObject_returnsSameMutableInstance() {
        // given – a mutable collection
        List<Integer> mutableList = new ArrayList<>();
        mutableList.add(1);
        mutableList.add(2);
        mutableList.add(3);
        mic.pushObject(mutableList);
        // when – peek
        Object peeked = mic.peekObject();
        // then – the same instance is returned and stack size unchanged
        assertSame(mutableList, peeked, "peekObject must return the exact same collection instance");
        assertEquals(1, mic.getObjectStack().size(), "Stack size should remain 1");
    }

    @Test
    void peekObject_sameReference_stringBuilder() {
        // given – a mutable StringBuilder
        StringBuilder sb = new StringBuilder("mutable");
        mic.pushObject(sb);
        // when – peek
        Object peeked = mic.peekObject();
        // then – identity equality holds
        assertSame(sb, peeked, "peekObject must not create a copy of the pushed object");
        assertEquals(1, mic.getObjectStack().size(), "Stack size must remain unchanged");
    }

    @Test
    void peekObject_mixedTypes_peekAndPopSequence() {
        // given – different typed objects
        Boolean bool = Boolean.TRUE;
        Double dbl = 3.14;
        CustomPojo pojo = new CustomPojo("test");
        mic.pushObject(bool);
        mic.pushObject(dbl);
        mic.pushObject(pojo);
        // when – first peek (should be POJO)
        Object firstPeek = mic.peekObject();
        // then – POJO is on top
        assertSame(pojo, firstPeek, "First peek should return the last pushed custom POJO");
        // when – pop the POJO and peek again
        Object popped = mic.popObject();
        assertSame(pojo, popped, "popObject should return the POJO");
        Object secondPeek = mic.peekObject();
        // then – Double is now on top
        assertSame(dbl, secondPeek, "After popping POJO, peek should return the Double");
        assertEquals(2, mic.getObjectStack().size(), "Stack size should be 2 after pop");
    }

    @Test
    void peekObject_nullObjectStack_throwsNullPointerException() throws Exception {
        // given – forcibly set the internal objectStack to null via reflection
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // when / then – peekObject should throw NPE because it tries to call peek() on null
        assertThrows(NullPointerException.class, () -> mic.peekObject(), "peekObject must throw NullPointerException when internal objectStack is null");
    }
}
