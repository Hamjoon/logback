package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusBase_getOrigin_Test {

    private Object origin;

    private InfoStatus statusWithOrigin;

    /**
     * Simple custom object used in one of the test cases.
     */
    static class CustomOrigin {

        final boolean customObject;

        final int id;

        CustomOrigin(boolean customObject, int id) {
            this.customObject = customObject;
            this.id = id;
        }
        // equals / hashCode are not required – we compare by reference
    }

    @BeforeEach
    void setupBeforeEach() {
        // a regular (non‑null) origin object for the first test case
        origin = new Object();
        statusWithOrigin = new InfoStatus("test-message", origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC (not strictly required)
        origin = null;
        statusWithOrigin = null;
    }

    /**
     * Supplies the different origin values together with the expected result.
     *
     * The JSON description mentions a *level* field, but the level does not
     * influence {@code getOrigin()}, therefore it is ignored here.
     */
    private static Stream<Arguments> originProvider() {
        // null origin
        Arguments caseNull = Arguments.of(null, null, "When the origin is null, getOrigin() should return null.");
        // String origin – the same instance must be returned
        String stringOrigin = "OriginString";
        Arguments caseString = Arguments.of(stringOrigin, stringOrigin, "When the origin is a String, getOrigin() should return the same String instance.");
        // Integer origin (autoboxed)
        Integer intOrigin = 12345;
        Arguments caseInteger = Arguments.of(intOrigin, intOrigin, "When the origin is an Integer (autoboxed), getOrigin() should return the same Integer object.");
        // Custom object origin
        CustomOrigin customOrigin = new CustomOrigin(true, 99);
        Arguments caseCustom = Arguments.of(customOrigin, customOrigin, "When the origin is a custom object, getOrigin() should return the exact same object reference.");
        // Array origin – we use an int[] (treated as Object)
        int[] arrayOrigin = new int[] { 1, 2, 3 };
        Arguments caseArray = Arguments.of(arrayOrigin, arrayOrigin, "When the origin is an array, getOrigin() should return the same array reference.");
        return Stream.of(caseNull, caseString, caseInteger, caseCustom, caseArray);
    }

    @Test
    void getOrigin_returnsProvidedOrigin() {
        // given – set up in @BeforeEach
        // when
        Object returnedOrigin = statusWithOrigin.getOrigin();
        // then
        assertSame(origin, returnedOrigin, "getOrigin() should return the exact object supplied to the constructor");
    }

    @Test
    void getOrigin_returnsNullWhenOriginIsNull() {
        // given
        InfoStatus statusWithNullOrigin = new InfoStatus("test-message", null);
        // when
        Object returnedOrigin = statusWithNullOrigin.getOrigin();
        // then
        assertNull(returnedOrigin, "getOrigin() should return null when the StatusBase is constructed with a null origin");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("originProvider")
    void testGetOrigin_parameterised(Object originParam, Object expected, String description) {
        // given – create a Status instance with the supplied origin
        InfoStatus status = new InfoStatus("parameterised-test-message", originParam);
        // when
        Object actual = status.getOrigin();
        // then – use reference equality for non‑null values, null check otherwise
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertSame(expected, actual, description + " (reference equality expected)");
        }
    }
}
