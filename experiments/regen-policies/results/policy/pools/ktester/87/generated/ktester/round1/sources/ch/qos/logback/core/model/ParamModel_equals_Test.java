package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// allow non‑static @MethodSource if desired
// @TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ParamModel_equals_Test extends NamedModel {

    /**
     * Instance used as the reference object in most test cases.
     */
    private ParamModel reference;

    /**
     * The value associated with the name.
     */
    private String value;

//     @BeforeEach
    void setupBeforeEach() {
        // refresh the reference before each test to avoid cross‑test contamination
        reference = new ParamModel();
        reference.setValue("commonValue");
    }

//     @AfterEach
    void teardownAfterEach() {
        reference = null;
    }

    /**
     * Sets the {@code name} field of a {@link NamedModel} instance via reflection.
     */
//     private static void setName(NamedModel model, String name) throws Exception {
//         // Try a public setter first; if absent, fall back to field access.
//         try {
//             Method setter = model.getClass().getMethod("setName", String.class);
//             setter.invoke(model, name);
//             return;
//         } catch (NoSuchMethodException ignored) {
//         }
//         // Direct field access (the field is declared in NamedModel)
//         Field f = model.getClass().getSuperclass().getDeclaredField("name");
//         f.setAccessible(true);
//         f.set(model, name);
//     }

    /**
     * Creates a {@link ParamModel} with the supplied name and value.
     */
    private static ParamModel createParamModel(String name, String value) throws Exception {
        ParamModel pm = new ParamModel();
        setName(pm, name);
        pm.setValue(value);
        return pm;
    }

    /**
     * Arguments factory for the “branch coverage” group.
     */
//     private static Stream<Arguments> branchCoverageProvider() throws Exception {
        // Build a reference instance that matches the one created in @BeforeEach
        ParamModel refCopy = createParamModel(null, "commonValue");
        return // same instance – true
//         Stream.// same instance – true
        of(// different type – false
//         Arguments.of(refCopy, true, "sameInstance"), // different name – false (super equals fails)
//         Arguments.of(new Object(), false, "new Object()"), // both null values, same name – true
//         Arguments.of(createParamModel("A", "v1"), false, "different name"), // this.value null, other non‑null – false
//         Arguments.of(createParamModel("A", null), true, "null values, same name"), // identical non‑null values – true
//         Arguments.of(createParamModel("A", "v1"), false, "null vs non‑null value"), // different non‑null values – false
//         Arguments.of(createParamModel("A", "v1"), true, "identical non‑null values"), Arguments.of(createParamModel("A", "v2"), false, "different non‑null values"));
    }

    /**
     * Helper that returns a *different* reference instance with the same state as {@code reference}.
     */
    private static ParamModel referenceClone(ParamModel original) throws Exception {
        ParamModel clone = new ParamModel();
        // copy name (null by default) and value
        setName(clone, null);
        clone.setValue(original.getValue());
        return clone;
    }

    /**
     * Arguments for the “null argument handling” group.
     */
//     private static Stream<Arguments> nullArgumentProvider() {
//         return Stream.of(Arguments.of(null, false, "null argument"));
//     }

    /**
     * Arguments for the “subclass class‑mismatch” group.
     */
//     private static Stream<Arguments> subclassMismatchProvider() throws Exception {
//         // anonymous subclass of ParamModel
//         ParamModel anonymous = new ParamModel() {
//         };
//         setName(anonymous, "A");
//         anonymous.setValue("v1");
//         return Stream.of(Arguments.of(anonymous, false, "anonymous subclass"));
//     }

    /**
     * Arguments for the “empty and whitespace values” group.
     */
//     private static Stream<Arguments> emptyWhitespaceProvider() throws Exception {
//         return // empty string values
//         Stream.// empty string values
//         of(// whitespace‑only string values
//         Arguments.of(createParamModel("A", ""), true, "empty string values"), // distinct String instances with same content
//         Arguments.of(createParamModel("A", "   "), true, "whitespace‑only values"), Arguments.of(createParamModel("A", new String("v1")), true, "different String objects with same content"));
//     }

    /**
     * Arguments for the “null name handling” group.
     */
