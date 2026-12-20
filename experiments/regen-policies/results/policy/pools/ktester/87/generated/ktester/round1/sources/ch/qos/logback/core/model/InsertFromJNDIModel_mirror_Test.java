package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class InsertFromJNDIModel_mirror_Test {

    private InsertFromJNDIModel source;

    private InsertFromJNDIModel target;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to avoid cross‑test contamination.
        source = new InsertFromJNDIModel();
        target = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nullify references – helpful when a test creates large object graphs.
        source = null;
        target = null;
    }

    /**
     * Supplies arguments for {@link #testMirrorExceptionScenarios(Model, Class, String)}.
     */
    static Stream<Arguments> provideMirrorExceptionScenarios() {
        return Stream.of(// Case 1: null argument → NullPointerException
        Arguments.of(null, NullPointerException.class, "Calling mirror(null) should throw NullPointerException because the method casts the argument to InsertFromJNDIModel and later dereferences it."), // Case 2: wrong concrete type → ClassCastException
        Arguments.of(new Model() {
        }, ClassCastException.class, "Passing a Model instance that is not an InsertFromJNDIModel should cause a ClassCastException at the explicit cast."));
    }

    @Test
    @DisplayName("mirror copies all fields from source to target")
    void testMirrorCopiesAllFields() {
        // GIVEN – a source model populated with distinct values
        String asValue = "myAs";
        String envEntryNameValue = "java:comp/env/jdbc/MyDS";
        String scopeStrValue = "global";
        source.setAs(asValue);
        source.setEnvEntryName(envEntryNameValue);
        source.setScopeStr(scopeStrValue);
        // Also give the target different initial values to ensure they are overwritten
        target.setAs("differentAs");
        target.setEnvEntryName("differentEnv");
        target.setScopeStr("differentScope");
        // WHEN – the target mirrors the source
        target.mirror(source);
        // THEN – the target's fields must match the source's fields
        assertEquals(asValue, target.getAs(), "as should be copied");
        assertEquals(envEntryNameValue, target.getEnvEntryName(), "envEntryName should be copied");
        assertEquals(scopeStrValue, target.getScopeStr(), "scopeStr should be copied");
    }

    @Test
    @DisplayName("mirror handles null values correctly")
    void testMirrorWithNullFields() {
        // GIVEN – source fields are left as null (the default state)
        // Ensure target has non‑null values so we can see they are cleared
        target.setAs("notNull");
        target.setEnvEntryName("notNull");
        target.setScopeStr("notNull");
        // WHEN – mirror is invoked
        target.mirror(source);
        // THEN – null values from source are reflected in target
        assertNull(target.getAs(), "as should become null");
        assertNull(target.getEnvEntryName(), "envEntryName should become null");
        assertNull(target.getScopeStr(), "scopeStr should become null");
    }

    @Test
    @DisplayName("mirror throws ClassCastException when argument is not InsertFromJNDIModel")
    void testMirrorWithWrongTypeThrows() {
        // GIVEN – a plain Model instance (or any subclass that is not InsertFromJNDIModel)
        Model otherModel = new Model() {
        };
        // WHEN / THEN – invoking mirror with an incompatible type should fail
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel), "mirror should throw ClassCastException for non‑InsertFromJNDIModel argument");
    }

    /**
     * Parameterized test covering the exception‑scenario group defined in the JSON
     * test case description. It checks that:
     * <ul>
     *   <li>Passing {@code null} throws {@link NullPointerException}.</li>
     *   <li>Passing a {@link Model} that is not an {@link InsertFromJNDIModel}
     *       throws {@link ClassCastException}.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideMirrorExceptionScenarios")
    @DisplayName("mirror exception scenarios")
    void testMirrorExceptionScenarios(Model that, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN – the expected exception must be thrown
        assertThrows(expectedException, () -> target.mirror(that), description);
    }
}
