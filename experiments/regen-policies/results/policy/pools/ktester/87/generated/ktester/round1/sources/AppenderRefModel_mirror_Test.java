package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AppenderRefModel_mirror_Test {

    private AppenderRefModel source;

    private AppenderRefModel target;

    /**
     * A minimal stub subclass of {@link Model} that is NOT an {@link AppenderRefModel}.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required for this test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to avoid state leakage.
        source = new AppenderRefModel();
        target = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps the garbage collector in long test suites.
        source = null;
        target = null;
    }

    /**
     * Supplies the different source/expected pairs for {@link #mirrorCopiesRefFromSourceToTarget}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideRefCopyScenarios() {
        return Stream.of(// Standard case – non‑null ref
        org.junit.jupiter.params.provider.Arguments.of("fileAppender", "fileAppender"), // Edge case – source ref is null
        org.junit.jupiter.params.provider.Arguments.of(null, null), // Edge case – empty string ref
        org.junit.jupiter.params.provider.Arguments.of("", ""));
    }

    @Test
    void mirror_copiesRefFromSourceToTarget() {
        // given
        String expectedRef = "myAppenderRef";
        source.setRef(expectedRef);
        target.setRef("oldRef");
        // when
        target.mirror(source);
        // then
        assertEquals(expectedRef, target.getRef(), "The 'ref' field should be copied from the source model to the target model.");
    }

    @Test
    void mirror_selfCopyLeavesRefUnchanged() {
        // given
        String originalRef = "selfRef";
        target.setRef(originalRef);
        // when
        target.mirror(target);
        // then
        assertEquals(originalRef, target.getRef(), "Mirroring an object onto itself should leave the 'ref' field unchanged.");
    }

    @Test
    void mirror_nullSource_throwsNullPointerException() {
        // given
        Model nullModel = null;
        // when / then
        assertThrows(NullPointerException.class, () -> target.mirror(nullModel), "Passing a null source model should result in a NullPointerException.");
    }

    /**
     * Parameterised test that covers:
     * <ul>
     *   <li>normal non‑null ref</li>
     *   <li>null ref</li>
     *   <li>empty string ref</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => sourceRef=''{0}'', expectedTargetRef=''{1}''")
    @MethodSource("provideRefCopyScenarios")
    void mirrorCopiesRefFromSourceToTarget(String sourceRef, String expectedTargetRef) {
        // given
        source.setRef(sourceRef);
        // ensure the target starts with a different value
        target.setRef("initialValue");
        // when
        target.mirror(source);
        // then
        assertEquals(expectedTargetRef, target.getRef(), "The 'ref' field should be copied from the source model to the target model.");
    }

    @Test
    void mirror_invalidModelType_throwsClassCastException() {
        // given
        Model unrelated = new DummyModel();
        // when / then
        assertThrows(ClassCastException.class, () -> target.mirror(unrelated), "Supplying a Model that is not an AppenderRefModel should cause a ClassCastException.");
    }
}