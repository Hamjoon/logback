package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_getOnMismatch_Test {

    private DummyMatcherFilter filter;

    /**
     * Simple concrete implementation used only for testing.
     * It provides a trivial {@code decide} implementation because the tests
     * exercise only the {@code onMismatch} handling logic.
     */
    private static class DummyMatcherFilter extends AbstractMatcherFilter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // The actual decision logic is irrelevant for these tests.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        filter = new DummyMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; not strictly necessary but keeps the pattern clear.
        filter = null;
    }

    private static Stream<Arguments> singleSetProvider() {
        return Stream.of(Arguments.of(FilterReply.DENY), Arguments.of(FilterReply.ACCEPT), Arguments.of(FilterReply.NEUTRAL), // explicit null case
        Arguments.of((FilterReply) null));
    }

    @Test
    @DisplayName("Default onMismatch should be NEUTRAL")
    void defaultOnMismatchIsNeutral() {
        // given – filter is freshly instantiated in @BeforeEach
        // when
        FilterReply result = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.NEUTRAL, result, "The default onMismatch value should be FilterReply.NEUTRAL");
    }

    @Test
    @DisplayName("setOnMismatch changes the value returned by getOnMismatch")
    void setOnMismatchUpdatesValue() {
        // given
        FilterReply expected = FilterReply.DENY;
        // when
        filter.setOnMismatch(expected);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(expected, actual, "getOnMismatch should return the value previously set via setOnMismatch");
    }

    /**
     * Verifies that after a single call to {@code setOnMismatch} the getter returns
     * the exact value that was set – including {@code null}.
     */
    @ParameterizedTest(name = "[{index}] setOnMismatch({0}) → getOnMismatch() = {0}")
    @MethodSource("singleSetProvider")
    @DisplayName("setOnMismatch should store the provided value")
    void setOnMismatchStoresValue(FilterReply reply) {
        // when
        filter.setOnMismatch(reply);
        FilterReply actual = filter.getOnMismatch();
        // then
        assertEquals(reply, actual, () -> "Expected getOnMismatch() to return the value set via setOnMismatch: " + reply);
    }

    @Test
    @DisplayName("Last setOnMismatch wins when called multiple times")
    void multipleSetOnMismatchCalls() {
        // given
        filter.setOnMismatch(FilterReply.DENY);
        // last call should win
        filter.setOnMismatch(FilterReply.ACCEPT);
        // when
        FilterReply result = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.ACCEPT, result, "The getter should reflect the most recent setOnMismatch value (ACCEPT)");
    }

    @Test
    @DisplayName("Null followed by a non‑null setOnMismatch reflects the latest non‑null value")
    void nullThenNonNullSetOnMismatch() {
        // given
        filter.setOnMismatch(null);
        filter.setOnMismatch(FilterReply.ACCEPT);
        // when
        FilterReply result = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.ACCEPT, result, "After setting null then ACCEPT, getOnMismatch() should return ACCEPT");
    }

    @Test
    @DisplayName("Setting the same value twice does not alter the stored value")
    void sameValueSetTwice() {
        // given
        filter.setOnMismatch(FilterReply.DENY);
        // repeat
        filter.setOnMismatch(FilterReply.DENY);
        // when
        FilterReply result = filter.getOnMismatch();
        // then
        assertEquals(FilterReply.DENY, result, "Repeatedly setting the same value should keep that value");
    }

    @Test
    @DisplayName("Changing onMatch does not affect onMismatch")
    void setOnMatchDoesNotImpactOnMismatch() {
        // given – default onMismatch is NEUTRAL
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "Pre‑condition: onMismatch should start as NEUTRAL");
        // when – modify onMatch only
        filter.setOnMatch(FilterReply.DENY);
        // then – onMismatch must stay unchanged
        assertEquals(FilterReply.NEUTRAL, filter.getOnMismatch(), "Modifying onMatch must not change the onMismatch value");
    }
}
