package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_isApplicable_Test {

    /**
     * Instance of the class under test.
     */
    private DateTokenConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        converter = null;
    }

    /**
     * Supplies the objects that are considered applicable.
     */
    private static Stream<Arguments> applicableObjectsProvider() {
        return Stream.of(// java.util.Date
        Arguments.of(new Date()), // java.time.Instant
        Arguments.of(Instant.now()));
    }

    @Test
    void shouldReturnTrueWhenObjectIsDate() {
        // given
        Date now = new Date();
        // when
        boolean result = converter.isApplicable(now);
        // then
        assertTrue(result, "isApplicable should return true for java.util.Date instances");
    }

    @Test
    void shouldReturnTrueWhenObjectIsInstant() {
        // given
        Instant now = Instant.now();
        // when
        boolean result = converter.isApplicable(now);
        // then
        assertTrue(result, "isApplicable should return true for java.time.Instant instances");
    }

    @Test
    void shouldReturnFalseWhenObjectIsOfOtherType() {
        // given
        String notADate = "2023-01-01";
        // when
        boolean result = converter.isApplicable(notADate);
        // then
        assertFalse(result, "isApplicable should return false for non‑date objects");
    }

    @Test
    void shouldReturnFalseWhenObjectIsNull() {
        // given
        Object nullObj = null;
        // when
        boolean result = converter.isApplicable(nullObj);
        // then
        assertFalse(result, "isApplicable should return false for null");
    }

    /**
     * Parameterized test that verifies {@code isApplicable} returns {@code true}
     * for the two supported temporal types: {@link Date} and {@link Instant}.
     *
     * <p>The test data originates from the JSON test‑case group
     * {@code testIsApplicable_WithDate}.</p>
     */
    @ParameterizedTest(name = "{index} => input={0}")
    @MethodSource("applicableObjectsProvider")
    void shouldReturnTrueForSupportedTemporalTypes(Object input) {
        // when
        boolean result = converter.isApplicable(input);
        // then
        assertTrue(result, () -> "Expected true for supported type " + (input != null ? input.getClass().getSimpleName() : "null"));
    }
}
