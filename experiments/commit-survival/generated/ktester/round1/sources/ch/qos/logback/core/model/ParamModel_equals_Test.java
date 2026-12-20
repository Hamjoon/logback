import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ParamModel_equals_Test {

//     private ParamModel paramA;

//     private ParamModel paramB;

    /**
     * Simple subclass used in the “different runtime class” test.
     */
//     class SubParamModel extends ParamModel {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Both objects start with the same name (super‑class state) and value.
//         paramA = new ParamModel();
//         paramB = new ParamModel();
        paramA.setName("testName");
        paramB.setName("testName");
        paramA.setValue("value");
        paramB.setValue("value");
    }

    @AfterEach
    void teardownAfterEach() {
        paramA = null;
        paramB = null;
    }

    /**
     * Supplies test data for {@link #equalsHandlesNullValues}.
     */
    private static Stream<Arguments> nullValueEqualityProvider() {
        return Stream.of(Arguments.of(null, null, true, "Both values null, same name → equals should be true"), Arguments.of(null, "foo", false, "Left value null, right non‑null → equals should be false"), Arguments.of("bar", null, false, "Left value non‑null, right null → equals should be false"));
    }

    @Test
    void equalsShouldReturnTrueWhenComparingSameInstance() {
        boolean result = paramA.equals(paramA);
        assertTrue(result, "An object must be equal to itself");
    }

    @Test
    void equalsShouldReturnTrueForDifferentInstancesWithSameSuperStateAndValue() {
        boolean result = paramA.equals(paramB);
        assertTrue(result, "Objects with identical super state and value must be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenValueDiffers() {
        paramB.setValue("differentValue");
        boolean result = paramA.equals(paramB);
        assertFalse(result, "Objects with different value fields must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenSuperStateDiffers() {
        paramB.setName("otherName");
        boolean result = paramA.equals(paramB);
        assertFalse(result, "Objects with different super‑class state must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenComparedWithDifferentClass() {
        Object other = new Object();
        boolean result = paramA.equals(other);
        assertFalse(result, "Comparing with an object of a different class must return false");
    }

    @Test
    void equalsShouldReturnFalseWhenComparedWithNull() {
        Object other = null;
        boolean result = paramA.equals(other);
        assertFalse(result, "Comparing with null must return false");
    }

//     @Test
//     void equalsShouldReturnFalseWhenComparedWithSubclassInstance() {
//         SubParamModel subParam = new SubParamModel();
//         subParam.setName("testName");
//         subParam.setValue("value");
//         boolean result = paramA.equals(subParam);
//         assertFalse(result, "Even if name and value match, a different runtime class must cause equals() to return false");
//     }

    /**
     * Parameterized test that checks the handling of {@code null} values for the
     * {@code value} field. The super‑class state (name) is kept identical for all
     * rows.
     *
     * <p>Each row contains:
     * <ul>
     *   <li>value for {@code paramA}</li>
     *   <li>value for {@code paramB}</li>
     *   <li>expected result of {@code paramA.equals(paramB)}</li>
     *   <li>description for readability</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullValueEqualityProvider")
    void equalsHandlesNullValues(String aValue, String bValue, boolean expected, String description) {
        paramA.setValue(aValue);
        paramB.setValue(bValue);
        boolean result = paramA.equals(paramB);
        assertEquals(expected, result, description);
    }
}