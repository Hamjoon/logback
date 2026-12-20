package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;

class PropertyModel_equals_Test {

    private PropertyModel modelA;

    private PropertyModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        modelA = new PropertyModel();
        modelB = new PropertyModel();
        // Initialise with identical values – this is the baseline for the
        // "all fields equal" scenario.
        modelA.setFile("config.xml");
        modelA.setResource("classpath:myresource");
        modelA.setScopeStr("context");
        modelA.setValue("someValue");
        modelB.setFile("config.xml");
        modelB.setResource("classpath:myresource");
        modelB.setScopeStr("context");
        modelB.setValue("someValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        modelA = null;
        modelB = null;
    }

    /**
     * Copies all mutable fields from {@code src} to {@code dest}.
     */
    private static void copyValues(PropertyModel src, PropertyModel dest) {
        dest.setFile(src.getFile());
        dest.setResource(src.getResource());
        dest.setScopeStr(src.getScopeStr());
        dest.setValue(src.getValue());
    }

    /**
     * Provides a mutator for each mutable field of {@link PropertyModel}.
     * The mutator changes the field to a value that is guaranteed to differ
     * from the baseline value set in {@link #setupBeforeEach()}.
     */
    private static Stream<Arguments> differentFieldProvider() {
        return Stream.of(Arguments.of("file", (Consumer<PropertyModel>) m -> m.setFile("different.xml")), Arguments.of("resource", (Consumer<PropertyModel>) m -> m.setResource("classpath:otherresource")), Arguments.of("scopeStr", (Consumer<PropertyModel>) m -> m.setScopeStr("differentScope")), Arguments.of("value", (Consumer<PropertyModel>) m -> m.setValue("differentValue")));
    }

    @Test
    void equals_isReflexive() {
        // given
        PropertyModel subject = modelA;
        // when / then
        assertTrue(subject.equals(subject), "An object must be equal to itself (reflexivity)");
    }

    @Test
    void equals_returnsFalseWhenComparedWithNull() {
        // given
        PropertyModel subject = modelA;
        // when / then
        assertFalse(subject.equals(null), "An object must not be equal to null");
    }

    @Test
    void equals_returnsFalseWhenComparedWithDifferentClass() {
        // given
        PropertyModel subject = modelA;
        Object other = new Object();
        // when / then
        assertFalse(subject.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equals_returnsTrueWhenAllFieldsMatch() {
        // given
        PropertyModel a = modelA;
        PropertyModel b = modelB;
        // when / then
        assertTrue(a.equals(b), "Objects with identical field values must be equal");
        assertTrue(b.equals(a), "Equality must be symmetric");
    }

    @Test
    void equals_returnsFalseWhenFileDiffers() {
        // given
        PropertyModel a = modelA;
        PropertyModel b = modelB;
        b.setFile("different.xml");
        // when / then
        assertFalse(a.equals(b), "Objects with different 'file' values must not be equal");
    }

    @Test
    void equals_returnsFalseWhenResourceDiffers() {
        // given
        PropertyModel a = modelA;
        PropertyModel b = modelB;
        b.setResource("classpath:otherresource");
        // when / then
        assertFalse(a.equals(b), "Objects with different 'resource' values must not be equal");
    }

    @Test
    void equals_returnsFalseWhenScopeStrDiffers() {
        // given
        PropertyModel a = modelA;
        PropertyModel b = modelB;
        b.setScopeStr("differentScope");
        // when / then
        assertFalse(a.equals(b), "Objects with different 'scopeStr' values must not be equal");
    }

    @Test
    void equals_returnsFalseWhenValueDiffers() {
        // given
        PropertyModel a = modelA;
        PropertyModel b = modelB;
        b.setValue("differentValue");
        // when / then
        assertFalse(a.equals(b), "Objects with different 'value' values must not be equal");
    }

    @ParameterizedTest(name = "field ''{0}'' differs")
    @MethodSource("differentFieldProvider")
    void equals_returnsFalseWhenAnySingleFieldDiffers(String fieldName, Consumer<PropertyModel> mutator) {
        // given – a fresh copy of the baseline model
        PropertyModel a = modelA;
        PropertyModel b = new PropertyModel();
        copyValues(modelA, b);
        // mutate exactly one field
        mutator.accept(b);
        // when / then
        assertFalse(a.equals(b), () -> "Objects with different '" + fieldName + "' values must not be equal");
    }
}
