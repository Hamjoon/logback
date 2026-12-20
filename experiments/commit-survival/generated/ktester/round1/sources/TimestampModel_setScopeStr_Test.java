package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_setScopeStr_Test {

    private TimestampModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        model = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        model = null;
    }

    private static Stream<Arguments> provideNormalScopeValues() {
        return Stream.of(Arguments.of("global", "global"), Arguments.of("", ""));
    }

    @Test
    void setScopeStr_assignsGivenValue() {
        // given
        String expectedScope = "myScope";
        // when
        model.setScopeStr(expectedScope);
        // then
        assertEquals(expectedScope, model.getScopeStr(), "The scope string should be stored exactly as provided.");
    }

    @Test
    void setScopeStr_allowsNullValue() {
        // given
        String expectedScope = null;
        // when
        model.setScopeStr(expectedScope);
        // then
        assertNull(model.getScopeStr(), "The scope string should be null when a null value is set.");
    }

    /**
     * Normal values: a typical non‑null string and an empty string.
     */
    @ParameterizedTest(name = "[{index}] scopeStr=''{0}''")
    @MethodSource("provideNormalScopeValues")
    void setScopeStr_normalValues(String input, String expected) {
        // when
        model.setScopeStr(input);
        // then
        assertEquals(expected, model.getScopeStr(), "Scope string should be stored exactly as provided.");
        // other fields should stay at their default (null)
        assertNull(model.getDatePattern(), "datePattern should remain null");
        assertNull(model.getTimeReference(), "timeReference should remain null");
    }

    /**
     * Very long string (stress test for handling large inputs).
     */
    @Test
    void setScopeStr_longString() {
        // given
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        // when
        model.setScopeStr(longString);
        // then
        assertEquals(longString, model.getScopeStr(), "The long scope string should be stored without truncation.");
    }

    /* -------------------------------------------------------------
     *  Idempotence: calling the setter twice with the same value
     * ------------------------------------------------------------- */
    @Test
    void setScopeStr_idempotentWhenSameValue() {
        // given
        String value = "session";
        // when
        model.setScopeStr(value);
        // second call with same value
        model.setScopeStr(value);
        // then
        assertEquals(value, model.getScopeStr(), "Repeated setting of the same value should leave the scope unchanged.");
    }

    /* -------------------------------------------------------------
     *  Interaction with other setters: ensure no side‑effects
     * ------------------------------------------------------------- */
    @Test
    void setScopeStr_doesNotAffectOtherFields() {
        // given
        String scope = "user";
        String datePattern = "yyyy-MM-dd";
        String timeReference = "epoch";
        // set other fields first
        model.setDatePattern(datePattern);
        model.setTimeReference(timeReference);
        // when
        model.setScopeStr(scope);
        // then
        assertAll(() -> assertEquals(scope, model.getScopeStr(), "Scope should be set to the provided value."), () -> assertEquals(datePattern, model.getDatePattern(), "datePattern must remain unchanged after setting scope."), () -> assertEquals(timeReference, model.getTimeReference(), "timeReference must remain unchanged after setting scope."));
    }

    /* -------------------------------------------------------------
     *  Overwrite behavior: later call overwrites earlier value
     * ------------------------------------------------------------- */
    @Test
    void setScopeStr_overwritesPreviousValue() {
        // given
        String first = "first";
        String second = "second";
        // when
        model.setScopeStr(first);
        // overwrite
        model.setScopeStr(second);
        // then
        assertEquals(second, model.getScopeStr(), "The later assignment should replace the earlier value.");
    }

    /* -------------------------------------------------------------
     *  Null handling (already covered by a simple test) – kept for
     *  completeness in the parameterized style.
     * ------------------------------------------------------------- */
    @Test
    void setScopeStr_nullHandling() {
        // when
        model.setScopeStr(null);
        // then
        assertNull(model.getScopeStr(), "Setting null should result in a null internal state without exception.");
    }
}