package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractMatcherFilter_getOnMismatch_Test {

    /**
     * Concrete instance of the abstract class used for testing.
     */
    private AbstractMatcherFilter<String> filter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass; no additional behaviour required.
        filter = new AbstractMatcherFilter<String>() {

            // The abstract {@code decide} method from Filter<E> must be implemented.
            // For the purpose of these tests its body can be empty.
            @Override
            public FilterReply decide(String event) {
                return FilterReply.NEUTRAL;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        filter = null;
    }

    @Test
    @DisplayName("Default onMismatch should be NEUTRAL")
    void defaultOnMismatchIsNeutral() {
        // Given – the filter has just been instantiated (setupBeforeEach)
        // When
        FilterReply result = filter.getOnMismatch();
        // Then
        assertEquals(FilterReply.NEUTRAL, result, "The default onMismatch value should be FilterReply.NEUTRAL");
    }

    @Test
    @DisplayName("setOnMismatch should change the value returned by getOnMismatch")
    void setOnMismatchUpdatesValue() {
        // Given
        FilterReply newReply = FilterReply.DENY;
        filter.setOnMismatch(newReply);
        // When
        FilterReply result = filter.getOnMismatch();
        // Then
        assertEquals(newReply, result, "getOnMismatch should return the value previously set via setOnMismatch");
    }

    @Test
    @DisplayName("setOnMismatch can be called multiple times and getOnMismatch reflects the latest value")
    void setOnMismatchMultipleInvocations() {
        // Given
        filter.setOnMismatch(FilterReply.ACCEPT);
        filter.setOnMismatch(FilterReply.DENY);
        // When
        FilterReply result = filter.getOnMismatch();
        // Then
        assertEquals(FilterReply.DENY, result, "The latest call to setOnMismatch should determine the value returned by getOnMismatch");
    }

    /**
     * Parameterized test that iterates over every {@link FilterReply} constant.
     * It verifies that each enum value can be stored via {@code setOnMismatch}
     * and subsequently retrieved with {@code getOnMismatch}.
     */
    @ParameterizedTest(name = "setOnMismatch/getOnMismatch works with {0}")
    @EnumSource(FilterReply.class)
    @DisplayName("setOnMismatch/getOnMismatch works for all FilterReply values")
    void setAndGetOnMismatchForAllEnumValues(FilterReply reply) {
        // When – set the current enum constant
        filter.setOnMismatch(reply);
        // Then – the getter must return the same constant
        assertEquals(reply, filter.getOnMismatch(), () -> "Expected getOnMismatch() to return the value set via setOnMismatch(): " + reply);
    }
}