package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ParamModel_mirror_Test {

    private ParamModel target;

    private ParamModel source;

    /**
     * Minimal stub that extends {@link Model} but does NOT extend {@link ParamModel}.
     * Used to verify that {@code ParamModel.mirror} throws {@code ClassCastException}
     * when the argument is of an incompatible type.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test.
        target = new ParamModel();
        source = new ParamModel();
        // Initialise the source with distinct values.
        // method inherited from NamedModel
        source.setName("sourceName");
        source.setValue("sourceValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent.
        target = null;
        source = null;
    }

    /**
     * Supplies the arguments for {@link #mirror_successfulCopy}.
     * Two cases:
     *   1. Fully populated source (name & non‑null value)
     *   2. Source with a {@code null} value
     */
    private static Stream<Arguments> successfulCopyProvider() {
        // Case 1: both name and value are non‑null
        ParamModel src1 = new ParamModel();
        src1.setName("original");
        src1.setValue("abc");
        // Case 2: value is null
        ParamModel src2 = new ParamModel();
        src2.setName("original");
        src2.setValue(null);
        return Stream.of(Arguments.of(src1, "original", "abc"), Arguments.of(src2, "original", null));
    }

    @Test
    void mirror_copiesNameAndValueFromSource() {
        // GIVEN – target has different initial state
        target.setName("initialName");
        target.setValue("initialValue");
        // WHEN – invoke the protected mirror method
        target.mirror(source);
        // THEN – both the name (handled by NamedModel) and the value are copied.
        assertEquals(source.getName(), target.getName(), "The name should be copied from the source ParamModel");
        assertEquals(source.getValue(), target.getValue(), "The value should be copied from the source ParamModel");
    }

    @Test
    void mirror_overwritesExistingValues() {
        // GIVEN – target already contains some data
        target.setName("oldName");
        target.setValue("oldValue");
        // WHEN – mirror is called
        target.mirror(source);
        // THEN – old data must be replaced by source data.
        assertEquals("sourceName", target.getName(), "Name should be overwritten by source's name");
        assertEquals("sourceValue", target.getValue(), "Value should be overwritten by source's value");
    }

    /**
     * Parameterized test that verifies the method correctly copies
     * name and value, including the case where the source value is {@code null}.
     */
    @ParameterizedTest(name = "{index} => source = {0}")
    @MethodSource("successfulCopyProvider")
    void mirror_successfulCopy(ParamModel src, String expectedName, String expectedValue) {
        // GIVEN – target starts with different data
        target.setName("differentName");
        target.setValue("differentValue");
        // WHEN – mirror the supplied source
        target.mirror(src);
        // THEN – target should reflect the source's state
        assertEquals(expectedName, target.getName(), "The name should be copied from the source ParamModel");
        assertEquals(expectedValue, target.getValue(), "The value should be copied from the source ParamModel");
    }

    @Test
    void mirror_nullArgument_throwsNullPointerException() {
        // GIVEN – a null source model
        Model nullSource = null;
        // WHEN / THEN – invoking mirror with null should raise NPE
        assertThrows(NullPointerException.class, () -> target.mirror(nullSource), "Calling mirror(null) is expected to throw NullPointerException");
    }

    @Test
    void mirror_invalidType_throwsClassCastException() {
        // GIVEN – a Model implementation that is NOT a ParamModel
        Model invalidModel = new DummyModel();
        // WHEN / THEN – the cast inside mirror should fail with ClassCastException
        assertThrows(ClassCastException.class, () -> target.mirror(invalidModel), "Passing a Model that is not a ParamModel should cause ClassCastException");
    }
}
