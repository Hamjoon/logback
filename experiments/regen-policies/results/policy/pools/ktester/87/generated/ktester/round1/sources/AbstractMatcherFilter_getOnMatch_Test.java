package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_getOnMatch_Test {

    private DummyMatcherFilter filter;

    /**
     * A tiny concrete implementation used only for exercising the base class logic.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<String> {

        @Override
        public FilterReply decide(String event) {
            // The actual decision logic is irrelevant for the tests of getOnMatch / setOnMatch.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        filter = new DummyMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference; helps the garbage collector in larger suites.
        filter = null;
    }

    private static Stream<Arguments> provideReplyValuesForSetAndGet() {
        return Stream.of(
                Arguments.of(FilterReply.ACCEPT),
                Arguments.of(FilterReply.DENY),
                Arguments.of(FilterReply.NEUTRAL)
        );
    }

    @Test
    @DisplayName("Default onMatch value should be NEUTRAL")
    void defaultOnMatchIsNeutral() {
        // given – a freshly constructed filter (handled in @BeforeEach)
        // when
        FilterReply result = filter.getOnMatch();
        // then
        assertEquals(FilterReply.NEUTRAL, result,
                "The default onMatch value must be FilterReply.NEUTRAL");
    }

    @Test
    @DisplayName("setOnMatch changes the value returned by getOnMatch")
    void setOnMatchUpdatesValue() {
        // given
        FilterReply expected = FilterReply.DENY;
        // when
        filter.setOnMatch(expected);
        FilterReply actual = filter.getOnMatch();
        // then
        assertEquals(expected, actual,
                "After calling setOnMatch, getOnMatch should return the newly set value");
    }

    @Test
    @DisplayName("Changing onMatch does not affect onMismatch")
    void setOnMatchDoesNotImpactOnMismatch() {
        // given
        // default NEUTRAL
        FilterReply originalMismatch = filter.getOnMismatch();
        filter.setOnMatch(FilterReply.ACCEPT);
        // when
        FilterReply afterChangeMismatch = filter.getOnMismatch();
        // then
        assertEquals(originalMismatch, afterChangeMismatch,
                "Modifying onMatch must not alter the onMismatch value");
    }

    @ParameterizedTest(name = "[{index}] setOnMatch({0}) → getOnMatch() = {0}")
    @MethodSource("provideReplyValuesForSetAndGet")
    @DisplayName("setOnMatch should store and return the supplied enum")
    void setAndGetVariousReplies(FilterReply reply) {
        filter.setOnMatch(reply);
        assertEquals(reply, filter.getOnMatch(),
                "After setting onMatch to " + reply + " the getter must return the same value");
    }

    @Test
    @DisplayName("setOnMatch(null) must throw NullPointerException")
    void setOnMatchRejectsNull() {
        // The contract of AbstractMatcherFilter is that null is not allowed.
        assertThrows(NullPointerException.class,
                () -> filter.setOnMatch(null),
                "Calling setOnMatch(null) should raise NPE");
    }

    @Test
    @DisplayName("onMismatch change does not affect onMatch default")
    void onMismatchDoesNotChangeOnMatch() {
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(),
                "Changing onMismatch must leave onMatch at its default NEUTRAL");
    }

    @Test
    @DisplayName("onMatch remains unchanged after modifying onMismatch")
    void onMatchRemainsAfterOnMismatchChange() {
        filter.setOnMatch(FilterReply.DENY);
        filter.setOnMismatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.DENY, filter.getOnMatch(),
                "onMatch should stay DENY after onMismatch is set to ACCEPT");
    }

    @Test
    @DisplayName("Last setOnMatch wins when called multiple times")
    void lastSetOnMatchWins() {
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMatch(FilterReply.DENY);
        assertEquals(FilterReply.DENY, filter.getOnMatch(),
                "The final value after two different setOnMatch calls must be the last one (DENY)");
    }

    @Test
    @DisplayName("Repeated identical setOnMatch calls keep the same value")
    void repeatedIdenticalSetOnMatch() {
        filter.setOnMatch(FilterReply.ACCEPT);
        filter.setOnMatch(FilterReply.ACCEPT);
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(),
                "Setting the same value twice should still result in that value");
    }

    @Test
    @DisplayName("Previous onMatch value survives a failed null set")
    void exceptionSafetyPreservesPreviousValue() {
        // establish a known good state
        filter.setOnMatch(FilterReply.ACCEPT);
        // attempt illegal operation
        assertThrows(NullPointerException.class,
                () -> filter.setOnMatch(null),
                "Setting onMatch to null must throw NPE");
        // verify state unchanged
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(),
                "After a failed setOnMatch(null), the previous value (ACCEPT) must remain");
    }

    @Test
    @DisplayName("getOnMatch returns the exact enum constant (reference equality)")
    void enumIdentityCheck() {
        filter.setOnMatch(FilterReply.ACCEPT);
        FilterReply result = filter.getOnMatch();
        assertSame(FilterReply.ACCEPT, result,
                "The returned enum should be the same instance as FilterReply.ACCEPT");
    }
}