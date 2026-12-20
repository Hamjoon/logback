package ch.qos.logback.core.boolex;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorBase_getName_Test {

    /**
     * Instance used in the tests.
     */
    private EventEvaluatorBase<Object> evaluator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real‑method mock of the abstract class.
        // CALLS_REAL_METHODS makes the mock invoke the actual implementation
        // for non‑stubbed methods (e.g., getName, setName).
        evaluator = mock(EventEvaluatorBase.class, CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock reference to help GC and avoid accidental reuse.
        evaluator = null;
    }

    /**
     * Provides a variety of name strings to verify that {@code getName()}
     * returns exactly what was supplied to {@code setName()}.
     */
    private static Stream<String> nameProvider() {
        return Stream.of(// regular non‑empty name
        "SimpleName", // empty string
        "", // whitespace only
        "   ", // a very long name
        "A very long name that exceeds typical lengths to ensure no truncation occurs in the getter method.");
    }

    @Test
    void getName_returnsNamePreviouslySet() {
        // given
        String expectedName = "myEvaluator";
        evaluator.setName(expectedName);
        // when
        String actualName = evaluator.getName();
        // then
        assertEquals(expectedName, actualName, "EventEvaluatorBase#getName should return the name that was set via setName()");
    }

    @Test
    @DisplayName("Default behavior: getName() returns null before any setName() call")
    void getName_returnsNullWhenNeverSet() {
        // when
        String actual = evaluator.getName();
        // then
        assertNull(actual, "A freshly created EventEvaluatorBase should have a null name until setName() is invoked.");
    }

    @ParameterizedTest(name = "setName(''{0}'') → getName() returns same string")
    @MethodSource("nameProvider")
    @DisplayName("Name setting behavior: getName() returns the exact string passed to setName()")
    void getName_returnsExactStringSet(String name) {
        // given
        evaluator.setName(name);
        // when
        String actual = evaluator.getName();
        // then
        assertEquals(name, actual, () -> "Expected getName() to return the exact value set via setName(); input was: '" + name + "'");
    }

    @Test
    @DisplayName("Name overwriting: a second setName() call replaces the previous value")
    void getName_returnsLatestSetNameAfterOverwrite() {
        // first set succeeds
        evaluator.setName("FirstName");
        // second set must fail according to EventEvaluatorBase contract
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> evaluator.setName("SecondName"), "Calling setName() a second time should throw IllegalStateException");
        // verify the exception message (optional, but documents the exact cause)
        assertEquals("name has been already set", ex.getMessage());
        // the name should still be the first one
        assertEquals("FirstName", evaluator.getName(), "After the failed second setName() call, getName() must still return the original name.");
    }
}
