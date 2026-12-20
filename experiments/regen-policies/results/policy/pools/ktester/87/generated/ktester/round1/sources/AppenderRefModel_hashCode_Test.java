package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppenderRefModel_hashCode_Test {

    /**
     * Returns the value that {@code super.hashCode()} would produce for the given
     * {@link AppenderRefModel} instance.  The method uses reflection to invoke the
     * {@code hashCode()} implementation declared in {@link Model}, bypassing the
     * overriding implementation in {@link AppenderRefModel}.
     */
    private static int getSuperHash(AppenderRefModel model) throws Exception {
        Method superHashMethod = Model.class.getDeclaredMethod("hashCode");
        superHashMethod.setAccessible(true);
        return (int) superHashMethod.invoke(model);
    }

    /**
     * Supplies a range of {@code ref} values covering the groups described in the
     * JSON test‑case specification.
     */
    private static Stream<Arguments> provideRefValues() {
        return Stream.of(// null handling
        Arguments.of((String) null), // regular non‑null string
        Arguments.of("myAppender"), // empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // long alphanumeric string
        Arguments.of("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"), // Unicode characters
        Arguments.of("προσωπικό"));
    }

    @Test
    void hashCode_isConsistentAcrossMultipleInvocations() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("consistentRef");
        int first = model.hashCode();
        int second = model.hashCode();
        int third = model.hashCode();
        assertEquals(first, second, "hashCode should be consistent across calls");
        assertEquals(first, third, "hashCode should be consistent across calls");
    }

    @Test
    void hashCode_isEqualWhenObjectsAreEqual() {
        AppenderRefModel model1 = new AppenderRefModel();
        model1.setRef("sharedRef");
        AppenderRefModel model2 = new AppenderRefModel();
        model2.setRef("sharedRef");
        // According to the contract, equal objects must have equal hash codes.
        assertTrue(model1.equals(model2), "Objects with the same ref should be equal");
        assertEquals(model1.hashCode(), model2.hashCode(), "Equal objects must return the same hash code");
    }

    @Test
    void hashCode_differsWhenRefDiffers() {
        AppenderRefModel model1 = new AppenderRefModel();
        model1.setRef("refOne");
        AppenderRefModel model2 = new AppenderRefModel();
        model2.setRef("refTwo");
        // They are not equal, so hash codes are allowed to differ.
        assertFalse(model1.equals(model2), "Objects with different refs should not be equal");
        // It's not required that hash codes differ, but a difference is a strong indicator
        // that the hashCode implementation incorporates the field correctly.
        assertNotEquals(model1.hashCode(), model2.hashCode(), "Objects with different refs are expected to have different hash codes");
    }

    @Test
    void hashCode_handlesNullRefGracefully() {
        // ref is null by default
        AppenderRefModel modelWithNull = new AppenderRefModel();
        // ref is null by default
        AppenderRefModel anotherWithNull = new AppenderRefModel();
        // Objects with null refs should be equal according to the equals contract
        // (assuming Model's equals follows the same logic). We focus on hashCode here.
        assertEquals(modelWithNull.hashCode(), anotherWithNull.hashCode(), "Hash codes should be equal when both refs are null");
    }

    // ------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] ref = {0}")
    @MethodSource("provideRefValues")
    @DisplayName("hashCode correctly incorporates various ref values")
    void hashCode_incorporatesRefCorrectly(String ref) throws Exception {
        AppenderRefModel model = new AppenderRefModel();
        // may be null – setRef accepts null
        model.setRef(ref);
        int superHash = getSuperHash(model);
        int expected = (31 * superHash) + Objects.hash(ref);
        int actual = model.hashCode();
        assertEquals(expected, actual, () -> "hashCode should equal (31 * superHash) + Objects.hash(ref) for ref = " + ref);
    }

    // ------------------------------------------------------------------------
    @Test
    @DisplayName("hashCode changes after ref mutation")
    void hashCode_changesAfterRefMutation() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("initialRef");
        int before = model.hashCode();
        model.setRef("modifiedRef");
        int after = model.hashCode();
        assertNotEquals(before, after, "hashCode after setRef(\"modifiedRef\") should differ from the hashCode before mutation");
    }

    // ------------------------------------------------------------------------
    @Test
    @DisplayName("equal objects produce identical hash codes")
    void hashCode_equalObjectsProduceSameHash() {
        AppenderRefModel model1 = new AppenderRefModel();
        model1.setRef("sharedRef");
        AppenderRefModel model2 = new AppenderRefModel();
        model2.setRef("sharedRef");
        assertTrue(model1.equals(model2), "Objects with the same ref should be equal");
        assertEquals(model1.hashCode(), model2.hashCode(), "Equal objects must return the same hash code");
    }

    // ------------------------------------------------------------------------
    @Test
    @DisplayName("different refs lead to different hash codes")
    void hashCode_differentRefsYieldDifferentHash() {
        AppenderRefModel modelA = new AppenderRefModel();
        modelA.setRef("refOne");
        AppenderRefModel modelB = new AppenderRefModel();
        modelB.setRef("refTwo");
        assertFalse(modelA.equals(modelB), "Objects with different refs should not be equal");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Objects with different refs are expected to have different hash codes");
    }

    // ------------------------------------------------------------------------
    @Test
    @DisplayName("hash codes are equal when both refs are null")
    void hashCode_nullRefsProduceEqualHash() {
        // ref defaults to null
        AppenderRefModel modelWithNull = new AppenderRefModel();
        // ref defaults to null
        AppenderRefModel anotherWithNull = new AppenderRefModel();
        assertEquals(modelWithNull.hashCode(), anotherWithNull.hashCode(), "Hash codes should be equal when both refs are null");
    }
}