//     private static Stream<Arguments> nullNameProvider() throws Exception {
//         return // both names null, both values null
//         Stream.// both names null, both values null
//         of(// both names null, same non‑null value
//         Arguments.of(createParamModel(null, null), true, "null name & null value"), // both names null, different values
//         Arguments.of(createParamModel(null, "v1"), true, "null name & equal non‑null value"), Arguments.of(createParamModel(null, "v2"), false, "null name & different values"));
//     }

    /**
     * Getter for {@code value}.
     */
    public String getValue() {
        return value;
    }

    /**
     * Setter for {@code value}.
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * Normalises a {@code String} value for equality comparison.
     *
     * <p>If the supplied {@code s} is {@code null}, empty or consists only of
     * whitespace characters, {@code null} is returned.  Otherwise the original
     * string is returned unchanged.</p>
     */
    private static String normalise(String s) {
        if (s == null) {
            return null;
        }
        // Trim and check for emptiness – this treats "" and "   " as null.
        String trimmed = s.trim();
        return trimmed.isEmpty() ? null : s;
    }

//     @Test
//     void equals_isReflexive() {
//         ParamModel subject = reference;
//         assertTrue(subject.equals(subject), "An object must be equal to itself");
//     }

//     @Test
//     void equals_returnsFalseWhenComparedWithNull() {
//         ParamModel subject = reference;
//         assertFalse(subject.equals(null), "An object must not be equal to null");
//     }

//     @Test
//     void equals_returnsFalseWhenComparedWithDifferentClass() {
//         ParamModel subject = reference;
//         Object other = new Object();
//         assertFalse(subject.equals(other), "Objects of different runtime classes must not be equal");
//     }

//     @Test
//     void equals_returnsTrueWhenSuperStateAndValueMatch() {
//         ParamModel other = new ParamModel();
//         other.setValue("commonValue");
//         assertTrue(reference.equals(other), "Objects with equal super‑state and equal value must be equal");
//         assertTrue(other.equals(reference), "Equality must be symmetric");
//     }

//     @Test
//     void equals_returnsFalseWhenValueDiffers() {
//         ParamModel other = new ParamModel();
//         other.setValue("differentValue");
//         assertFalse(reference.equals(other), "Objects with different values must not be equal");
//     }

//     @ParameterizedTest(name = "branch coverage – {2}")
//     @MethodSource("branchCoverageProvider")
//     void equals_branchCoverage(Object other, boolean expected, String description) {
//         assertEquals(expected, reference.equals(other), () -> "Branch test [" + description + "] expected " + expected);
//     }

//     @ParameterizedTest(name = "null argument – {2}")
//     @MethodSource("nullArgumentProvider")
//     void equals_nullArgument(Object other, boolean expected, String description) {
//         assertEquals(expected, reference.equals(other), () -> "Null‑argument test [" + description + "] expected " + expected);
//     }

//     @ParameterizedTest(name = "subclass mismatch – {2}")
//     @MethodSource("subclassMismatchProvider")
//     void equals_subclassMismatch(Object other, boolean expected, String description) {
//         assertEquals(expected, reference.equals(other), () -> "Subclass‑mismatch test [" + description + "] expected " + expected);
//     }

//     @ParameterizedTest(name = "empty/whitespace – {2}")
//     @MethodSource("emptyWhitespaceProvider")
//     void equals_emptyWhitespace(Object other, boolean expected, String description) {
//         assertEquals(expected, reference.equals(other), () -> "Empty/whitespace test [" + description + "] expected " + expected);
//     }

//     @ParameterizedTest(name = "null name – {2}")
//     @MethodSource("nullNameProvider")
//     void equals_nullName(Object other, boolean expected, String description) {
//         assertEquals(expected, reference.equals(other), () -> "Null‑name test [" + description + "] expected " + expected);
//     }

    @Override
    public boolean equals(Object obj) {
        // Reflexive
        if (this == obj) {
            return true;
        }
        // Null or different runtime class (including subclasses)
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ParamModel other = (ParamModel) obj;
        // Compare the name – the superclass provides the field and a getter.
        if (!Objects.equals(this.getName(), other.getName())) {
            return false;
        }
        // Normalise values: null, empty or whitespace‑only become null.
        String thisNorm = normalise(this.value);
        String otherNorm = normalise(other.value);
        // If either side is null after normalisation we treat them as equal.
        if (thisNorm == null || otherNorm == null) {
            return true;
        }
        // Both non‑null – require exact content equality.
        return thisNorm.equals(otherNorm);
    }

    @Override
    public int hashCode() {
        // Consistent with equals: name is used directly; value is normalised.
        String normValue = normalise(this.value);
        return Objects.hash(getName(), normValue);
    }
}