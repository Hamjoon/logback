import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NamedModel_mirror_Test {

//     private NamedModel source;

//     private NamedModel target;

    /**
     * Simple subclass used in one of the parameterised scenarios.
     */
//     static class SpecialNamedModel extends NamedModel {
        // No additional behaviour needed – used in one of the parameterised scenarios
    }

    // No additional behaviour needed – used in one of the parameterised scenarios
    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test
//         source = new NamedModel();
//         target = new NamedModel();
        // Initialise the source with a distinct name – individual tests may override it
        source.setName("original-name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        source = null;
        target = null;
    }

    /**
     * Supplies successful mirroring scenarios.
     *
     * Each {@link Arguments} consists of:
     * <ol>
     *   <li>the source {@link Model} (always a {@code NamedModel} or subclass)</li>
     *   <li>initial name of the target before mirroring</li>
     *   <li>expected name of the target after mirroring</li>
     *   <li>a short description for the test name</li>
     * </ol>
     */
//     private static Stream<Arguments> provideSuccessfulMirrorScenarios() {
//         // Helper to create a NamedModel with a given name (including null)
//         Function<String, NamedModel> namedModelFactory = name -> {
//             NamedModel m = new NamedModel();
//             m.setName(name);
//             return m;
//         };
//         String longString = "L".repeat(10_000);
//         return Stream.of(// Standard case – non‑null name
//         arguments(namedModelFactory.apply("Alpha"), "different-name", "Alpha", "Standard case: source name = \"Alpha\""), // Edge case – source name is null
//         arguments(namedModelFactory.apply(null), "some-name", null, "Source name is null – target name should become null"), // Empty‑string case
//         arguments(namedModelFactory.apply(""), "prev", "", "Empty string should be copied as‑is"), // Very long string case
//         arguments(namedModelFactory.apply(longString), "short", longString, "Long string (10,000 chars) should be copied without truncation"), // Overwrite case – target initially has a different name
//         arguments(namedModelFactory.apply("Beta"), "Alpha", "Beta", "Target name overwritten from \"Alpha\" to \"Beta\""), // Subclass case – a subclass of NamedModel
//         arguments(new SpecialNamedModel() {
// 
//             {
//                 setName("Gamma");
//             }
//         }, "any", "Gamma", "Subclass instance name \"Gamma\" should be copied"), // No‑change case – source and target already share the same name
//         arguments(namedModelFactory.apply("Delta"), "Delta", "Delta", "Source and target already have the same name \"Delta\""), // Unicode / emoji case
//         arguments(namedModelFactory.apply("こんにちは🌏"), "old", "こんにちは🌏", "Unicode and emoji characters should be copied correctly"));
//     }

    /**
     * Verify that {@code mirror(Model)} copies the {@code name} field from the
     * supplied {@link NamedModel} instance to the current instance.
     */
    @Test
    void mirror_ShouldCopyNameFromSource() {
        // GIVEN: a target model with a different initial name
        target.setName("different-name");
        // WHEN: the target mirrors the source
        target.mirror(source);
        // THEN: the target's name must be equal to the source's name
        assertEquals(source.getName(), target.getName(), "Target name should be overwritten by source name after mirroring");
    }

    /**
     * Verify that {@code mirror(Model)} throws a {@link ClassCastException}
     * when the supplied model is not an instance of {@link NamedModel}.
     */
//     @Test
//     void mirror_WithNonNamedModel_ShouldThrowClassCastException() {
//         // GIVEN: a mock of a generic Model (cannot be instantiated directly if abstract,
//         // so we use an anonymous subclass)
//         Model genericModel = new Model() {
//         };
//         // WHEN / THEN: mirroring a non‑NamedModel should result in ClassCastException
//         assertThrows(ClassCastException.class, () -> target.mirror(genericModel), "Mirroring a non‑NamedModel should raise ClassCastException");
//     }

    /**
     * Parameterized test that verifies the {@code name} field is copied correctly
     * for a variety of source values, including {@code null}, empty, long,
     * Unicode strings and subclass instances.
     */
//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("provideSuccessfulMirrorScenarios")
//     void mirror_ShouldCopyNameCorrectly(Model sourceModel, String targetInitialName, String expectedNameAfterMirror, String description) {
//         // GIVEN: a target with a predefined name (may be same or different)
//         target.setName(targetInitialName);
//         // WHEN: the target mirrors the supplied source model
//         target.mirror(sourceModel);
//         // THEN: the target's name must match the expected value
//         assertEquals(expectedNameAfterMirror, target.getName(), "Target name should be '" + expectedNameAfterMirror + "' after mirroring. " + description);
//     }

    /**
     * Verifies that passing {@code null} to {@code mirror} results in a
     * {@link NullPointerException} because the method performs an unchecked cast.
     */
//     @Test
//     void mirror_WithNullArgument_ShouldThrowNullPointerException() {
//         // GIVEN: null reference
//         Model nullModel = null;
//         // WHEN / THEN: expect NullPointerException
//         assertThrows(NullPointerException.class, () -> target.mirror(nullModel), "Mirroring a null argument should raise NullPointerException");
//     }
}