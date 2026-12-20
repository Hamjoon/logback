package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DefineModel_mirror_Test {

    /**
     * Simple subclass that makes the protected {@code mirror} method public for testing.
     */
    private static class TestableDefineModel extends DefineModel {

        /**
         * Delegates to the protected {@code mirror} implementation in {@link DefineModel}.
         */
        public void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    /**
     * Minimal implementation of {@link Model} that is NOT a {@link DefineModel}.
     * <p>
     * {@code Model} is a concrete (or abstract) class in this package, therefore we must
     * extend it rather than implement it.
     */
    private static class SomeOtherModel extends Model {
        // No additional behavior needed for the test.
    }

    /**
     * Helper to create a {@link DefineModel} with given {@code name} and {@code scopeStr}.
     */
    private static DefineModel createDefineModel(String name, String scopeStr) {
        DefineModel dm = new DefineModel();
        // Assuming NamedComponentModel provides setName/getName.
        dm.setName(name);
        dm.setScopeStr(scopeStr);
        return dm;
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for normal copying of scopeStr / name.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> normalCopyProvider() {
        return Stream.of(// normal string
        Arguments.of("global", "original", "myScope", "target", "global"), // empty string
        Arguments.of("", "emptySource", "", "targetBefore", ""), // whitespace
        Arguments.of("   ", "whitespaceSource", "   ", "targetBefore", "   "), // Unicode characters
        Arguments.of("世界🌍", "unicodeSource", "世界🌍", "targetBefore", "世界🌍"), // very long string (10,000 'a')
        Arguments.of(generateLongString(10_000), "longSource", generateLongString(10_000), "targetBefore", generateLongString(10_000)), // subclass source
        Arguments.of("subScope", "subSource", "subScope", "targetBefore", "subScope"));
    }

    /* --------------------------------------------------------------
     *  Utility method for generating a long string.
     * -------------------------------------------------------------- */
    private static String generateLongString(int length) {
        return "a".repeat(length);
    }

    @Test
    void mirror_copiesScopeStr_andDelegatesToSuper() {
        // GIVEN: a source DefineModel with a specific scope string
        DefineModel source = new DefineModel();
        String expectedScope = "myScope";
        source.setScopeStr(expectedScope);
        // AND: a target TestableDefineModel whose state will be mirrored from the source
        TestableDefineModel target = new TestableDefineModel();
        // WHEN: the protected mirror method is invoked via the public wrapper
        target.invokeMirror(source);
        // THEN: the target's scopeStr must match the source's scopeStr
        assertEquals(expectedScope, target.getScopeStr(), "mirror should copy the scopeStr from the source model");
        // Additional sanity check: the target should still be an instance of DefineModel
        assertTrue(target instanceof DefineModel, "target must remain a DefineModel");
    }

    @ParameterizedTest(name = "[{index}] sourceScope=''{0}'', sourceName=''{1}'', targetScope=''{2}'', targetName=''{3}''")
    @MethodSource("normalCopyProvider")
    void mirror_copiesScopeStr_andSuperFields(String sourceScope, String sourceName, String targetInitialScope, String targetInitialName, String expectedScope) {
        // GIVEN: source DefineModel with specific scope and name
        DefineModel source = createDefineModel(sourceName, sourceScope);
        // AND: target TestableDefineModel with its own initial values
        TestableDefineModel target = new TestableDefineModel();
        target.setScopeStr(targetInitialScope);
        target.setName(targetInitialName);
        // WHEN: invoke mirror
        target.invokeMirror(source);
        // THEN: scopeStr and name are copied from source
        assertEquals(expectedScope, target.getScopeStr(), "scopeStr should be copied from source");
        assertEquals(sourceName, target.getName(), "name (inherited) should be copied from source");
    }

    /* --------------------------------------------------------------
     *  Null source handling
     * -------------------------------------------------------------- */
    @Test
    void mirror_throws_NullPointerException_whenSourceIsNull() {
        // GIVEN
        TestableDefineModel target = new TestableDefineModel();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> target.invokeMirror(null), "mirror(null) should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Incompatible Model type handling
     * -------------------------------------------------------------- */
    @Test
    void mirror_throws_ClassCastException_whenSourceIsNotDefineModel() {
        // GIVEN
        TestableDefineModel target = new TestableDefineModel();
        Model other = new SomeOtherModel();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> target.invokeMirror(other), "mirror with incompatible Model type should throw ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Edge case: source with null scopeStr
     * -------------------------------------------------------------- */
    @Test
    void mirror_copiesNullScopeStr() {
        // GIVEN
        DefineModel source = createDefineModel("nullScopeSource", null);
        TestableDefineModel target = new TestableDefineModel();
        target.setScopeStr("nonNull");
        // WHEN
        target.invokeMirror(source);
        // THEN
        assertNull(target.getScopeStr(), "null scopeStr should be copied as null");
        assertEquals("nullScopeSource", target.getName(), "name should still be copied from source");
    }

    /* --------------------------------------------------------------
     *  Self‑mirroring (same instance)
     * -------------------------------------------------------------- */
    @Test
    void mirror_selfMirroringLeavesStateUnchanged() {
        // GIVEN
        DefineModel self = createDefineModel("selfName", "selfScope");
        // WHEN
        // Use a wrapper that contains the same state as the source instance.
        TestableDefineModel wrapper = new TestableDefineModel();
        wrapper.setScopeStr(self.getScopeStr());
        wrapper.setName(self.getName());
        // Mirror with itself
        wrapper.invokeMirror(wrapper);
        // THEN
        assertEquals("selfScope", wrapper.getScopeStr(), "scopeStr should remain unchanged after self‑mirror");
        assertEquals("selfName", wrapper.getName(), "name should remain unchanged after self‑mirror");
    }

    /* --------------------------------------------------------------
     *  Copy when target already has identical values
     * -------------------------------------------------------------- */
    @Test
    void mirror_whenValuesIdentical_noChangeAndNoException() {
        // GIVEN
        DefineModel source = createDefineModel("sameName", "identical");
        TestableDefineModel target = new TestableDefineModel();
        target.setScopeStr("identical");
        target.setName("sameName");
        // WHEN
        target.invokeMirror(source);
        // THEN
        assertEquals("identical", target.getScopeStr(), "scopeStr should stay identical");
        assertEquals("sameName", target.getName(), "name should stay identical");
    }
}
