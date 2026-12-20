package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class TimestampModel_mirror_Test {

    /**
     * Source model whose state will be mirrored.
     */
    private TimestampModel source;

    /**
     * Target model that will receive the mirrored state.
     */
    private TestableTimestampModel target;

    /**
     * Simple concrete subclass exposing the protected {@code mirror} method.
     */
    private static class TestableTimestampModel extends TimestampModel {

        /**
         * Delegates to the protected {@code mirror} implementation.
         */
        void callMirror(Model that) {
            super.mirror(that);
        }
    }

    /**
     * A minimal {@link Model} implementation that is NOT a {@link TimestampModel}.
     * This is used to provoke a {@link ClassCastException} when {@code mirror}
     * attempts to cast the argument to {@code TimestampModel}.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required.
    }

    @BeforeEach
    void setupBeforeEach() {
        source = new TimestampModel();
        target = new TestableTimestampModel();
        // Initialise source with distinct values.
        source.setDatePattern("yyyy-MM-dd");
        source.setTimeReference("now");
        source.setScopeStr("context");
        source.setKey("myKey");
    }

    /**
     * Supplies the arguments for {@link #mirror_copiesAllFieldsAccordingToSource}.
     *
     * <p>Each {@link Arguments} contains a description (used only for test naming)
     * and a fully configured {@link TimestampModel} instance that will act as the
     * source model.</p>
     */
    private static Stream<Arguments> normalCopyProvider() {
        // Case 1: normal non‑null values
        TimestampModel source1 = new TimestampModel();
        source1.setDatePattern("yyyy-MM-dd");
        source1.setTimeReference("epoch");
        source1.setScopeStr("global");
        source1.setKey("myKey");
        // Case 2: all fields set to null (including the key)
        TimestampModel source2 = new TimestampModel();
        source2.setDatePattern(null);
        source2.setTimeReference(null);
        source2.setScopeStr(null);
        source2.setKey(null);
        return Stream.of(Arguments.of("Normal copying of non‑null fields", source1), Arguments.of("Copying when all fields are null", source2));
    }

    @Test
    void mirror_copiesAllFieldsIncludingSuperclassKey() {
        // WHEN: the target mirrors the source
        target.callMirror(source);
        // THEN: all fields must be equal to those of the source
        assertEquals(source.getDatePattern(), target.getDatePattern(), "datePattern should be copied");
        assertEquals(source.getTimeReference(), target.getTimeReference(), "timeReference should be copied");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "scopeStr should be copied");
        assertEquals(source.getKey(), target.getKey(), "key (in NamedModel) should be copied by super.mirror");
    }

    /**
     * Parameterized test that covers:
     * <ul>
     *   <li>Copying of regular, non‑null values.</li>
     *   <li>Copying when all fields are {@code null}.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalCopyProvider")
    void mirror_copiesAllFieldsAccordingToSource(String description, TimestampModel configuredSource) {
        // GIVEN: a source model that has been configured by the provider
        source = configuredSource;
        // WHEN: the target mirrors the source
        target.callMirror(source);
        // THEN: every field (including the superclass key) must match the source
        assertEquals(source.getDatePattern(), target.getDatePattern(), "datePattern should be copied");
        assertEquals(source.getTimeReference(), target.getTimeReference(), "timeReference should be copied");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "scopeStr should be copied");
        assertEquals(source.getKey(), target.getKey(), "key (in NamedModel) should be copied by super.mirror");
    }

    @Test
    void mirror_nullArgument_throwsNullPointerException() {
        // WHEN / THEN: passing null should result in NPE (either in cast or super.mirror)
        assertThrows(NullPointerException.class, () -> target.callMirror(null), "Calling mirror with null should throw NullPointerException");
    }

    @Test
    void mirror_incompatibleModel_throwsClassCastException() {
        Model incompatible = new DummyModel();
        // WHEN / THEN: the cast inside mirror should fail with CCE
        assertThrows(ClassCastException.class, () -> target.callMirror(incompatible), "Passing a Model that is not a TimestampModel should throw ClassCastException");
    }
}
