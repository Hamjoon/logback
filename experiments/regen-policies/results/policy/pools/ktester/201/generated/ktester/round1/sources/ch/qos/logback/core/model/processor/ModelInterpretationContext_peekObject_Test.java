package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_peekObject_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context // mocked Context – no real behaviour required
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for every test so that the internal stacks start empty.
        mic = new ModelInterpretationContext(mockContext);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSimplePushPeekCases() {
        String str = "first";
        Integer integer = 42;
        Object custom = new Object();
        return Stream.of(arguments(str, str), arguments(integer, integer), arguments(custom, custom));
    }

    @Test
    @DisplayName("peekObject() returns the top object without removing it")
    void peekObjectReturnsTopObject() {
        // GIVEN
        String first = "first";
        Integer second = 42;
        mic.pushObject(first);
        // second is now on top of the stack
        mic.pushObject(second);
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertSame(second, peeked, "peekObject should return the most recently pushed object");
        // The stack size must stay unchanged.
        assertEquals(2, mic.getObjectStack().size(), "peekObject must not pop the object");
    }

    @Test
    @DisplayName("peekObject() throws EmptyStackException when the stack is empty")
    void peekObjectOnEmptyStackThrows() {
        // GIVEN – the stack is empty (fresh MIC)
        // WHEN / THEN
        assertThrows(EmptyStackException.class, mic::peekObject, "peekObject should throw EmptyStackException if no objects have been pushed");
    }

    @Test
    @DisplayName("peekObject() reflects subsequent pushes")
    void peekObjectReflectsLatestPush() {
        // GIVEN
        String a = "A";
        String b = "B";
        mic.pushObject(a);
        assertSame(a, mic.peekObject(), "First peek should return 'A'");
        // WHEN
        mic.pushObject(b);
        // THEN
        assertSame(b, mic.peekObject(), "After pushing 'B', peek should return 'B'");
    }

    @Test
    @DisplayName("peekObject() returns the only pushed String")
    void peekObjectReturnsSingleString() {
        // GIVEN
        String first = "first";
        mic.pushObject(first);
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertSame(first, peeked);
        assertEquals(1, mic.getObjectStack().size(), "Stack size must remain 1 after peek");
    }

    @Test
    @DisplayName("peekObject() returns the only pushed Integer")
    void peekObjectReturnsSingleInteger() {
        // GIVEN
        Integer value = 42;
        mic.pushObject(value);
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertSame(value, peeked);
        assertEquals(1, mic.getObjectStack().size(), "Stack size must remain 1 after peek");
    }

    @Test
    @DisplayName("peekObject() returns the most recent of two pushes")
    void peekObjectReturnsTopOfTwo() {
        // GIVEN
        String bottom = "bottom";
        String top = "top";
        mic.pushObject(bottom);
        mic.pushObject(top);
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertSame(top, peeked);
        assertEquals(2, mic.getObjectStack().size(), "Stack size must stay unchanged after peek");
    }

    @Test
    @DisplayName("peekObject() reflects stack after a pop")
    void peekObjectAfterPop() {
        // GIVEN
        String first = "first";
        String second = "second";
        mic.pushObject(first);
        mic.pushObject(second);
        // remove the top element
        mic.popObject();
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertSame(first, peeked);
        assertEquals(1, mic.getObjectStack().size(), "Only the remaining element should stay in the stack");
    }

    @Test
    @DisplayName("peekObject() returns mutable reference (StringBuilder)")
    void peekObjectReturnsMutableReference() {
        // GIVEN
        StringBuilder sb = new StringBuilder("initial");
        mic.pushObject(sb);
        // WHEN
        StringBuilder returned = (StringBuilder) mic.peekObject();
        returned.append("-modified");
        // THEN
        // The object inside the stack must reflect the modification because the same reference is stored.
        StringBuilder insideStack = (StringBuilder) mic.getObjectStack().peek();
        assertEquals("initial-modified", insideStack.toString(), "Modification of the peeked mutable object must be visible inside the stack");
    }

    @Test
    @DisplayName("peekObject() returns null when null is pushed")
    void peekObjectReturnsNullReference() {
        // GIVEN
        mic.pushObject(null);
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertNull(peeked, "peekObject should return null when a null reference was pushed");
        assertEquals(1, mic.getObjectStack().size(), "Stack size must remain 1 after peeking a null reference");
    }

    @Test
    @DisplayName("peekObject() works with a large stack (100 elements)")
    void peekObjectLargeStack() {
        // GIVEN
        for (int i = 0; i < 100; i++) {
            mic.pushObject(i);
        }
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertEquals(99, peeked, "The last pushed integer (99) must be returned");
        assertEquals(100, mic.getObjectStack().size(), "Stack size must stay 100 after peek");
    }

    @Test
    @DisplayName("peekObject() returns same instance on consecutive calls")
    void peekObjectConsecutiveCallsSameInstance() {
        // GIVEN
        String repeated = "repeated";
        mic.pushObject(repeated);
        // WHEN
        Object firstPeek = mic.peekObject();
        Object secondPeek = mic.peekObject();
        // THEN
        assertSame(firstPeek, secondPeek, "Both peeks must return the same instance");
        assertEquals(1, mic.getObjectStack().size(), "Stack size must stay unchanged after multiple peeks");
    }

    @Test
    @DisplayName("peekObject() works with a Model instance")
    void peekObjectWithModelInstance() {
        // GIVEN
        Model mockModel = org.mockito.Mockito.mock(Model.class);
        mic.pushObject(mockModel);
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertSame(mockModel, peeked, "peekObject must return the same Model instance that was pushed");
        assertEquals(1, mic.getObjectStack().size(), "Stack size must remain unchanged after peek");
    }

    @Test
    @DisplayName("peekObject() returns mutable collection reference")
    void peekObjectMutableCollection() {
        // GIVEN
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        mic.pushObject(list);
        // WHEN
        @SuppressWarnings("unchecked")
        List<String> returned = (List<String>) mic.peekObject();
        // mutate the list through the peeked reference
        returned.add("c");
        // THEN
        List<String> insideStack = (List<String>) mic.getObjectStack().peek();
        assertEquals(Arrays.asList("a", "b", "c"), insideStack, "Mutating the peeked list must affect the list stored inside the stack");
    }

    @Test
    @DisplayName("peekObject() reflects new top after additional push")
    void peekObjectAfterAdditionalPush() {
        // GIVEN
        String oldTop = "oldTop";
        String newTop = "newTop";
        mic.pushObject(oldTop);
        assertSame(oldTop, mic.peekObject(), "Initial peek should return 'oldTop'");
        // WHEN
        mic.pushObject(newTop);
        // THEN
        assertSame(newTop, mic.peekObject(), "After pushing 'newTop', peekObject must return the new top element");
        assertEquals(2, mic.getObjectStack().size(), "Stack size must be 2 after the second push");
    }

    @Test
    @DisplayName("peekObject() throws NullPointerException when internal stack is null")
    void peekObjectWhenInternalStackIsNull() throws Exception {
        // GIVEN – use reflection to set the private field 'objectStack' to null
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, mic::peekObject, "If internal objectStack is null, peekObject should throw NullPointerException");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "{index} => pushed={0}, expected={1}")
    @MethodSource("provideSimplePushPeekCases")
    @DisplayName("peekObject() simple push‑peek scenarios")
    void peekObjectSimplePushPeek(Object pushed, Object expected) {
        // GIVEN
        mic.pushObject(pushed);
        // WHEN
        Object peeked = mic.peekObject();
        // THEN
        assertSame(expected, peeked, "peekObject must return the exact instance that was pushed");
        assertEquals(1, mic.getObjectStack().size(), "Stack size must remain 1 after peek");
    }
}
