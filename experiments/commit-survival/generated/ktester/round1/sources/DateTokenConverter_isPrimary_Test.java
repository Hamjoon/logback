package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_isPrimary_Test {

    /**
     * Instance under test.
     */
    private DateTokenConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        converter = new DateTokenConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage between tests.
        converter = null;
    }

    @Test
    @DisplayName("isPrimary() should return true for a newly constructed DateTokenConverter")
    void testIsPrimaryReturnsTrueByDefault() {
        // given – a freshly constructed converter (handled in @BeforeEach)
        // when
        boolean result = converter.isPrimary();
        // then
        assertTrue(result, "A newly created DateTokenConverter must be primary");
    }

    @Test
    @DisplayName("isPrimary() should reflect a false value set via reflection")
    void testIsPrimaryReturnsFalseWhenFieldSetViaReflection() throws Exception {
        // ----------------------------------------------------------------------
        // GIVEN: a DateTokenConverter instance whose private 'primary' field is set
        //        to false using reflection.
        // ----------------------------------------------------------------------
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);
        primaryField.setBoolean(converter, false);
        // ----------------------------------------------------------------------
        // WHEN: invoking the method under test.
        // ----------------------------------------------------------------------
        boolean result = converter.isPrimary();
        // ----------------------------------------------------------------------
        // THEN: the method must return false, matching the current field state.
        // ----------------------------------------------------------------------
        assertFalse(result, "After setting the private 'primary' flag to false via reflection, isPrimary() must return false");
    }
}
