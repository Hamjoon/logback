package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_popObject_Test {

    private ModelInterpretationContext mic;

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Use the concrete ContextBase implementation provided by Logback
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy
        mic = null;
        context = null;
    }

    @Test
    void popObjectReturnsPushedObject_andEmptiesStack() {
        // given
        String expected = "firstObject";
        mic.pushObject(expected);
        // when
        Object actual = mic.popObject();
        // then
        assertEquals(expected, actual, "popObject should return the object that was pushed");
        assertTrue(mic.isObjectStackEmpty(), "object stack should be empty after pop");
    }

    @Test
    void popObjectFollowsLIFOOrder() {
        // given
        String first = "first";
        String second = "second";
        mic.pushObject(first);
        mic.pushObject(second);
        // when
        Object poppedSecond = mic.popObject();
        Object poppedFirst = mic.popObject();
        // then
        assertEquals(second, poppedSecond, "popObject should return the most recently pushed object");
        assertEquals(first, poppedFirst, "subsequent popObject should return the earlier object");
        assertTrue(mic.isObjectStackEmpty(), "stack should be empty after popping all elements");
    }

    @Test
    void popObjectWhenStackIsEmptyThrowsEmptyStackException() {
        // given: an empty stack (setupBeforeEach already creates an empty ModelInterpretationContext)
        // when / then
        assertThrows(EmptyStackException.class, () -> mic.popObject(), "popObject on an empty stack should throw EmptyStackException");
    }

    @Test
    void popObjectReturnsNullWhenNullPushed() {
        // given: push a null reference onto the stack
        mic.pushObject(null);
        // when
        Object result = mic.popObject();
        // then
        assertNull(result, "popObject should return null when a null reference was pushed");
        assertTrue(mic.isObjectStackEmpty(), "object stack should be empty after popping the null element");
    }

    @Test
    void popObjectThrowsNullPointerExceptionWhenInternalStackIsNull() throws Exception {
        // given: force the private field 'objectStack' to be null via reflection
        Field objectStackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        objectStackField.setAccessible(true);
        objectStackField.set(mic, null);
        // when / then
        assertThrows(NullPointerException.class, () -> mic.popObject(), "popObject should throw NullPointerException when internal objectStack is null");
    }
}
