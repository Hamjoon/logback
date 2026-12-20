package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getCopyOfElementPath_Test {

    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    ElementPath mockElementPath;

    @Mock
    List<SaxEvent> mockSaxEvents;

    private SaxEventInterpreter interpreter;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * The focal method simply delegates to {@code elementPath.duplicate()}.
         * By mocking {@link ElementPath} we can verify that the delegation occurs
         * and control the value that is returned.
         *
         * The stub is declared lenient because one of the tests replaces the
         * internal {@code elementPath} with {@code null}, in which case the stub
         * would never be used and would otherwise trigger Mockito's
         * UnnecessaryStubbingException.
         */
        ElementPath duplicatedPath = new ElementPath("a/b");
        lenient().when(mockElementPath.duplicate()).thenReturn(duplicatedPath);
        // The constructor needs a (possibly empty) list of SaxEvents – an empty
        // list is sufficient for the purpose of this test.
        List<SaxEvent> emptySaxEvents = Collections.emptyList();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, emptySaxEvents);
    }

    @Test
    void getCopyOfElementPath_delegatesToElementPathDuplicate_andReturnsResult() {
        // When
        ElementPath result = interpreter.getCopyOfElementPath();
        // Then
        assertNotNull(result, "The returned ElementPath should not be null");
        // The mock should have been asked to duplicate its state.
        verify(mockElementPath, times(1)).duplicate();
        // The result should be the exact object we configured the mock to return.
        // ElementPath's toString renders the path as "[a][b]".
        assertEquals("[a][b]", result.toString(), "The duplicated ElementPath should contain the expected path");
        // Ensure it is not the same instance as the original (mock) elementPath.
        assertNotSame(mockElementPath, result, "The returned ElementPath must be a different instance from the original");
    }

    @Test
    void testGetCopyOfElementPath_exceptions_nullElementPath_throwsNullPointerException() throws Exception {
        // Arrange: replace the internal elementPath with null via reflection.
        Field elementPathField = SaxEventInterpreter.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        elementPathField.set(interpreter, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> interpreter.getCopyOfElementPath(), "When elementPath is null, getCopyOfElementPath() should throw NullPointerException");
    }

    @Test
    void testGetCopyOfElementPath_exceptions_duplicateThrowsIllegalStateException_propagates() {
        // Arrange: configure the mock to throw IllegalStateException when duplicate() is called.
        when(mockElementPath.duplicate()).thenThrow(new IllegalStateException("invalid state"));
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> interpreter.getCopyOfElementPath(), "If duplicate() throws IllegalStateException, it should be propagated");
        assertEquals("invalid state", thrown.getMessage(), "Exception message should be preserved");
    }
}
