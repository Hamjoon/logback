package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_mirror_Test {

    private TestNamedComponentModel target;

    private NamedComponentModel source;

    /**
     * A concrete subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class TestNamedComponentModel extends NamedComponentModel {

        /**
         * Calls the protected {@code mirror} method defined in {@link NamedComponentModel}.
         */
        void callMirror(Model that) {
            super.mirror(that);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh target and source instance before each test
        target = new TestNamedComponentModel();
        source = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references to help GC (not strictly necessary)
        target = null;
        source = null;
    }

    /**
     * Parameter provider for the functional mirror tests.
     *
     * Each element contains:
     * <ul>
     *   <li>description – a short label for the test case</li>
     *   <li>sourceName – the name set on the source model (may be {@code null})</li>
     *   <li>initialTargetName – the name initially set on the target (to verify overwrite)</li>
     *   <li>expectedTargetName – the name we expect after mirroring</li>
     * </ul>
     */
    private static Stream<Arguments> mirrorFunctionalCases() {
        return Stream.of(// Standard case: non‑null name
        Arguments.of("standard copy", "alpha", "different", "alpha"), // Edge case: source name is null
        Arguments.of("null source name", null, "oldName", null), // Self‑reference case
        Arguments.of("self reference", "selfName", "selfName", "selfName"));
    }

    @Test
    void mirrorCopiesNameFromSource() {
        // given
        String expectedName = "myComponent";
        source.setName(expectedName);
        // ensure target starts with a different name (or null)
        target.setName("different");
        // when
        target.callMirror(source);
        // then
        assertEquals(expectedName, target.getName(), "The name should be copied from the source model after mirroring");
    }

    @Test
    void mirrorThrowsClassCastExceptionWhenModelIsNotNamedComponentModel(@Mock Model otherModel) {
        // given: a mock that does NOT extend NamedComponentModel
        // when / then: ClassCastException is expected
        assertThrows(ClassCastException.class, () -> target.callMirror(otherModel), "Calling mirror with a Model that is not a NamedComponentModel should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mirrorFunctionalCases")
    void mirrorCopiesNameAccordingToScenario(String description, String sourceName, String initialTargetName, String expectedTargetName) {
        // Arrange -------------------------------------------------
        // set up source model
        source.setName(sourceName);
        // set up target model with an initial name (different from source)
        target.setName(initialTargetName);
        // For the self‑reference case we need the source and target to be the same instance
        Model modelToMirror = (description.equals("self reference")) ? target : source;
        // Act -----------------------------------------------------
        target.callMirror(modelToMirror);
        // Assert --------------------------------------------------
        assertEquals(expectedTargetName, target.getName(), "After mirroring, the target's name should match the expected value.");
    }

    @Test
    void mirrorThrowsNullPointerExceptionWhenArgumentIsNull() {
        // given: a null argument
        // when / then: NullPointerException is expected
        assertThrows(NullPointerException.class, () -> target.callMirror(null), "Calling mirror with null should throw NullPointerException");
    }
}