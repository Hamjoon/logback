package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_getOnMatch_Test {

    private ConcreteMatcherFilter filter;

    /**
     * Minimal concrete implementation of {@link AbstractMatcherFilter}
     * required for the tests. The {@code decide} method simply returns
     * {@link FilterReply#NEUTRAL} because the matching behaviour is not
     * exercised in these tests.
     */
    private static class ConcreteMatcherFilter extends AbstractMatcherFilter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // No real matching logic needed for the unit tests.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        filter = new ConcreteMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        filter = null;
    }

    /**
     * Provides pairs of {@link FilterReply} values that are set via {@code setOnMatch}
     * and the expected result of {@code getOnMatch}.
     */
    private static Stream<Arguments> onMatchProvider() {
        return Stream.of(Arguments.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL), Arguments.of(FilterReply.ACCEPT, FilterReply.ACCEPT), Arguments.of(FilterReply.DENY, FilterReply.DENY));
    }

    @Test
    @DisplayName("Default onMatch should be NEUTRAL")
    void defaultOnMatchIsNeutral() {
        // given: a freshly created filter (handled in @BeforeEach)
        // when
        FilterReply result = filter.getOnMatch();
        // then
        assertEquals(FilterReply.NEUTRAL, result, "The default onMatch value should be FilterReply.NEUTRAL");
    }

    @Test
    @DisplayName("setOnMatch should change the value returned by getOnMatch")
    void setOnMatchChangesValue() {
        // given
        filter.setOnMatch(FilterReply.ACCEPT);
        // when
        FilterReply result = filter.getOnMatch();
        // then
        assertEquals(FilterReply.ACCEPT, result, "After setting, getOnMatch should return the value that was set");
    }

    @ParameterizedTest(name = "[{index}] setOnMatch({0}) → getOnMatch() = {1}")
    @MethodSource("onMatchProvider")
    @DisplayName("setOnMatch should store the supplied enum and getOnMatch returns it")
    void setOnMatch_ReturnsStoredValue(FilterReply setReply, FilterReply expected) {
        // given
        filter.setOnMatch(setReply);
        // when
        FilterReply actual = filter.getOnMatch();
        // then
        assertEquals(expected, actual, () -> "Expected getOnMatch() to return " + expected + " after setOnMatch(" + setReply + ")");
    }

    @Test
    @DisplayName("setOnMatch(null) should throw NullPointerException")
    void setOnMatchNullThrowsNPE() {
        // given / when / then
        assertThrows(NullPointerException.class, () -> filter.setOnMatch(null), "Calling setOnMatch(null) is expected to throw NullPointerException");
    }

    @Test
    @DisplayName("Explicitly set NEUTRAL via setter and verify getOnMatch returns NEUTRAL")
    void explicitNeutralIsStored() {
        filter.setOnMatch(FilterReply.NEUTRAL);
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Explicitly setting NEUTRAL should be stored and returned");
    }

    @Test
    @DisplayName("Last setOnMatch wins – set ACCEPT then DENY")
    void lastSetOnMatchWins() {
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch(), "The most recent call to setOnMatch should determine the value");
    }

    @Test
    @DisplayName("Idempotent setOnMatch – setting the same value twice")
    void idempotentSetOnMatch() {
        filter.setOnMatch(FilterReply.ACCEPT);
        // second call with same value
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "Repeatedly setting the same enum should leave the value unchanged");
    }

    @Test
    @DisplayName("setOnMismatch does not affect onMatch")
    void setOnMismatchDoesNotChangeOnMatch() {
        // Change the mismatch reply – this must not impact the match reply.
        filter.setOnMismatch(FilterReply.DENY);
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Changing onMismatch must not alter the default onMatch value");
    }

    @Test
    @DisplayName("Returned enum reference should be the exact constant (reference equality)")
    void getOnMatchReturnsExactEnumConstant() {
        filter.setOnMatch(FilterReply.ACCEPT);
        FilterReply result = filter.getOnMatch();
        assertSame(FilterReply.ACCEPT, result, "The enum returned by getOnMatch should be the same constant instance as FilterReply.ACCEPT");
    }
}
