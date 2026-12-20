package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_peekModel_Test {

    @Mock
    Context // mock of the Logback Context
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // The real MIC expects a Context; we supply the mocked one.
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    void peekModel_returnsTopModelWithoutRemovingIt() {
        // GIVEN: two distinct Model instances pushed onto the MIC.
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        mic.pushModel(first);
        // 'second' is now on top of the stack.
        mic.pushModel(second);
        // WHEN: we peek at the top model.
        Model peeked = mic.peekModel();
        // THEN: the peeked reference must be the same as the last pushed model.
        assertSame(second, peeked, "peekModel should return the model that was pushed last (the stack top).");
        // The stack must remain unchanged – a subsequent pop should still yield 'second'.
        assertSame(second, mic.popModel(), "popModel after peekModel should still return the same top model.");
        // The remaining element should be the first model we pushed.
        assertSame(first, mic.popModel(), "After removing the top, the next pop should return the first model.");
    }

    @Test
    void peekModel_throwsEmptyStackException_whenStackIsEmpty() {
        // GIVEN: a freshly created MIC with an empty modelStack (no push performed).
        // WHEN / THEN: invoking peekModel must propagate EmptyStackException.
        assertThrows(EmptyStackException.class, mic::peekModel, "peekModel should throw EmptyStackException when the model stack is empty.");
    }
}
