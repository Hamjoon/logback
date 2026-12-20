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
class ModelInterpretationContext_peekObject_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void peekObject_returnsTopElement_whenStackIsNotEmpty() {
        // given
        String first = "first";
        Integer second = 42;
        mic.pushObject(first);
        mic.pushObject(second);
        // when
        Object result = mic.peekObject();
        // then
        assertEquals(second, result, "peekObject should return the element most recently pushed");
        // also ensure the stack size is unchanged (still 2)
        assertEquals(2, mic.getObjectStack().size(), "peekObject must not pop the element; stack size should remain unchanged");
    }

    @Test
    void peekObject_throwsEmptyStackException_whenStackIsEmpty() {
        // given: a freshly created ModelInterpretationContext has an empty objectStack
        // when / then
        assertThrows(EmptyStackException.class, mic::peekObject, "peekObject should throw EmptyStackException when the stack is empty");
    }

    /**
     * Edge case: if the {@code objectStack} field is {@code null} (e.g. due to
     * reflection misuse or deserialization issues), calling {@code peekObject()}
     * should result in a {@link NullPointerException}.
     *
     * <p>This test uses reflection to set the private {@code objectStack} field to
     * {@code null} and then verifies the exception.</p>
     */
    @Test
    void peekObject_throwsNullPointerException_whenObjectStackIsNull() throws Exception {
        // given: force the internal objectStack to be null via reflection
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        stackField.set(mic, null);
        // when / then
        assertThrows(NullPointerException.class, mic::peekObject, "peekObject should throw NullPointerException when objectStack is null");
    }
}
