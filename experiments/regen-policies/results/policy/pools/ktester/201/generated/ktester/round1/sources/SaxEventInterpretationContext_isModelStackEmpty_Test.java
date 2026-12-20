package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_isModelStackEmpty_Test {

    // -----------------------------------------------------------------
    @Mock
    Context // required by the constructor
    mockContext;

    @Mock
    SaxEventInterpreter // required by the constructor
    mockInterpreter;

    // object under test
    SaxEventInterpretationContext seic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to guarantee isolation.
        seic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    void isModelStackEmpty_returnsTrueWhenStackIsEmpty() {
        // Given: a newly created SaxEventInterpretationContext (its constructor
        // initialises an empty Stack<Model>).
        // When: we query the stack state.
        boolean result = seic.isModelStackEmpty();
        // Then: the result must be true.
        assertTrue(result, "A newly created context should report an empty model stack");
    }

    @Test
    void isModelStackEmpty_returnsFalseWhenStackHasElements(@Mock Model dummyModel) {
        // Given: a context with one model pushed onto its internal stack.
        seic.pushModel(dummyModel);
        // When: we query the stack state.
        boolean result = seic.isModelStackEmpty();
        // Then: the result must be false because the stack now contains an element.
        assertFalse(result, "Context should report a non‑empty model stack after a model is pushed");
    }

    @Test
    void isModelStackEmpty_throwsNullPointerExceptionWhenStackIsNull() throws Exception {
        // Given: the internal modelStack field is forcibly set to null to simulate a
        // mis‑initialised context. This is done via reflection because the field is
        // package‑private and not exposed through the public API.
        Field stackField = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        stackField.set(seic, null);
        // When / Then: invoking isModelStackEmpty() must throw NPE.
        assertThrows(NullPointerException.class, () -> seic.isModelStackEmpty(), "Calling isModelStackEmpty() with a null internal stack should throw NullPointerException");
    }
}
