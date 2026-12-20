package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ComponentModel_hashCode_Test {

    private ComponentModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        model = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        model = null;
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of("", "empty string"), Arguments.of("   ", "whitespace string"), Arguments.of("a".repeat(1000), "long string (1000 chars)"), Arguments.of("Δλπ😊", "Unicode string with emoji"));
    }

    @Test
    @DisplayName("hashCode() should be consistent across multiple invocations")
    void hashCode_isConsistent() {
        // Given
        model.setClassName("TestClass");
        // When
        int first = model.hashCode();
        int second = model.hashCode();
        // Then
        assertEquals(first, second, "hashCode() must return the same value when the object's state does not change");
    }

    @Test
    @DisplayName("hashCode() should change when className changes")
    void hashCode_changesWhenClassNameChanges() {
        // Given – first state
        model.setClassName("Alpha");
        int hashAlpha = model.hashCode();
        // When – mutate state
        model.setClassName("Beta");
        int hashBeta = model.hashCode();
        // Then
        assertNotEquals(hashAlpha, hashBeta, "Changing the className must affect the hash code");
    }

    @Test
    @DisplayName("hashCode() should differ between null and non‑null className")
    void hashCode_nullVsNonNullClassName() {
        // Given – null className (default)
        int hashNull = model.hashCode();
        // When – set a non‑null value
        model.setClassName("NonNull");
        int hashNonNull = model.hashCode();
        // Then
        assertNotEquals(hashNull, hashNonNull, "A null className and a non‑null className should produce different hash codes");
    }

    @Test
    @DisplayName("hashCode() remains identical on repeated calls when className is null")
    void hashCode_repeatedCallsWithNullClassName() {
        // className is null by default
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "Repeated hashCode() calls with a null className must return the same int");
    }

    @Test
    @DisplayName("hashCode() remains identical on repeated calls when className is non‑null")
    void hashCode_repeatedCallsWithNonNullClassName() {
        model.setClassName("Alpha");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "Repeated hashCode() calls with a non‑null className must return the same int");
    }

    @Test
    @DisplayName("hashCode() reverts to original value when className is set back")
    void hashCode_revertsWhenClassNameRestored() {
        model.setClassName("X");
        int hashA = model.hashCode();
        model.setClassName("Y");
        int hashB = model.hashCode();
        assertNotEquals(hashA, hashB, "Hashes for different className values must differ");
        model.setClassName("X");
        int hashC = model.hashCode();
        assertEquals(hashA, hashC, "Restoring the original className should restore the original hash code");
    }

    @Test
    @DisplayName("hashCode() matches the explicit 31 * super.hashCode() + Objects.hash(className) formula")
    void hashCode_matchesExplicitFormula() throws Exception {
        // Arrange – set a known className (including null case)
        model.setClassName("FormulaTest");
        // Obtain the value that super.hashCode() would return (Model's implementation)
        Method superHashMethod = Model.class.getDeclaredMethod("hashCode");
        superHashMethod.setAccessible(true);
        int superHash = (int) superHashMethod.invoke(model);
        // Expected value according to the method's source code
        int expected = 31 * superHash + Objects.hash(model.getClassName());
        // Act
        int actual = model.hashCode();
        // Assert
        assertEquals(expected, actual, "hashCode() must follow the exact arithmetic defined in the source");
    }

    @ParameterizedTest(name = "hashCode() consistency with {1}")
    @MethodSource("edgeCaseProvider")
    void hashCode_consistencyForSpecialStrings(String className, String description) {
        model.setClassName(className);
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "hashCode() must be stable for " + description);
    }

    @Test
    @DisplayName("hashCode() remains identical on repeated calls after explicit null assignment")
    void hashCode_explicitNullAssignment() {
        // explicit null
        model.setClassName(null);
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "Explicitly setting className to null must not affect hashCode() stability");
    }

    @Test
    @DisplayName("Two identical ComponentModel instances have equal hash codes")
    void hashCode_equalsContractIdenticalObjects() {
        ComponentModel m1 = new ComponentModel();
        ComponentModel m2 = new ComponentModel();
        m1.setClassName("Shared");
        m2.setClassName("Shared");
        assertTrue(m1.equals(m2), "Objects with identical state should be equal");
        assertEquals(m1.hashCode(), m2.hashCode(), "Equal objects must have identical hash codes");
    }

    @Test
    @DisplayName("Two different ComponentModel instances have different hash codes")
    void hashCode_equalsContractDifferentObjects() {
        ComponentModel m1 = new ComponentModel();
        ComponentModel m2 = new ComponentModel();
        m1.setClassName("Alpha");
        m2.setClassName("Beta");
        assertFalse(m1.equals(m2), "Objects with different state should not be equal");
        // Hash codes *should* differ, but the contract only requires they may differ.
        // We assert they are different for the given implementation.
        assertNotEquals(m1.hashCode(), m2.hashCode(), "Different objects are expected to produce different hash codes");
    }
}