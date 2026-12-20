package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ComponentModel_hashCode_Test {

    private TestComponentModel model;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestComponentModel extends ComponentModel {

        @Override
        public boolean equals(Object obj) {
            // Minimal implementation – not needed for hashCode tests.
            return this == obj;
        }

        @Override
        protected ComponentModel makeNewInstance() {
            return new TestComponentModel();
        }

        @Override
        protected void mirror(Model that) {
            // No‑op for test purposes.
        }

        @Override
        public String toString() {
            return "TestComponentModel";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        model = new TestComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC
        model = null;
    }

    /**
     * Calls {@code super.hashCode()} on the supplied {@code ComponentModel}
     * instance via reflection.  This isolates the test from the concrete
     * implementation of {@code Model#hashCode()} while still using the
     * actual value that the {@code ComponentModel} implementation would obtain.
     */
    private static int superHashCode(ComponentModel instance) {
        try {
            // The direct super class of ComponentModel is Model.
            // We obtain the Method object for Model#hashCode() and invoke it.
            java.lang.reflect.Method m = Model.class.getDeclaredMethod("hashCode");
            m.setAccessible(true);
            return (int) m.invoke(instance);
        } catch (Exception e) {
            throw new AssertionError("Unable to invoke super.hashCode()", e);
        }
    }

    private static Stream<String> classNameProvider() {
        return Stream.of(// case where className is null
        null, // a typical non‑null value
        "com.example.Bar");
    }

    @Test
    void hashCode_includesSuperHashAndClassName() {
        // given
        String className = "com.example.MyAppender";
        model.setClassName(className);
        // when
        int actualHash = model.hashCode();
        // then – compute the expected value using the same algorithm
        final int prime = 31;
        int expected = superHashCode(model);
        expected = (prime * expected) + Objects.hash(className);
        assertEquals(expected, actualHash, "hashCode should combine super.hashCode() and the className field");
    }

    @Test
    void hashCode_changesWhenClassNameChanges() {
        // given
        model.setClassName("first.Class");
        int hash1 = model.hashCode();
        // when
        model.setClassName("second.Class");
        int hash2 = model.hashCode();
        // then
        assertNotEquals(hash1, hash2, "Different className values must produce different hashCode results");
    }

    @Test
    void hashCode_isStableWhenClassNameUnchanged() {
        // given
        model.setClassName("stable.Class");
        int first = model.hashCode();
        // when
        int second = model.hashCode();
        // then
        assertEquals(first, second, "Repeated calls with unchanged state must return the same hashCode");
    }

    /**
     * Verify that when {@code className} is {@code null} the computed hashCode
     * equals {@code 31 * super.hashCode()} and therefore is a multiple of 31.
     */
    @Test
    void hashCode_nullClassName_isMultipleOf31() {
        // given – leave className as null (default)
        // when
        int actual = model.hashCode();
        // then – compute expected using the same algorithm
        final int prime = 31;
        int expected = superHashCode(model);
        // Objects.hash(null) == 0
        expected = (prime * expected) + Objects.hash((String) null);
        assertEquals(expected, actual, "hashCode with null className should follow the algorithm");
        assertEquals(0, actual % prime, "hashCode should be divisible by 31 when className is null");
    }

    /**
     * Verify that a non‑null {@code className} participates in the hash code
     * according to the implementation formula:
     * <pre>
     *   result = 31 * superHash + Objects.hash(className)
     * </pre>
     */
    @Test
    void hashCode_nonNullClassName_followsFormula() {
        // given
        String className = "com.example.Foo";
        model.setClassName(className);
        // when
        int actual = model.hashCode();
        // then – compute expected with the same steps
        final int prime = 31;
        int expected = superHashCode(model);
        expected = (prime * expected) + Objects.hash(className);
        assertEquals(expected, actual, "hashCode should combine super.hashCode() and the className field");
    }

    /**
     * Two distinct instances with identical {@code className} and identical
     * {@code Model} state must produce the same hash code.
     */
    @Test
    void hashCode_sameState_sameHash() {
        // given
        TestComponentModel m1 = new TestComponentModel();
        TestComponentModel m2 = new TestComponentModel();
        String className = "shared.Class";
        m1.setClassName(className);
        m2.setClassName(className);
        // when
        int h1 = m1.hashCode();
        int h2 = m2.hashCode();
        // then
        assertEquals(h1, h2, "Identical state (including className) must yield identical hashCode values");
    }

    /**
     * Instances that differ only in {@code className} should (in the vast majority
     * of cases) produce different hash codes, demonstrating that the field
     * influences the result.
     */
    @Test
    void hashCode_differentClassName_differentHash() {
        // given
        TestComponentModel a = new TestComponentModel();
        TestComponentModel b = new TestComponentModel();
        a.setClassName("A");
        b.setClassName("B");
        // when
        int hashA = a.hashCode();
        int hashB = b.hashCode();
        // then
        assertNotEquals(hashA, hashB, "Different className values should lead to different hashCode results");
    }

    /**
     * Repeated invocations on the same instance must return the same integer,
     * confirming the determinism of {@code hashCode()}.
     */
    @Test
    void hashCode_multipleCalls_returnSameValue() {
        // given
        model.setClassName("deterministic.Class");
        // when
        int first = model.hashCode();
        int second = model.hashCode();
        int third = model.hashCode();
        // then
        assertEquals(first, second, "hashCode must be stable across calls");
        assertEquals(second, third, "hashCode must be stable across calls");
    }

    /**
     * Parameterised version that checks the formula for both {@code null}
     * and a concrete class name.  This demonstrates the same logic as the
     * two explicit tests above but in a compact form.
     */
    @ParameterizedTest(name = "[{index}] className={0}")
    @MethodSource("classNameProvider")
    void hashCode_parameterisedFormula(String className) {
        // given
        model.setClassName(className);
        // when
        int actual = model.hashCode();
        // then – compute expected using the exact algorithm
        final int prime = 31;
        int expected = superHashCode(model);
        expected = (prime * expected) + Objects.hash(className);
        assertEquals(expected, actual, "hashCode should follow the defined formula for className=" + className);
    }
}
