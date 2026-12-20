package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_getOnMatch_Test {

    private TestMatcherFilter filter;

    /**
     * Concrete implementation used only for testing the protected fields.
     */
    private static class TestMatcherFilter extends AbstractMatcherFilter<Object> {

        // The abstract {@code Filter} class requires a {@code decide} method.
        // For the purpose of these tests the implementation can be trivial.
        @Override
        public FilterReply decide(Object event) {
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        filter = new TestMatcherFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        filter = null;
    }

    private static Stream<Arguments> provideSetOnMatchValues() {
        return Stream.of(Arguments.of(FilterReply.ACCEPT), Arguments.of(FilterReply.DENY), Arguments.of(FilterReply.NEUTRAL));
    }

    private static Stream<Arguments> provideRepeatedSetOnMatch() {
        return Stream.of(Arguments.of(FilterReply.ACCEPT, FilterReply.DENY), Arguments.of(FilterReply.NEUTRAL, FilterReply.ACCEPT));
    }

    /**
     * Helper that asserts the executable throws any of the supplied exception types.
     */
    private static void assertThrowsAnyOf(Class<? extends Throwable> ex1, Class<? extends Throwable> ex2, Executable executable) {
        try {
            executable.execute();
            fail("Expected exception of type " + ex1.getSimpleName() + " or " + ex2.getSimpleName());
        } catch (Throwable actual) {
            if (!ex1.isInstance(actual) && !ex2.isInstance(actual)) {
                fail("Unexpected exception type: " + actual.getClass().getName());
            }
            // expected – test passes
        }
    }

    private static Stream<Arguments> provideRepeatedSameValue() {
        return Stream.of(Arguments.of(FilterReply.ACCEPT), Arguments.of(FilterReply.NEUTRAL));
    }

    @Test
    @DisplayName("Default onMatch should be NEUTRAL")
    void defaultOnMatch_isNeutral() {
        // given – a freshly created filter (handled by @BeforeEach)
        // when
        FilterReply result = filter.getOnMatch();
        // then
        assertEquals(FilterReply.NEUTRAL, result, "The default value of onMatch must be FilterReply.NEUTRAL");
    }

    @Test
    @DisplayName("setOnMatch changes the value returned by getOnMatch")
    void setOnMatch_updatesValue() {
        // given
        filter.setOnMatch(FilterReply.ACCEPT);
        // when
        FilterReply result = filter.getOnMatch();
        // then
        assertEquals(FilterReply.ACCEPT, result, "getOnMatch should return the value previously set via setOnMatch");
    }

    @Test
    @DisplayName("setOnMatch can be called multiple times")
    void setOnMatch_multipleCalls() {
        // given
        filter.setOnMatch(FilterReply.DENY);
        // when
        FilterReply first = filter.getOnMatch();
        // and
        filter.setOnMatch(FilterReply.ACCEPT);
        FilterReply second = filter.getOnMatch();
        // then
        assertEquals(FilterReply.DENY, first, "First call to setOnMatch should be reflected");
        assertEquals(FilterReply.ACCEPT, second, "Second call to setOnMatch should overwrite the previous value");
    }

    @ParameterizedTest(name = "[{index}] setOnMatch({0}) → getOnMatch() == {0}")
    @MethodSource("provideSetOnMatchValues")
    @DisplayName("setOnMatch stores each possible enum value")
    void setOnMatch_storesEachEnum(FilterReply reply) {
        // when
        filter.setOnMatch(reply);
        // then
        assertEquals(reply, filter.getOnMatch(), "getOnMatch must return the enum value that was set");
    }

    @ParameterizedTest(name = "[{index}] setOnMatch twice, last = {1}")
    @MethodSource("provideRepeatedSetOnMatch")
    @DisplayName("Repeated setOnMatch calls keep only the last value")
    void setOnMatch_repeatedCalls(FilterReply first, FilterReply second) {
        // given
        filter.setOnMatch(first);
        // when
        filter.setOnMatch(second);
        // then
        assertEquals(second, filter.getOnMatch(), "The last call to setOnMatch should determine the stored value");
    }

    @Test
    @DisplayName("setOnMatch(null) throws NullPointerException or IllegalArgumentException")
    void setOnMatch_nullArgument_throws() {
        // The concrete implementation in Logback throws NullPointerException,
        // but we accept either NPE or IAE as a defensive measure.
        assertThrowsAnyOf(NullPointerException.class, IllegalArgumentException.class, () -> filter.setOnMatch(null));
        // The previously stored value (default) must remain unchanged.
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "After a failed setOnMatch(null) the stored value should stay unchanged");
    }

    @Test
    @DisplayName("setOnMismatch does not change the default onMatch")
    void setOnMismatch_doesNotAffectOnMatch_default() {
        // when
        filter.setOnMismatch(FilterReply.ACCEPT);
        // then
        assertEquals(FilterReply.NEUTRAL, filter.getOnMatch(), "Changing onMismatch must leave onMatch at its default");
    }

    @Test
    @DisplayName("setOnMismatch does not affect a previously set onMatch")
    void setOnMismatch_doesNotAffectOnMatch_afterSetOnMatch() {
        // given
        filter.setOnMatch(FilterReply.DENY);
        // when
        filter.setOnMismatch(FilterReply.ACCEPT);
        // then
        assertEquals(FilterReply.DENY, filter.getOnMatch(), "Changing onMismatch must not overwrite an existing onMatch value");
    }

    @ParameterizedTest(name = "[{index}] setOnMatch({0}) twice → getOnMatch() == {0}")
    @MethodSource("provideRepeatedSameValue")
    @DisplayName("Repeated setOnMatch with identical value leaves it unchanged")
    void setOnMatch_repeatedSameValue(FilterReply reply) {
        filter.setOnMatch(reply);
        filter.setOnMatch(reply);
        assertEquals(reply, filter.getOnMatch(), "Calling setOnMatch with the same value repeatedly must keep that value");
    }

    @Test
    @DisplayName("Returned enum from getOnMatch() is the same constant instance")
    void getOnMatch_returnsEnumIdentity() {
        filter.setOnMatch(FilterReply.DENY);
        FilterReply result = filter.getOnMatch();
        assertSame(FilterReply.DENY, result, "The enum returned by getOnMatch must be the exact same constant (reference equality)");
    }

    @Test
    @DisplayName("setOnMatch persists after start/stop lifecycle calls")
    void onMatch_unchanged_byLifecycleMethods() {
        // given
        filter.setOnMatch(FilterReply.ACCEPT);
        // when – invoke some lifecycle methods that exist on the parent Filter class
        // start() is defined in the Filter base class
        filter.start();
        // stop() is also defined there
        filter.stop();
        // then
        assertEquals(FilterReply.ACCEPT, filter.getOnMatch(), "Lifecycle operations must not alter the stored onMatch value");
    }
}
