package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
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
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_popObject_Test {

    @Mock
    Context // mocked dependency required by the constructor
    mockContext;

    // system under test
    ModelInterpretationContext mic;

    @FunctionalInterface
    interface TestScenario {

        void execute(ModelInterpretationContext mic) throws Exception;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test case
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the MIC does not hold external resources
        mic = null;
    }

    private static Stream<Arguments> provideBehaviorCases() {
        return Stream.of(// 1) Empty stack → throws – handled separately below (JUnit already has a test)
        // 2) Single push "first", pop → empty stack
        Arguments.of("Single push then pop (value = \"first\")", List.of("first"), "first", // stack should be empty after pop
        true, // no top element
        null, // size 0 after pop
        0), // 3) Two pushes, pop → returns second, first remains on top
        Arguments.of("Two pushes then pop (values = \"first\", \"second\")", List.of("first", "second"), "second", // stack not empty
        false, // remaining top
        "first", // size 1 after pop
        1), // 4) Three pushes, pop once → size decreased, not empty
        Arguments.of("Three pushes then single pop (values = 1, 2, 3)", List.of(1, 2, 3), 3, false, 2, // original size 3 → after pop 2
        2), // 5) Push null, pop → returns null, stack empty
        Arguments.of("Push null then pop", List.of((Object) null), null, true, null, 0));
    }

    private static Stream<Arguments> provideAdditionalScenarios() {
        return Stream.of(// 1) Pop after all elements removed → EmptyStackException
        Arguments.of("Pop after completely emptying the stack", (TestScenario) mic -> {
            mic.pushObject("a");
            mic.pushObject("b");
            mic.pushObject("c");
            mic.popObject();
            mic.popObject();
            mic.popObject();
            assertThrows(EmptyStackException.class, mic::popObject, "Calling popObject() on an empty stack should throw EmptyStackException");
        }), // 2) Integer wrapper handling
        Arguments.of("Integer wrapper value 42", (TestScenario) mic -> {
            Integer value = 42;
            mic.pushObject(value);
            Object popped = mic.popObject();
            assertEquals(value, popped, "popObject should return the Integer 42");
        }), // 3) Mutable StringBuilder – reference equality
        Arguments.of("StringBuilder instance is returned unchanged", (TestScenario) mic -> {
            StringBuilder sb = new StringBuilder("test");
            mic.pushObject(sb);
            Object popped = mic.popObject();
            assertSame(sb, popped, "popObject must return the same StringBuilder instance");
            assertEquals("test", ((StringBuilder) popped).toString(), "Content of the returned StringBuilder must be \"test\"");
        }), // 4) Collection instance – List<String>
        Arguments.of("List<String> instance is returned unchanged", (TestScenario) mic -> {
            List<String> list = new ArrayList<>(Arrays.asList("alpha", "beta"));
            mic.pushObject(list);
            Object popped = mic.popObject();
            assertSame(list, popped, "popObject must return the exact List instance");
        }), // 5) LIFO with mixed null and non‑null entries
        Arguments.of("Mixed null / non‑null LIFO sequence", (TestScenario) mic -> {
            mic.pushObject("a");
            mic.pushObject(null);
            mic.pushObject("b");
            assertEquals("b", mic.popObject(), "First pop should return \"b\"");
            assertNull(mic.popObject(), "Second pop should return null");
            assertEquals("a", mic.popObject(), "Third pop should return \"a\"");
        }), // 6) modelStack remains unchanged after popObject
        Arguments.of("popObject does not affect modelStack size", (TestScenario) mic -> {
            Field modelStackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
            modelStackField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Stack<Model> modelStack = (Stack<Model>) modelStackField.get(mic);
            int sizeBefore = modelStack.size();
            mic.pushObject("someObject");
            mic.popObject();
            int sizeAfter = modelStack.size();
            assertEquals(sizeBefore, sizeAfter, "modelStack size must stay unchanged after popObject()");
        }));
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(// Manipulate internal objectStack to be null → NullPointerException
        Arguments.of("NullPointerException when internal objectStack is null", (TestScenario) mic -> {
            Field objectStackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
            objectStackField.setAccessible(true);
            objectStackField.set(mic, null);
            assertThrows(NullPointerException.class, mic::popObject, "Calling popObject() when objectStack is null should throw NullPointerException");
        }));
    }

    @Test
    @DisplayName("popObject returns the last pushed object and removes it from the stack")
    void popObjectReturnsAndRemovesTopElement() {
        // given
        String first = "first";
        String second = "second";
        mic.pushObject(first);
        mic.pushObject(second);
        // when
        Object popped = mic.popObject();
        // then
        assertEquals(second, popped, "popObject should return the most recently pushed object");
        assertFalse(mic.isObjectStackEmpty(), "stack should still contain the first element");
        assertEquals(first, mic.peekObject(), "the remaining top of the stack should be the first element");
    }

    @Test
    @DisplayName("popObject on an empty stack throws EmptyStackException")
    void popObjectOnEmptyStackThrows() {
        // given: a fresh MIC with an empty object stack
        // when / then
        assertThrows(EmptyStackException.class, () -> mic.popObject(), "popObject should throw EmptyStackException when the stack is empty");
    }

    @Test
    @DisplayName("popObject after a single push leaves the stack empty")
    void popObjectLeavesStackEmptyAfterSinglePush() {
        // given
        Integer value = 42;
        mic.pushObject(value);
        // when
        Object popped = mic.popObject();
        // then
        assertEquals(value, popped, "popObject should return the pushed value");
        assertTrue(mic.isObjectStackEmpty(), "object stack should be empty after popping the only element");
    }

    /**
     * Parameterized test that exercises the basic contract of {@code popObject()}:
     * <ul>
     *   <li>throws {@link EmptyStackException} when the stack is empty</li>
     *   <li>returns the pushed value and updates the stack correctly</li>
     *   <li>handles {@code null} values</li>
     *   <li>maintains correct size information after a pop</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBehaviorCases")
    void popObjectBehaviorTests(String description, List<Object> pushes, Object expectedReturn, Boolean expectEmptyAfter, Object expectedTopAfter, Integer expectedSizeAfter) {
        // push the supplied objects in order
        for (Object o : pushes) {
            mic.pushObject(o);
        }
        // perform the pop operation
        Object actual = mic.popObject();
        // verify the returned value
        if (expectedReturn == null) {
            assertNull(actual, description + " – returned value should be null");
        } else {
            assertEquals(expectedReturn, actual, description + " – returned value");
        }
        // verify stack emptiness flag (if supplied)
        if (expectEmptyAfter != null) {
            assertEquals(expectEmptyAfter, mic.isObjectStackEmpty(), description + " – isObjectStackEmpty()");
        }
        // verify the new top element (if supplied)
        if (expectedTopAfter != null) {
            assertEquals(expectedTopAfter, mic.peekObject(), description + " – new top element after pop");
        }
        // verify size after pop (if supplied)
        if (expectedSizeAfter != null) {
            assertEquals(expectedSizeAfter.intValue(), mic.getObjectStack().size(), description + " – stack size after pop");
        }
    }

    /**
     * Executes a collection of more elaborate scenarios for {@code popObject()}.
     * Scenarios cover:
     * <ul>
     *   <li>pop after the stack has been emptied completely</li>
     *   <li>handling of primitive wrapper types</li>
     *   <li>reference equality for mutable objects</li>
     *   <li>returning collection instances unchanged</li>
     *   <li>LIFO order with mixed null / non‑null entries</li>
     *   <li>ensuring the modelStack is not affected</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAdditionalScenarios")
    void popObjectAdditionalScenarios(String description, TestScenario scenario) throws Exception {
        // each scenario receives a fresh MIC (setupBeforeEach) and performs its own assertions
        scenario.execute(mic);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideExceptionScenarios")
    void popObjectExceptionScenarios(String description, TestScenario scenario) throws Exception {
        scenario.execute(mic);
    }
}