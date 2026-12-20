package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class PropertyModel_mirror_Test {

    private PropertyModel source;

    private PropertyModel target;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise two distinct PropertyModel instances for each test
        source = new PropertyModel();
        // inherited from NamedModel
        source.setName("sourceName");
        source.setValue("sourceValue");
        source.setScopeStr("sourceScope");
        source.setFile("sourceFile.xml");
        source.setResource("sourceResource.txt");
        target = new PropertyModel();
        target.setName("targetName");
        target.setValue("targetValue");
        target.setScopeStr("targetScope");
        target.setFile("targetFile.xml");
        target.setResource("targetResource.txt");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary
        source = null;
        target = null;
    }

    /**
     * Supplies the data sets for {@link #testMirrorCopiesAllFields}.
     *
     * <p>First case – all fields non‑null.
     * Second case – some fields are {@code null} to verify that the method
     * correctly overwrites target fields with {@code null}.
     */
    private static Stream<Arguments> provideMirrorCopiesAllFieldsCases() {
        return Stream.of(// case 1: fully populated source
        Arguments.of("srcName", "srcValue", "srcScope", "srcFile.txt", "srcResource.jar", "All fields non‑null"), // case 2: source contains nulls for value and file
        Arguments.of("srcName", null, "srcScope", null, "srcResource.jar", "Some fields null (value, file)"));
    }

    @Test
    void mirror_copiesAllFieldsFromSourceToTarget() {
        // GIVEN: source PropertyModel is fully populated (set up in @BeforeEach)
        // WHEN: target mirrors the source
        target.mirror(source);
        // THEN: all fields, including those defined in the superclass, are equal
        assertEquals(source.getName(), target.getName(), "Name should be mirrored from source to target");
        assertEquals(source.getValue(), target.getValue(), "Value should be mirrored from source to target");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "ScopeStr should be mirrored from source to target");
        assertEquals(source.getFile(), target.getFile(), "File should be mirrored from source to target");
        assertEquals(source.getResource(), target.getResource(), "Resource should be mirrored from source to target");
    }

    @Test
    void mirror_withNonPropertyModelArgument_throwsClassCastException() {
        // GIVEN: a Model instance that is *not* a PropertyModel
        Model otherModel = new Model() {
        };
        // WHEN / THEN: invoking mirror should result in a ClassCastException
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel));
    }

    /**
     * Verifies that {@code mirror} copies every field (including inherited
     * {@code name}) from the source to the target. The test is executed with
     * two different data sets – one where all fields are non‑null and another
     * where some fields are {@code null}.
     */
    @ParameterizedTest(name = "{index}: {5}")
    @MethodSource("provideMirrorCopiesAllFieldsCases")
    void testMirrorCopiesAllFields(String srcName, String srcValue, String srcScope, String srcFile, String srcResource, String description) {
        // GIVEN: a source PropertyModel populated with the parameters of this case
        source.setName(srcName);
        source.setValue(srcValue);
        source.setScopeStr(srcScope);
        source.setFile(srcFile);
        source.setResource(srcResource);
        // AND: a target with *different* initial values to ensure overwriting
        target.setName("differentName");
        target.setValue("differentValue");
        target.setScopeStr("differentScope");
        target.setFile("differentFile");
        target.setResource("differentResource");
        // WHEN: the target mirrors the source
        target.mirror(source);
        // THEN: all fields must match the source (including nulls)
        assertEquals(srcName, target.getName(), "Name should be mirrored from source to target");
        assertEquals(srcValue, target.getValue(), "Value should be mirrored from source to target");
        assertEquals(srcScope, target.getScopeStr(), "ScopeStr should be mirrored from source to target");
        assertEquals(srcFile, target.getFile(), "File should be mirrored from source to target");
        assertEquals(srcResource, target.getResource(), "Resource should be mirrored from source to target");
    }

    /**
     * Mirroring an object onto itself must leave the object unchanged and
     * must not throw any exception.
     */
    @Test
    void testMirrorSelfCopy() {
        // GIVEN: target already has a known state (set in @BeforeEach)
        // WHEN: the object mirrors itself
        target.mirror(target);
        // THEN: all fields remain exactly as they were
        assertEquals("targetName", target.getName());
        assertEquals("targetValue", target.getValue());
        assertEquals("targetScope", target.getScopeStr());
        assertEquals("targetFile.xml", target.getFile());
        assertEquals("targetResource.txt", target.getResource());
    }

    /**
     * The implementation casts the argument to {@code PropertyModel}
     * without checking. Supplying a different {@code Model} implementation
     * must therefore result in a {@code ClassCastException}.
     */
    @Test
    void testMirrorWithDifferentModelType() {
        // GIVEN: an anonymous Model implementation that is NOT a PropertyModel
        Model dummyModel = new Model() {
        };
        // WHEN / THEN: invoking mirror should throw ClassCastException
        assertThrows(ClassCastException.class, () -> target.mirror(dummyModel));
    }

    /**
     * Passing {@code null} to {@code mirror} leads to a {@code NullPointerException}
     * because the method attempts to cast and then calls {@code super.mirror(null)}.
     */
    @Test
    void testMirrorWithNullArgument() {
        // GIVEN: a null reference
        Model nullModel = null;
        // WHEN / THEN: NullPointerException is expected
        assertThrows(NullPointerException.class, () -> target.mirror(nullModel));
    }
}
