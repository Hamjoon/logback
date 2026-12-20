package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getObject_Test {

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Use a simple Context implementation provided by Logback (ContextBase).
        Context context = new ContextBase();
        mic = new ModelInterpretationContext(context);
        // Populate the object stack with known values for the non‑parameterised tests.
        mic.pushObject("first");
        mic.pushObject(42);
    }

    @AfterEach
    void teardownAfterEach() {
        mic = null;
    }

    static Stream<Arguments> provideRetrievingObjects() {
        // case 0: index 0 → "firstObject"
        List<Object> case0 = Arrays.asList("firstObject", "secondObject");
        // case 1: index 1 → "secondObject"
        List<Object> case1 = Arrays.asList("firstObject", "secondObject");
        // case 2: null element at index 0
        List<Object> case2 = Collections.singletonList(null);
        // case 3: after pop scenario
        List<Object> case3 = new ArrayList<>();
        case3.add("initial");
        // simulate pop then push "afterPop"
        // We'll handle the pop inside the test method because the provider cannot
        // invoke methods on the test instance.
        // We'll indicate this special case with a sentinel value.
        // sentinel
        case3.add("POP_THEN_PUSH_AFTERPOP");
        return Stream.of(Arguments.of(0, "firstObject", "Push two distinct objects and retrieve index 0 (first object)", case0), Arguments.of(1, "secondObject", "Push two distinct objects and retrieve index 1 (second object)", case1), Arguments.of(0, null, "Push a null reference and retrieve it – should return null", case2), Arguments.of(0, "afterPop", "Push an object, pop it, then push a new one and retrieve index 0", case3));
    }

    /**
     * Clears the internal object stack and pushes the supplied elements in order.
     *
     * @param elements elements to push onto the stack
     */
    private void resetStack(Object... elements) {
        mic.getObjectStack().clear();
        for (Object e : elements) {
            mic.pushObject(e);
        }
    }

    @Test
    void getObject_returnsCorrectElement_forValidIndices() {
        assertEquals("first", mic.getObject(0), "Object at index 0 should be the first pushed value");
        assertEquals(42, mic.getObject(1), "Object at index 1 should be the second pushed value");
    }

    @Test
    void getObject_throwsIndexOutOfBoundsException_forInvalidPositiveIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(2), "Requesting an index beyond the stack size should throw IndexOutOfBoundsException");
    }

    @Test
    void getObject_throwsIndexOutOfBoundsException_forNegativeIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(-1), "Requesting a negative index should throw IndexOutOfBoundsException");
    }

    /**
     * Group: Retrieving objects from ModelInterpretationContext.objectStack
     */
//     @ParameterizedTest(name = "[{index}] index={0} → expected={1}")
//     @MethodSource("provideRetrievingObjects")
//     void getObject_retrievesCorrectElement(int index, Object expected, String description) {
//         // Prepare the stack according to the scenario supplied by the provider.
//         mic.getObjectStack().clear();
//         // Special handling for the "pop then push" sentinel.
//         if (stackSetup.size() == 2 && "POP_THEN_PUSH_AFTERPOP".equals(stackSetup.get(1))) {
//             // Push the initial element, pop it, then push the new element.
//             // "initial"
//             mic.pushObject(stackSetup.get(0));
//             // remove it
//             mic.popObject();
//             // new element
//             mic.pushObject("afterPop");
//         } else {
//             // Normal case: push each element in order.
//             for (Object o : stackSetup) {
//                 mic.pushObject(o);
//             }
//         }
//         // Act
//         Object actual = mic.getObject(index);
//         // Assert
//         assertEquals(expected, actual, description);
//     }

    /**
     * Group: Boundary index handling beyond stack size
     */
    @ParameterizedTest(name = "[{index}] index={0} → expect IndexOutOfBoundsException")
    @ValueSource(ints = { 2, 3, 100, Integer.MAX_VALUE, -1, Integer.MIN_VALUE })
    void getObject_throwsIndexOutOfBounds_forInvalidIndices(int index) {
        // The stack has exactly two elements from @BeforeEach.
        assertThrows(IndexOutOfBoundsException.class, () -> mic.getObject(index), "Index " + index + " should trigger IndexOutOfBoundsException");
    }

    /**
     * Group: Retrieving the top element using size‑1 index
     */
    @Test
    void getObject_topElement_usingSizeMinusOne() {
        mic.getObjectStack().clear();
        mic.pushObject("firstObject");
        mic.pushObject("secondObject");
        // size == 3, top element at index 2
        mic.pushObject("thirdObject");
        assertEquals("thirdObject", mic.getObject(2), "Index 2 (size‑1) should return the top element");
        assertEquals("firstObject", mic.getObject(0), "Index 0 should still return the bottom element");
    }

    /**
     * Group: Large stack with middle index retrieval
     */
    @Test
    void getObject_middleAndLastElement_inLargeStack() {
        mic.getObjectStack().clear();
        for (int i = 0; i < 100; i++) {
            mic.pushObject("object" + i);
        }
        assertEquals("object49", mic.getObject(49), "Middle element (index 49) should be 'object49'");
        assertEquals("object99", mic.getObject(99), "Last element (index 99) should be 'object99'");
    }

    /**
     * Group: Stack integrity after getObject call
     */
    @Test
    void getObject_doesNotModifyStackSize() {
        int originalSize = mic.getObjectStack().size();
        mic.getObject(1);
        assertEquals(originalSize, mic.getObjectStack().size(), "Calling getObject must not change the stack size");
    }

    @Test
    void getObject_doesNotAlterTopReference() {
        mic.getObjectStack().clear();
        mic.pushObject("unchangedObject");
        Object retrieved = mic.getObject(0);
        assertSame("unchangedObject", retrieved, "Returned reference should be the same as the stored one");
        assertSame("unchangedObject", mic.peekObject(), "After getObject the top of the stack must still be the same reference");
    }

    /**
     * Group: Duplicate references and null mixed positions
     */
    @Test
    void getObject_duplicateReferences() {
        mic.getObjectStack().clear();
        String duplicate = "duplicate";
        mic.pushObject(duplicate);
        // same reference twice
        mic.pushObject(duplicate);
        Object first = mic.getObject(0);
        Object second = mic.getObject(1);
        assertSame(duplicate, first, "Index 0 should return the first occurrence of the duplicate reference");
        assertSame(duplicate, second, "Index 1 should return the second occurrence (same reference)");
    }

    @Test
    void getObject_nullMixedPosition() {
        mic.getObjectStack().clear();
        mic.pushObject("nonNull");
        mic.pushObject(null);
        Object second = mic.getObject(1);
        assertNull(second, "Index 1 should return null when a null reference was pushed");
    }
}