package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_pushObject_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test case
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Helper to obtain the private {@code objectStack} field via reflection.
     */
    private static Stack<Object> getObjectStackViaReflection(ModelInterpretationContext mic) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("objectStack");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) f.get(mic);
        return stack;
    }

    /**
     * Sets the internal {@code objectStack} field to {@code null} using reflection.
     */
    private static void nullifyObjectStack(ModelInterpretationContext mic) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("objectStack");
        f.setAccessible(true);
        f.set(mic, null);
    }

    static Stream<Arguments> pushObjectProvider() {
        return Stream.of(// case 1 – push null onto empty stack
        Arguments.of(List.of((Object) null), 1, null, "Push a null reference onto an initially empty stack; verify that the stack contains a single null element."), // case 2 – push a regular String
        Arguments.of(List.of("testString"), 1, "testString", "Push a regular String object onto an empty ModelInterpretationContext; ensure the object is on top of the stack."), // case 3 – push second object (Integer) after previous push
        Arguments.of(List.of("first", 42), 2, 42, "Push a second object after a previous push; verify LIFO order and that the stack size increments correctly."), // case 4 – push generic Object after three pushes
        Arguments.of(List.of("first", 42, new Object()), 3, null, "Push a generic Object instance to confirm that any Object type is accepted."), // case 5 – internal stack is null, expect NPE
        Arguments.of(List.of("any"), -1, NullPointerException.class, "Force objectStack to null via reflection before calling pushObject; verify that the method throws NullPointerException when the internal stack is not initialized."));
    }

    static Stream<Arguments> multiplePushesProvider() {
        return Stream.of(// three pushes, no pop
        Arguments.of(List.of("first", "second", "third"), false, List.of("third", 3), "Push three distinct String objects sequentially and verify that the last pushed element is on top and the stack size reflects all pushes."), // three pushes then pop
        Arguments.of(List.of("first", "second", "third"), true, List.of("second", 2), "After pushing three elements, pop the top element and verify LIFO behavior and updated stack size."));
    }

    @Test
    void pushObject_nonNullObject_isPushedOntoStack() {
        // given: a fresh MIC with an empty object stack
        assertTrue(mic.isObjectStackEmpty(), "Object stack should be empty before push");
        Object payload = new Object();
        // when: pushObject is invoked
        mic.pushObject(payload);
        // then: the stack contains exactly the pushed object
        assertFalse(mic.isObjectStackEmpty(), "Object stack should not be empty after push");
        assertEquals(1, mic.getObjectStack().size(), "Stack size should be 1 after a single push");
        assertSame(payload, mic.peekObject(), "Top of the stack should be the pushed object");
    }

    @Test
    void pushObject_nullObject_isPushedOntoStack() {
        // given: an empty stack
        assertTrue(mic.isObjectStackEmpty(), "Object stack should be empty before push");
        // when: pushObject is called with null
        mic.pushObject(null);
        // then: null is stored on the stack
        assertFalse(mic.isObjectStackEmpty(), "Object stack should not be empty after pushing null");
        assertEquals(1, mic.getObjectStack().size(), "Stack size should be 1 after pushing null");
        assertNull(mic.peekObject(), "Top of the stack should be null");
    }

    @Test
    void pushObject_multipleCalls_preservesOrder() {
        // given: two distinct objects
        Object first = "first";
        Object second = 42;
        // when: push both objects sequentially
        mic.pushObject(first);
        mic.pushObject(second);
        // then: stack size is 2 and order is LIFO
        assertEquals(2, mic.getObjectStack().size(), "Stack should contain two elements");
        assertSame(second, mic.peekObject(), "Top should be the most recently pushed object");
        // pop to verify underlying order without modifying the class under test
        Object popped = mic.popObject();
        assertSame(second, popped, "Popped object should be the second one pushed");
        assertSame(first, mic.peekObject(), "After popping, the next object should be the first one");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("pushObjectProvider")
    void pushObject_variousScenarios(List<Object> pushes, int expectedSize, Object expectedTop, String description) throws Exception {
        // For the special NPE case we nullify the stack before the first push
        if (expectedSize == -1) {
            nullifyObjectStack(mic);
            assertThrows(NullPointerException.class, () -> mic.pushObject(pushes.get(0)), "pushObject should throw NPE when internal stack is null");
            return;
        }
        // Normal pushes
        for (Object o : pushes) {
            mic.pushObject(o);
        }
        assertEquals(expectedSize, mic.getObjectStack().size(), "Stack size should match expected after pushes");
        assertSame(expectedTop, mic.peekObject(), "Top of the stack should be the expected object");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("multiplePushesProvider")
    void pushObject_multiplePushesOrder(List<String> values, boolean popAfterPush, List<Object> expected, String description) {
        values.forEach(mic::pushObject);
        if (popAfterPush) {
            Object popped = mic.popObject();
            assertEquals(values.get(values.size() - 1), popped, "Popped object should be the last pushed");
        }
        Object expectedTop = expected.get(0);
        int expectedSize = (int) expected.get(1);
        assertEquals(expectedSize, mic.getObjectStack().size(), "Stack size should be " + expectedSize);
        assertEquals(expectedTop, mic.peekObject(), "Top of the stack should be " + expectedTop);
    }

    @Test
    void pushObject_pushAfterPop_scenarioOne() {
        // Push A, B
        mic.pushObject("A");
        mic.pushObject("B");
        // Pop B
        assertEquals("B", mic.popObject(), "First pop should return B");
        // Push C
        mic.pushObject("C");
        // Verify final state
        assertEquals(2, mic.getObjectStack().size(), "Stack size should be 2 after push‑pop‑push");
        assertEquals("C", mic.peekObject(), "Top should be C");
        // Pop C then A to ensure order
        assertEquals("C", mic.popObject(), "Second pop should return C");
        assertEquals("A", mic.popObject(), "Third pop should return A");
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after popping all elements");
    }

    @Test
    void pushObject_pushAfterPop_scenarioTwo() {
        // Push A, B
        mic.pushObject("A");
        mic.pushObject("B");
        // Pop B
        assertEquals("B", mic.popObject(), "First pop should return B");
        // Push C
        mic.pushObject("C");
        // Pop C
        assertEquals("C", mic.popObject(), "Second pop should return C");
        // Pop A
        assertEquals("A", mic.popObject(), "Third pop should return A");
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after all pops");
    }

    @Test
    void pushObject_variousTypes_acceptsDifferentObjects() {
        int[] intArray = new int[] { 1, 2, 3 };
        List<String> list = Arrays.asList("x", "y");
        Map<String, String> map = Collections.singletonMap("key", "value");
        mic.pushObject(intArray);
        mic.pushObject(list);
        mic.pushObject(map);
        assertEquals(3, mic.getObjectStack().size(), "Stack should contain three elements");
        assertSame(map, mic.peekObject(), "Top of the stack should be the Map instance");
        // Verify the underlying elements without altering the stack
        Object second = mic.getObjectStack().get(1);
        assertSame(list, second, "Second element should be the List");
        Object first = mic.getObjectStack().get(0);
        assertArrayEquals(intArray, (int[]) first, "First element should be the int array");
    }

    @Test
    void pushObject_sameInstanceTwice_storesBothEntries() {
        Object obj = new Object();
        mic.pushObject(obj);
        mic.pushObject(obj);
        assertEquals(2, mic.getObjectStack().size(), "Stack size should be 2 after pushing same instance twice");
        assertSame(obj, mic.peekObject(), "Top of the stack should be the same instance");
        // Pop twice and verify both are the same reference
        assertSame(obj, mic.popObject(), "First pop should return the object");
        assertSame(obj, mic.popObject(), "Second pop should also return the same object");
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after both pops");
    }

    @Test
    void pushObject_nullObjectWhenStackNotEmpty_allowsNull() {
        mic.pushObject("initial");
        mic.pushObject(null);
        assertEquals(2, mic.getObjectStack().size(), "Stack size should be 2 after pushing null onto non‑empty stack");
        assertNull(mic.peekObject(), "Top of the stack should be null");
        // Pop null then the initial value to ensure order
        assertNull(mic.popObject(), "First pop should return null");
        assertEquals("initial", mic.popObject(), "Second pop should return the initial element");
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after popping both elements");
    }

    @Test
    void pushObject_internalStackNull_throwsNPE_viaReflection() throws Exception {
        // Force the private stack to null
        nullifyObjectStack(mic);
        // The method should now throw NPE
        assertThrows(NullPointerException.class, () -> mic.pushObject("any"), "pushObject must throw NullPointerException when internal stack is null");
    }
}