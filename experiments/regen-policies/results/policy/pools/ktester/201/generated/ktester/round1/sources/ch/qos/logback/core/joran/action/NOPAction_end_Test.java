package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.quality.Strictness;
import org.mockito.stubbing.Answer;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Stack;

@ExtendWith(MockitoExtension.class)
class NOPAction_end_Test {

    private NOPAction action;

    @Mock
    private Context // dependency of SaxEventInterpretationContext
    mockContext;

    @Mock
    private SaxEventInterpreter // dependency of SaxEventInterpretationContext
    mockInterpreter;

    private SaxEventInterpretationContext ec;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance of the class under test.
        action = new NOPAction();
        // A real interpretation context – useful for tests that need a non‑mock
        // instance (e.g. checking internal stack size).
        ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    void end_ShouldDoNothingAndNotThrow() {
        assertDoesNotThrow(() -> action.end(ec, "anyElementName"));
    }

    @Test
    void end_WithNullContext_ShouldNotThrow() {
        assertDoesNotThrow(() -> action.end(null, "nullContextElement"));
    }

    @Test
    void end_WithNullName_ShouldNotThrow() {
        assertDoesNotThrow(() -> action.end(ec, null));
        // No verification on a real object – just ensure no exception is thrown.
    }

    @ParameterizedTest(name = "end with unusual name \"{0}\" should not throw")
    @ValueSource(strings = { // whitespace only
    // XML‑reserved characters
    "   ", "<invalid>&" })
    void end_WithUnusualName_ShouldNotThrow(String unusualName) {
        assertDoesNotThrow(() -> action.end(ec, unusualName));
        // No verification on a real object – just ensure no exception is thrown.
    }

    @Test
    void end_WithExtremelyLongName_ShouldNotThrow() {
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        assertDoesNotThrow(() -> action.end(ec, longName));
        // No verification on a real object – just ensure no exception is thrown.
    }

    @Test
    void end_WithStrictMockContext_ShouldNotInteract() {
        SaxEventInterpretationContext strictMock = mock(SaxEventInterpretationContext.class, withSettings().strictness(Strictness.STRICT_STUBS));
        assertDoesNotThrow(() -> action.end(strictMock, ""));
        verifyNoInteractions(strictMock);
    }

    @Test
    void end_WithThrowingMockContext_ShouldNotThrowOrInvoke() {
        Answer<Object> throwingAnswer = invocation -> {
            throw new RuntimeException("Unexpected interaction with EC");
        };
        SaxEventInterpretationContext throwingMock = mock(SaxEventInterpretationContext.class, throwingAnswer);
        assertDoesNotThrow(() -> action.end(throwingMock, "anyName"));
        verifyNoInteractions(throwingMock);
    }

    @Test
    void end_WithRealContextHavingStack_ShouldLeaveStackUnchanged() throws Exception {
        // Obtain the private stack field via reflection, walking the class hierarchy
        // because the field is declared in a superclass (InterpretationContext).
        Field stackField = null;
        Class<?> clazz = SaxEventInterpretationContext.class;
        while (clazz != null) {
            try {
                stackField = clazz.getDeclaredField("objectStack");
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (stackField == null) {
            throw new NoSuchFieldException("objectStack field not found in class hierarchy");
        }
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) stackField.get(ec);
        // Ensure the stack is initially empty.
        Assertions.assertTrue(stack.isEmpty(), "Pre‑condition: stack should be empty");
        // Push a dummy object and record the size.
        Object dummy = new Object();
        stack.push(dummy);
        int sizeBefore = stack.size();
        // Call the method under test.
        assertDoesNotThrow(() -> action.end(ec, "validElement"));
        // Verify the size is unchanged.
        int sizeAfter = stack.size();
        Assertions.assertEquals(sizeBefore, sizeAfter, "NOPAction.end must not modify the object stack");
        // Clean‑up: pop the dummy object.
        stack.pop();
    }

    @Test
    void end_WithNullContextAndNullName_ShouldNotThrow() {
        assertDoesNotThrow(() -> action.end(null, null));
    }

    @Test
    void end_WithNullContextAndEmptyName_ShouldNotThrow() {
        assertDoesNotThrow(() -> action.end(null, ""));
    }

    @Test
    void end_WithValidContextAndEmptyName_ShouldNotThrow() {
        assertDoesNotThrow(() -> action.end(ec, ""));
        // No verification on a real object – just ensure no exception is thrown.
    }
}
