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
class PropertyModel_mirror_Test {

    /**
     * Instance used as the source of data for the {@code mirror} operation.
     */
    private PropertyModel source;

    /**
     * Instance that will receive the data via {@code mirror}.
     */
    private PropertyModel target;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to avoid cross‑test contamination.
        source = new PropertyModel();
        target = new PropertyModel();
        // Populate the source with distinct values (default case for the simple test).
        // from NamedModel
        source.setName("sourceName");
        source.setValue("someValue");
        source.setScopeStr("context");
        source.setFile("config.xml");
        source.setResource("classpath:logback.xml");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nullify references to help the garbage collector and make sure
        // no state leaks between tests.
        source = null;
        target = null;
    }

    private static Stream<Arguments> provideSourceModelsForCopying() {
        // 1. Standard case – all fields non‑null
        PropertyModel allNonNull = new PropertyModel();
        allNonNull.setValue("val1");
        allNonNull.setScopeStr("scope1");
        allNonNull.setFile("file1");
        allNonNull.setResource("res1");
        // 2. All fields null
        PropertyModel allNull = new PropertyModel();
        allNull.setValue(null);
        allNull.setScopeStr(null);
        allNull.setFile(null);
        allNull.setResource(null);
        // 3. Mixed null / non‑null
        PropertyModel mixed = new PropertyModel();
        mixed.setValue("val2");
        mixed.setScopeStr(null);
        mixed.setFile("file2");
        mixed.setResource(null);
        return Stream.of(Arguments.of("Standard case where source has non‑null values for all fields", allNonNull, "val1", "scope1", "file1", "res1"), Arguments.of("Source with all fields null – target should also end up with nulls", allNull, null, null, null, null), Arguments.of("Mixed null and non‑null fields", mixed, "val2", null, "file2", null));
    }

    @Test
    void mirror_copiesAllPropertyFields_andName() {
        // GIVEN: a fully populated source PropertyModel (already set up in @BeforeEach)
        // WHEN: we mirror the source into the target
        target.mirror(source);
        // THEN: all fields defined in PropertyModel must be equal
        assertEquals(source.getValue(), target.getValue(), "Value should be copied from source to target");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "Scope string should be copied from source to target");
        assertEquals(source.getFile(), target.getFile(), "File should be copied from source to target");
        assertEquals(source.getResource(), target.getResource(), "Resource should be copied from source to target");
        // AND: the name field defined in NamedModel must also be copied
        assertEquals(source.getName(), target.getName(), "Name (inherited from NamedModel) should be copied by super.mirror");
    }

    @Test
    void mirror_withNullArgument_throwsNullPointerException() {
        // GIVEN: a target instance (already set up)
        // WHEN / THEN: passing null should result in a NPE (the cast yields null,
        // and super.mirror(null) will dereference it)
        assertThrows(NullPointerException.class, () -> target.mirror(null));
    }

    /* --------------------------------------------------------------
     *  Parameterized tests that cover the three “copy all fields”
     *  scenarios described in the JSON test cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSourceModelsForCopying")
    void mirror_copiesFieldsAccordingToScenario(String description, PropertyModel givenSource, String expValue, String expScope, String expFile, String expResource) {
        // GIVEN: a target with default (null) state and a specific source
        // (the source instance is supplied by the method source)
        // WHEN: mirror is invoked
        target.mirror(givenSource);
        // THEN: each field must match the expectation for this scenario
        assertEquals(expValue, target.getValue(), "Value should be copied according to scenario: " + description);
        assertEquals(expScope, target.getScopeStr(), "ScopeStr should be copied according to scenario: " + description);
        assertEquals(expFile, target.getFile(), "File should be copied according to scenario: " + description);
        assertEquals(expResource, target.getResource(), "Resource should be copied according to scenario: " + description);
    }

    /* --------------------------------------------------------------
     *  Tests for invalid argument types – these correspond to the second
     *  group in the JSON description.
     * -------------------------------------------------------------- */
    @Test
    void mirror_whenArgumentIsNotPropertyModel_throwsClassCastException() {
        // GIVEN: an instance of a different subclass of Model (NamedModel)
        Model notAPropertyModel = new NamedModel() {
        };
        // WHEN / THEN: the cast inside mirror should fail with ClassCastException
        assertThrows(ClassCastException.class, () -> target.mirror(notAPropertyModel));
    }
}
