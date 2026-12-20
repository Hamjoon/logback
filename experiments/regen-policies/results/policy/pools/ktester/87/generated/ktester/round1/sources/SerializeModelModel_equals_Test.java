package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SerializeModelModel_equals_Test {

    /**
     * Two fresh instances used in most test cases.
     */
    private SerializeModelModel modelA;

    private SerializeModelModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test.
        modelA = new SerializeModelModel();
        modelB = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        modelA = null;
        modelB = null;
    }

    /**
     * Provides the data for {@link #equals_referenceEquality}.
     */
    private static Stream<Arguments> referenceEqualityProvider() {
        SerializeModelModel sameInstance = new SerializeModelModel();
        // No need to set any fields – the shortcut `if (this == o)` must win.
        return Stream.of(Arguments.of(sameInstance, "The argument refers to the same object as 'this' – should return true.", true));
    }

    @Test
    void equals_isReflexive() {
        assertTrue(modelA.equals(modelA), "An object must be equal to itself (reflexivity).");
    }

    @Test
    void equals_returnsFalseWhenComparedWithNull() {
        assertFalse(modelA.equals(null), "An object must not be equal to null.");
    }

    @Test
    void equals_returnsFalseWhenComparedWithDifferentClass() {
        // completely unrelated type
        Object other = new Object();
        assertFalse(modelA.equals(other), "Objects of different runtime classes must not be equal.");
    }

    @Test
    void equals_returnsTrueWhenBothFilePropertiesAreEqual() {
        String filePath = "some/path/to/file.xml";
        modelA.setFile(filePath);
        modelB.setFile(filePath);
        assertTrue(modelA.equals(modelB), "Objects with identical 'file' values should be equal.");
        assertTrue(modelB.equals(modelA), "Equality must be symmetric.");
    }

    @Test
    void equals_returnsFalseWhenFilePropertiesDiffer() {
        modelA.setFile("first/file.xml");
        modelB.setFile("second/file.xml");
        assertFalse(modelA.equals(modelB), "Objects with different 'file' values must not be equal.");
    }

    @Test
    void equals_considersSuperEqualsResult() {
        // The superclass (Model) may implement its own equality logic.
        // To verify that the overridden method respects super.equals,
        // we create two instances that are equal according to Model
        // (the default Object implementation) and then change the
        // subclass state to make them unequal.
        // At this point both objects are freshly created and, assuming
        // Model does not add extra state, super.equals returns true.
        assertTrue(modelA.equals(modelB), "Two fresh instances should be equal before any subclass fields differ.");
        // Introduce a difference only in the subclass field.
        modelA.setFile("only-in-A");
        assertFalse(modelA.equals(modelB), "After diverging the subclass field, equality must be false even if super.equals is true.");
    }

    /* -------------------------------------------------------------
     *  1. Reference Equality (JSON supplied case)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("referenceEqualityProvider")
    void equals_referenceEquality(SerializeModelModel instance, String description, boolean expected) {
        // The argument is the same instance as the receiver.
        boolean actual = instance.equals(instance);
        assertEquals(expected, actual, description);
    }
}