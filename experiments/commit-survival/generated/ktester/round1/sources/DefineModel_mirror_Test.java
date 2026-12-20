package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;

class DefineModel_mirror_Test {

    private DefineModel sourceModel;

    private DefineModel targetModel;

    /**
     * Simple holder for the parameters of a parameterised test case.
     */
    private static class ArgumentsHolder {

        final String thisInitial;

        final String thatScopeStr;

        final String expectedScopeStr;

        final String description;

        ArgumentsHolder(String thisInitial, String thatScopeStr, String expectedScopeStr, String description) {
            this.thisInitial = thisInitial;
            this.thatScopeStr = thatScopeStr;
            this.expectedScopeStr = expectedScopeStr;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to avoid cross‑test contamination.
        sourceModel = new DefineModel();
        targetModel = new DefineModel();
        // Initialise the source model with a distinct scope string.
        sourceModel.setScopeStr("source-scope");
        // Initialise the target model with a different value so we can see the change.
        targetModel.setScopeStr("target-scope");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no leftover state leaks into other tests.
        sourceModel = null;
        targetModel = null;
    }

    /**
     * Supplies the different (thisObj, that) configurations for the
     * successful‑copy scenarios.
     */
    private static Stream<ArgumentsHolder> successfulCopyProvider() {
        return Stream.of(// non‑null value overwrites existing value
        new ArgumentsHolder("original", "newValue", "newValue", "Verifies that mirror copies a non‑null scopeStr from the source DefineModel to the target."), // source null overwrites target's previous value
        new ArgumentsHolder("willBeCleared", null, null, "Ensures that a null scopeStr in the source overwrites the target's existing value."), // empty string is treated like any other value
        new ArgumentsHolder("unchanged", "", "", "Checks that an empty string is treated like any other value and is copied correctly."));
    }

    @Test
    void mirror_copiesScopeStrFromSource() {
        // GIVEN: sourceModel has scopeStr = "source-scope" (set in @BeforeEach)
        // WHEN: we mirror the source into the target
        targetModel.mirror(sourceModel);
        // THEN: the target's scopeStr should now match the source's value
        assertEquals("source-scope", targetModel.getScopeStr(), "mirror should copy scopeStr from the source model");
    }

    @Test
    void mirror_doesNotAlterUnrelatedStateWhenScopeStrIsNull() {
        // GIVEN: sourceModel with a null scopeStr
        sourceModel.setScopeStr(null);
        targetModel.setScopeStr("initial-value");
        // WHEN: mirroring
        targetModel.mirror(sourceModel);
        // THEN: target's scopeStr should become null (mirrored value)
        assertNull(targetModel.getScopeStr(), "mirror should copy a null scopeStr as null");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("successfulCopyProvider")
    void mirror_successfulCopy(ArgumentsHolder args) {
        // GIVEN
        DefineModel thisObj = new DefineModel();
        thisObj.setScopeStr(args.thisInitial);
        DefineModel that = new DefineModel();
        that.setScopeStr(args.thatScopeStr);
        // WHEN
        thisObj.mirror(that);
        // THEN
        assertEquals(args.expectedScopeStr, thisObj.getScopeStr(), "Scope string should be copied correctly.");
    }

    @Test
    void mirror_nullArgument_throwsNullPointerException() {
        // GIVEN: a non‑null target model
        DefineModel target = new DefineModel();
        // WHEN / THEN: passing null should result in NPE (the cast succeeds,
        // but super.mirror(null) dereferences the argument)
        assertThrows(NullPointerException.class, () -> target.mirror(null), "Passing null should cause NullPointerException.");
    }

    @Test
    void mirror_wrongSubclass_throwsClassCastException() {
        // GIVEN: a dummy Model subclass that is NOT DefineModel
        Model otherModel = new Model() {
        };
        DefineModel target = new DefineModel();
        // WHEN / THEN: the explicit cast inside mirror should fail
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel), "Mirroring a non‑DefineModel should throw ClassCastException.");
    }

    @Test
    void mirror_selfReference_noChangeAndNoException() {
        // GIVEN
        DefineModel self = new DefineModel();
        self.setScopeStr("initial");
        // WHEN: mirror onto itself
        self.mirror(self);
        // THEN: no exception and value unchanged
        assertEquals("initial", self.getScopeStr(), "Self‑mirroring should leave scopeStr unchanged.");
    }

    @Test
    void mirror_targetNullScope_filledFromSource() {
        // GIVEN
        DefineModel target = new DefineModel();
        target.setScopeStr(null);
        DefineModel source = new DefineModel();
        source.setScopeStr("filled");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals("filled", target.getScopeStr(), "Null target scopeStr should be replaced by source's non‑null value.");
    }

    @Test
    void mirror_identicalValues_noSideEffect() {
        // GIVEN
        DefineModel target = new DefineModel();
        target.setScopeStr("sameValue");
        DefineModel source = new DefineModel();
        source.setScopeStr("sameValue");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals("sameValue", target.getScopeStr(), "Identical values should remain unchanged after mirroring.");
    }

    @Test
    void mirror_largeString_isCopiedFully() {
        // GIVEN a very long string (10 000 characters)
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String longString = sb.toString();
        DefineModel target = new DefineModel();
        target.setScopeStr("short");
        DefineModel source = new DefineModel();
        source.setScopeStr(longString);
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(10_000, target.getScopeStr().length(), "The length of the copied string should match the source.");
        assertEquals(longString, target.getScopeStr(), "The content of the copied string should be identical to the source.");
    }

    @Test
    void mirror_copiesSuperclassFields_nameAndScopeStr() throws Exception {
        // GIVEN: source with both name (inherited) and scopeStr set
        DefineModel source = new DefineModel();
        source.setScopeStr("new");
        // Assume NamedComponentModel provides setName/getName; use reflection if not public
        Method setName = NamedComponentModel.class.getDeclaredMethod("setName", String.class);
        setName.setAccessible(true);
        setName.invoke(source, "newName");
        // target with different initial values
        DefineModel target = new DefineModel();
        target.setScopeStr("old");
        Method setNameTarget = NamedComponentModel.class.getDeclaredMethod("setName", String.class);
        setNameTarget.setAccessible(true);
        setNameTarget.invoke(target, "oldName");
        // WHEN
        target.mirror(source);
        // THEN: both fields must be copied by super.mirror(...)
        assertEquals("new", target.getScopeStr(), "Scope string should be copied from source.");
        Method getName = NamedComponentModel.class.getDeclaredMethod("getName");
        getName.setAccessible(true);
        String targetName = (String) getName.invoke(target);
        assertEquals("newName", targetName, "Superclass field 'name' should be copied from source.");
    }
}
