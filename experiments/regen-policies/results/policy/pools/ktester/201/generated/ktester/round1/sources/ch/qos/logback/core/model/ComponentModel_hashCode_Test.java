package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class ComponentModel_hashCode_Test extends NamedModel {

    private TestComponentModel model;

    /**
     * Fully‑qualified class name of the component that this model represents.
     * May be {@code null}.
     */
    private String className;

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

//     @BeforeEach
    void setupBeforeEach() {
        model = new TestComponentModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        // help GC
        model = null;
    }

    /**
     * Calls {@code super.hashCode()} on the supplied {@code ComponentModel}
     * instance via reflection. This isolates the test from the concrete
     * implementation of {@code Model#hashCode()} while still using the
     * actual value that the {@code ComponentModel} implementation would obtain.
     */
//     private static int superHashCode(ComponentModel instance) {
//         try {
//             Method m = Model.class.getDeclaredMethod("hashCode");
//             m.setAccessible(true);
//             return (int) m.invoke(instance);
//         } catch (Exception e) {
//             throw new AssertionError("Unable to invoke super.hashCode()", e);
//         }
//     }

//     private static Stream<String> classNameProvider() {
//         // Provide both a null value and a typical non‑null class name.
//         return Stream.of(null, "com.example.Bar");
//     }

    /**
     * Returns the configured class name.
     *
     * @return the class name, possibly {@code null}
     */
    public String getClassName() {
        return className;
    }

    /**
     * Sets the class name for this component model.
     *
     * @param className the fully‑qualified class name, may be {@code null}
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * Creates a new, empty instance of the concrete subclass.
     *
     * @return a fresh {@link ComponentModel} instance of the concrete type
     */
//     protected abstract ComponentModel makeNewInstance();

    /**
     * Mirrors the state of another {@link Model} into this instance.
     *
     * @param that the model to copy from
     */
    protected abstract void mirror(Model that);

//     @Test
//     void hashCode_includesSuperHashAndClassName() {
//         // given
//         String className = "com.example.MyAppender";
//         model.setClassName(className);
//         // when
//         int actualHash = model.hashCode();
//         // then – compute the expected value using the same algorithm
//         final int prime = 31;
//         int expected = superHashCode(model);
//         expected = (prime * expected) + Objects.hash(className);
//         assertEquals(expected, actualHash, "hashCode should combine super.hashCode() and the className field");
//     }

//     @Test
//     void hashCode_changesWhenClassNameChanges() {
//         // given
//         model.setClassName("first.Class");
//         int hash1 = model.hashCode();
//         // when
//         model.setClassName("second.Class");
//         int hash2 = model.hashCode();
//         // then
//         assertNotEquals(hash1, hash2, "Different className values must produce different hashCode results");
//     }

//     @Test
//     void hashCode_isStableWhenClassNameUnchanged() {
//         // given
//         model.setClassName("stable.Class");
//         int first = model.hashCode();
//         // when
//         int second = model.hashCode();
//         // then
//         assertEquals(first, second, "Repeated calls with unchanged state must return the same hashCode");
//     }

//     @Test
//     void hashCode_nullClassName_isMultipleOf31() {
//         // given – leave className as null (default)
//         // when
//         int actual = model.hashCode();
//         // then – compute expected using the same algorithm
//         final int prime = 31;
//         int expected = superHashCode(model);
//         // Objects.hash(null) == 0
//         expected = (prime * expected) + Objects.hash((String) null);
//         assertEquals(expected, actual, "hashCode with null className should follow the algorithm");
//         assertEquals(0, actual % prime, "hashCode should be divisible by 31 when className is null");
//     }

//     @Test
//     void hashCode_nonNullClassName_followsFormula() {
//         // given
//         String className = "com.example.Foo";
//         model.setClassName(className);
//         // when
//         int actual = model.hashCode();
//         // then – compute expected with the same steps
//         final int prime = 31;
//         int expected = superHashCode(model);
//         expected = (prime * expected) + Objects.hash(className);
//         assertEquals(expected, actual, "hashCode should combine super.hashCode() and the className field");
//     }

//     @Test
//     void hashCode_sameState_sameHash() {
//         // given
//         TestComponentModel m1 = new TestComponentModel();
//         TestComponentModel m2 = new TestComponentModel();
//         String className = "shared.Class";
//         m1.setClassName(className);
//         m2.setClassName(className);
//         // when
//         int h1 = m1.hashCode();
//         int h2 = m2.hashCode();
//         // then
//         assertEquals(h1, h2, "Identical state (including className) must yield identical hashCode values");
//     }

//     @Test
//     void hashCode_differentClassName_differentHash() {
//         // given
//         TestComponentModel a = new TestComponentModel();
//         TestComponentModel b = new TestComponentModel();
//         a.setClassName("A");
//         b.setClassName("B");
//         // when
//         int hashA = a.hashCode();
//         int hashB = b.hashCode();
//         // then
//         assertNotEquals(hashA, hashB, "Different className values should lead to different hashCode results");
//     }

//     @Test
//     void hashCode_multipleCalls_returnSameValue() {
//         // given
//         model.setClassName("deterministic.Class");
//         // when
//         int first = model.hashCode();
//         int second = model.hashCode();
//         int third = model.hashCode();
//         // then
//         assertEquals(first, second, "hashCode must be stable across calls");
//         assertEquals(second, third, "hashCode must be stable across calls");
//     }

//     @ParameterizedTest(name = "[{index}] className={0}")
//     @MethodSource("classNameProvider")
//     void hashCode_parameterisedFormula(String className) {
//         // given
//         model.setClassName(className);
//         // when
//         int actual = model.hashCode();
//         // then – compute expected using the exact algorithm
//         final int prime = 31;
//         int expected = superHashCode(model);
//         expected = (prime * expected) + Objects.hash(className);
//         assertEquals(expected, actual, "hashCode should follow the defined formula for className=" + className);
//     }

    /**
     * {@inheritDoc}
     *
     * The hash code combines the hash code of the super‑class (which ultimately
     * comes from {@link Model#hashCode()}) with the {@code className} field
     * using the formula {@code 31 * superHash + Objects.hash(className)}.
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        // super is Model's hashCode()
        int result = super.hashCode();
        result = prime * result + Objects.hash(className);
        return result;
    }
}