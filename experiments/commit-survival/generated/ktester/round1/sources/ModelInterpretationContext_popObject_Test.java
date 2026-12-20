package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_popObject_Test {

    /**
     * Mocked Logback context – the {@link ModelInterpretationContext} only stores the reference.
     */
    @Mock
    Context mockContext;

    /**
     * Instance under test.
     */
    ModelInterpretationContext mic;

    /**
     * Sample object used for push/pop verification.
     */
    private static final String SAMPLE_OBJECT = "sample-object";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test case.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        mic = null;
    }

    @Test
    @DisplayName("popObject() returns the last pushed object and removes it from the stack")
    void popObject_returnsPushedObject_andRemovesItFromStack() {
        // Given: an object has been pushed onto the MIC's object stack.
        mic.pushObject(SAMPLE_OBJECT);
        assertFalse(mic.isObjectStackEmpty(), "Pre‑condition: stack should contain the pushed object");
        // When: popObject() is invoked.
        Object popped = mic.popObject();
        // Then: the returned object is the one that was pushed.
        assertEquals(SAMPLE_OBJECT, popped, "popObject() should return the most recently pushed object");
        // And: the internal stack is now empty.
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after popping the only element");
    }

    @Test
    @DisplayName("popObject() throws EmptyStackException when the stack is empty")
    void popObject_throwsEmptyStackException_whenStackIsEmpty() {
        // Given: the object stack is empty (default state after construction).
        assertTrue(mic.isObjectStackEmpty(), "Pre‑condition: stack must be empty");
        // When / Then: invoking popObject() results in EmptyStackException.
        assertThrows(EmptyStackException.class, mic::popObject, "popObject() should throw EmptyStackException when called on an empty stack");
    }

    @Test
    @DisplayName("popObject() follows LIFO order with multiple pushes")
    void popObject_followsLifoOrder_withMultiplePushes() {
        // Given: several objects are pushed onto the stack.
        String first = "first";
        String second = "second";
        String third = "third";
        mic.pushObject(first);
        mic.pushObject(second);
        mic.pushObject(third);
        // When: we pop three times.
        // should be "third"
        Object pop1 = mic.popObject();
        // should be "second"
        Object pop2 = mic.popObject();
        // should be "first"
        Object pop3 = mic.popObject();
        // Then: verify LIFO ordering.
        assertEquals(third, pop1, "First pop should return the last pushed object");
        assertEquals(second, pop2, "Second pop should return the second‑last pushed object");
        assertEquals(first, pop3, "Third pop should return the first pushed object");
        // Stack should be empty now.
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after all elements are popped");
    }

    @Test
    @DisplayName("popObject() returns null when a null reference was pushed")
    void popObject_returnsNull_whenNullPushed() {
        // Push a null reference.
        mic.pushObject(null);
        assertFalse(mic.isObjectStackEmpty(), "Stack should contain the null element");
        // Pop and verify that null is returned without exception.
        Object result = mic.popObject();
        assertNull(result, "popObject() should return null when null was pushed");
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after popping the null element");
    }

    @Test
    @DisplayName("popObject() returns the same instance that was pushed (reference equality)")
    void popObject_returnsSameInstance() {
        // Create a distinct object.
        Object customObj = new Object();
        mic.pushObject(customObj);
        Object popped = mic.popObject();
        // Verify that the exact same instance is returned.
        assertSame(customObj, popped, "Returned object must be the same instance that was pushed");
    }

    @Test
    @DisplayName("popObject() leaves stack non‑empty after a single pop when two items were pushed")
    void popObject_stackStateAfterPartialPop() {
        Object first = new Object();
        Object second = new Object();
        mic.pushObject(first);
        mic.pushObject(second);
        // Pop once – should remove 'second' only.
        Object popped = mic.popObject();
        assertSame(second, popped, "First pop should return the last pushed object");
        // Stack must still contain one element.
        assertFalse(mic.isObjectStackEmpty(), "Stack should NOT be empty after one pop of two elements");
        // Pop the remaining element.
        Object poppedSecond = mic.popObject();
        assertSame(first, poppedSecond, "Second pop should return the remaining object");
        // Now the stack must be empty.
        assertTrue(mic.isObjectStackEmpty(), "Stack should be empty after popping all elements");
    }

    @Test
    @DisplayName("popObject() throws NullPointerException when internal objectStack is null")
    void popObject_throwsNPE_whenObjectStackIsNull() throws Exception {
        // Use reflection to set the private field 'objectStack' to null.
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // Expect a NullPointerException when popObject() is invoked.
        assertThrows(NullPointerException.class, mic::popObject, "popObject() should throw NullPointerException when internal objectStack is null");
    }

    @Test
    @DisplayName("popObject() throws EmptyStackException after underflow (pop twice on single element)")
    void popObject_multipleUnderflow() {
        // Push a single element.
        mic.pushObject("only-element");
        // First pop succeeds.
        Object firstPop = mic.popObject();
        assertEquals("only-element", firstPop, "First pop should return the pushed element");
        // Second pop should fail with EmptyStackException.
        assertThrows(EmptyStackException.class, mic::popObject, "Second pop on an empty stack should throw EmptyStackException");
    }

    @Test
    @DisplayName("popObject() returns the last pushed element when mixing types (Integer then String)")
    void popObject_mixedTypesLifo() {
        Integer intValue = 42;
        String strValue = "last";
        mic.pushObject(intValue);
        mic.pushObject(strValue);
        Object popped = mic.popObject();
        assertEquals(strValue, popped, "popObject() must return the last pushed String 'last'");
    }
}
