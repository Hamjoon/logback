package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_isPrimary_Test {

    /**
     * Instance used in each test case.
     */
    private DateTokenConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Provides different numbers of {@code start()} invocations to verify that
     * the {@code primary} flag never changes.
     */
    private static Stream<Integer> startInvocationCounts() {
        // 0 = no call, 1 = single call, 5 = repeated calls
        return Stream.of(0, 1, 5);
    }

    @Test
    @DisplayName("isPrimary() returns true for a newly constructed converter")
    void defaultIsPrimaryIsTrue() {
        // GIVEN – a freshly created DateTokenConverter (setup in @BeforeEach)
        // WHEN
        boolean result = converter.isPrimary();
        // THEN
        assertTrue(result, "A newly constructed DateTokenConverter should be primary");
    }

    @Test
    @DisplayName("isPrimary() reflects a change to the private 'primary' field")
    void isPrimaryReflectsFieldChange() throws Exception {
        // GIVEN – a converter whose private 'primary' field is set to false via reflection
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);
        primaryField.set(converter, false);
        // WHEN
        boolean result = converter.isPrimary();
        // THEN
        assertFalse(result, "isPrimary() should return false after the 'primary' field is set to false via reflection");
    }

    @ParameterizedTest(name = "start() invoked {0} time(s) → isPrimary() still true")
    @MethodSource("startInvocationCounts")
    void startDoesNotAlterPrimary(int invocationCount) {
        // GIVEN – a fresh converter (already created)
        // WHEN – invoke start() the requested number of times
        for (int i = 0; i < invocationCount; i++) {
            converter.start();
        }
        // THEN – the primary flag must remain true
        assertTrue(converter.isPrimary(), "After " + invocationCount + " start() call(s) the converter should remain primary");
    }
}
