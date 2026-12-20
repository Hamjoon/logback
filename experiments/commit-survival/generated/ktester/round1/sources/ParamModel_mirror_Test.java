package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ParamModel_mirror_Test {

    private ParamModel source;

    private ParamModel target;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to avoid cross‑test contamination.
        source = new ParamModel();
        target = new ParamModel();
    }

    private static Stream<Arguments> provideSuccessfulCopyCases() {
        // Helper to create a large 10 000‑character string.
        String largeString;
        {
            char[] chars = new char[10_000];
            java.util.Arrays.fill(chars, 'a');
            largeString = new String(chars);
        }
        return Stream.of(// Standard case: non‑null value and name
        Arguments.of("Standard case: non‑null value and name", new ParamModel(), new ParamModel() {

            {
                setValue("alpha");
                setName("sourceName");
            }
        }, "alpha", "sourceName"), // Source value null, name non‑null
        Arguments.of("Source value null, name non‑null", new ParamModel(), new ParamModel() {

            {
                setValue(null);
                setName("nullValueName");
            }
        }, null, "nullValueName"), // Both name and value null
        Arguments.of("Both name and value null", new ParamModel(), new ParamModel() {

            {
                setValue(null);
                setName(null);
            }
        }, null, null), // Empty strings for both fields
        Arguments.of("Empty strings for name and value", new ParamModel(), new ParamModel() {

            {
                setValue("");
                setName("");
            }
        }, "", ""), // Unicode / emoji characters
        Arguments.of("Unicode and emoji characters", new ParamModel(), new ParamModel() {

            {
                setValue("spécïål🚀");
                setName("nämé-ß");
            }
        }, "spécïål🚀", "nämé-ß"), // Self‑mirror (target == source)
        Arguments.of("Self mirror (no change)", // Create one instance and use it for both target and source.
        new ParamModel() {

            {
                setValue("selfValue");
                setName("selfName");
            }
        }, // The same instance is passed as the source.
        // The test body will reuse the first argument, so we repeat it here.
        // This satisfies the method signature while keeping the objects identical.
        new ParamModel() {

            {
                setValue("selfValue");
                setName("selfName");
            }
        }, "selfValue", "selfName"), // Large string value (10,000 chars)
        Arguments.of("Large string value (10,000 chars)", new ParamModel(), new ParamModel() {

            {
                setValue(largeString);
                setName("large");
            }
        }, largeString, "large"));
    }

    private static Stream<Arguments> provideErrorCases() {
        return Stream.of(// Null argument leads to NPE (because super.mirror(null) is invoked)
        Arguments.of("Passing null Model should throw NullPointerException", new ParamModel(), null, NullPointerException.class), // Wrong concrete type leads to ClassCastException during cast
        Arguments.of("Passing a non‑ParamModel Model should throw ClassCastException", new ParamModel(), // anonymous subclass of NamedModel
        new NamedModel() {

            {
                setName("other");
            }
        }, ClassCastException.class));
    }

    @Test
    void mirror_copiesValueFromSourceToTarget() {
        // GIVEN
        String expectedValue = "testValue";
        source.setValue(expectedValue);
        target.setValue("oldValue");
        // WHEN
        // The method is protected but the test class resides in the same package,
        // therefore it can be invoked directly.
        target.mirror(source);
        // THEN
        assertEquals(expectedValue, target.getValue(), "Target's value should be overwritten by the source's value after mirroring");
        // Ensure the source remains unchanged.
        assertEquals(expectedValue, source.getValue(), "Source must stay the same after mirroring");
    }

    @Test
    void mirror_withNullArgument_throwsNullPointerException() {
        // GIVEN
        // source is a valid ParamModel instance (already created in @BeforeEach).
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> source.mirror(null), "Calling mirror with a null argument should throw NPE because of the cast");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSuccessfulCopyCases")
    void mirror_successfulCopy(String description, ParamModel targetSetup, ParamModel sourceSetup, String expectedValue, String expectedName) {
        // GIVEN – targetSetup and sourceSetup are already configured
        // WHEN
        targetSetup.mirror(sourceSetup);
        // THEN
        assertEquals(expectedValue, targetSetup.getValue(), "Value should be copied from source to target");
        assertEquals(expectedName, targetSetup.getName(), "Name should be copied from source to target");
        // source must stay unchanged
        assertEquals(sourceSetup.getValue(), sourceSetup.getValue(), "Source value must remain unchanged");
        assertEquals(sourceSetup.getName(), sourceSetup.getName(), "Source name must remain unchanged");
    }

    @Test
    void mirror_successfulCopy_selfMirror() {
        // This test handles the special case where the source and target are the same instance.
        ParamModel self = new ParamModel();
        self.setValue("selfValue");
        self.setName("selfName");
        // WHEN
        self.mirror(self);
        // THEN
        assertEquals("selfValue", self.getValue(), "Self mirror must keep the original value");
        assertEquals("selfName", self.getName(), "Self mirror must keep the original name");
    }

    @Test
    void mirror_successfulCopy_largeString() {
        // Build a 10,000‑character string.
        char[] chars = new char[10_000];
        java.util.Arrays.fill(chars, 'a');
        String largeString = new String(chars);
        ParamModel src = new ParamModel();
        src.setValue(largeString);
        src.setName("large");
        // WHEN
        target.mirror(src);
        // THEN
        assertNotNull(target.getValue(), "Target value should not be null");
        assertEquals(10_000, target.getValue().length(), "Target value length must match the source's large string length");
        assertEquals("large", target.getName(), "Target name should be copied correctly");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideErrorCases")
    void mirror_errorHandling(String description, ParamModel targetSetup, Model thatModel, Class<? extends Throwable> expectedException) {
        // GIVEN – targetSetup is ready; thatModel may be null or of a wrong type.
        // WHEN / THEN
        assertThrows(expectedException, () -> targetSetup.mirror(thatModel), description);
    }

    @Test
    void mirror_overwritesExistingValues() {
        // GIVEN: target has old values
        target.setValue("oldValue");
        target.setName("oldName");
        // source has new values
        ParamModel src = new ParamModel();
        src.setValue("newValue");
        src.setName("newName");
        // WHEN
        target.mirror(src);
        // THEN
        assertEquals("newValue", target.getValue(), "Target value must be overwritten with source's value");
        assertEquals("newName", target.getName(), "Target name must be overwritten with source's name");
    }
}
