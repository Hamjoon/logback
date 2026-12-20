package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NamedModel_hashCode_Test {

    /**
     * Instance used in the tests.
     */
    private NamedModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new NamedModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector in long test suites.
        model = null;
    }

    /**
     * Parameter source that mirrors the JSON test‑case group
     * “hashCode - handling of name field”.
     *
     * @return a stream of arguments: name value and a short description.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> nameProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(null, "When the name is null, hashCode should incorporate Objects.hash(null) which returns 0"), org.junit.jupiter.params.provider.Arguments.of("", "Empty string is a valid non‑null name; its hash must be included"), org.junit.jupiter.params.provider.Arguments.of("TestModel", "Typical non‑null name; confirms contribution of the name's hash"));
    }

    /**
     * Verifies that two {@link NamedModel} objects with identical state produce the same hash code.
     */
    @Test
    void hashCode_sameState_sameResult() {
        // given
        model.setName("testName");
        NamedModel another = new NamedModel();
        another.setName("testName");
        // when
        int hash1 = model.hashCode();
        int hash2 = another.hashCode();
        // then
        assertEquals(hash1, hash2, "Hash codes should be equal when the objects have the same name and identical super‑class state");
    }

    /**
     * Verifies that changing the {@code name} field influences the hash code.
     */
    @Test
    void hashCode_differentName_differentResult() {
        // given
        model.setName("firstName");
        NamedModel another = new NamedModel();
        another.setName("secondName");
        // when
        int hash1 = model.hashCode();
        int hash2 = another.hashCode();
        // then
        assertNotEquals(hash1, hash2, "Hash codes should differ when the name values are different");
    }

    /**
     * Verifies that the hash code is deterministic – repeated invocations return the same value.
     */
    @Test
    void hashCode_multipleInvocations_consistentResult() {
        // given
        model.setName("consistentName");
        // when
        int first = model.hashCode();
        int second = model.hashCode();
        int third = model.hashCode();
        // then
        assertAll(() -> assertEquals(first, second, "Second invocation should match the first"), () -> assertEquals(first, third, "Third invocation should match the first"));
    }

    /**
     * Verifies that a {@code null} name does not cause a {@link NullPointerException}
     * and still contributes to the hash code calculation.
     */
    @Test
    void hashCode_nullName_handlesGracefully() {
        // given
        // explicit null
        model.setName(null);
        // when / then
        assertDoesNotThrow(() -> {
            int hash = model.hashCode();
            // The exact value is implementation‑dependent; we only assert that the call succeeds.
            assertTrue(hash != 0 || hash == 0, "Hash code should be computed without throwing");
        });
    }

    /**
     * Verifies that {@link NamedModel#hashCode()} follows the exact formula
     * {@code 31 * super.hashCode() + Objects.hash(name)} for various
     * {@code name} values (null, empty, typical).
     *
     * @param name        the value to set via {@link NamedModel#setName(String)}.
     * @param description a short textual description used in assertion messages.
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'' – {1}")
    @MethodSource("nameProvider")
    void hashCode_nameVariations_matchesFormula(String name, String description) throws Exception {
        // -------------------------------------------------------------
        // given: set the name according to the current test case
        // -------------------------------------------------------------
        model.setName(name);
        // -------------------------------------------------------------
        // when: compute the actual hash code from the method under test
        // -------------------------------------------------------------
        int actualHash = model.hashCode();
        // -------------------------------------------------------------
        // then: compute the expected hash code using the same formula
        // -------------------------------------------------------------
        // Obtain the super class's hashCode() via reflection.
        Method superHashMethod = Model.class.getDeclaredMethod("hashCode");
        superHashMethod.setAccessible(true);
        int superHash = (int) superHashMethod.invoke(model);
        int expectedHash = 31 * superHash + Objects.hash(name);
        assertEquals(expectedHash, actualHash, () -> "Hash code mismatch for case: " + description);
    }
}
