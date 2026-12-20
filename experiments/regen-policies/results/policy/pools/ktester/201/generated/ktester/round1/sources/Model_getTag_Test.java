package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Model_getTag_Test {

    /**
     * Instance of {@link Model} used in each test method.
     */
    private Model model;

    /**
     * Subclass that makes {@code mirror} and {@code makeNewInstance} public
     * so they can be exercised from the test suite.
     */
    private static class TestableModel extends Model {

        /**
         * Expose the protected {@code mirror} method.
         */
        public void callMirror(Model that) {
            super.mirror(that);
        }

        /**
         * Expose the protected {@code makeNewInstance} method.
         */
        public Model callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance for isolation between tests.
        model = new Model();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop reference to help GC; not strictly required.
        model = null;
    }

    /**
     * Verifies that a newly created {@link Model} returns {@code null}
     * for {@code getTag()} when no tag has been set.
     */
    @Test
    void getTag_returnsNullWhenTagNotSet() {
        // given – a fresh Model instance (handled in @BeforeEach)
        // when
        String tag = model.getTag();
        // then
        assertNull(tag, "Tag should be null when it has not been set");
    }

    /**
     * Verifies that {@link Model#getTag()} returns the exact string that was
     * previously supplied via {@link Model#setTag(String)}.
     */
    @Test
    void getTag_returnsValueSetBySetTag() {
        // given
        String expectedTag = "configuration";
        model.setTag(expectedTag);
        // when
        String actualTag = model.getTag();
        // then
        assertEquals(expectedTag, actualTag, "getTag() should return the tag that was set via setTag()");
    }

    /**
     * Ensures that setting the tag to {@code null} results in {@code getTag()}
     * returning {@code null}. This mirrors the default state and guards against
     * accidental NPEs in client code.
     */
    @Test
    void getTag_returnsNullWhenTagExplicitlySetToNull() {
        // given
        model.setTag(null);
        // when
        String tag = model.getTag();
        // then
        assertNull(tag, "Tag should be null after explicitly setting it to null");
    }

    /**
     * Checks that the tag can be changed after an initial assignment.
     */
    @Test
    void getTag_reflectsUpdatedTag() {
        // given
        model.setTag("firstTag");
        model.setTag("secondTag");
        // when
        String tag = model.getTag();
        // then
        assertEquals("secondTag", tag, "getTag() should reflect the most recent value set via setTag()");
    }

    @Test
    void getTag_returnsEmptyStringWhenTagIsEmpty() {
        // given
        model.setTag("");
        // when
        String tag = model.getTag();
        // then
        assertEquals("", tag, "Tag should be the empty string when setTag(\"\") is used");
    }

    @Test
    void getTag_afterDuplicate_preservesTag() {
        // given
        model.setTag("originalTag");
        Model duplicate = Model.duplicate(model);
        // when
        String dupTag = duplicate.getTag();
        // then
        assertEquals("originalTag", dupTag, "Duplicated model must retain the original tag");
    }

    @Test
    void getTag_afterMarkAsHandled_doesNotChangeTag() {
        // given
        model.setTag("handledTag");
        model.markAsHandled();
        // when
        String tag = model.getTag();
        // then
        assertEquals("handledTag", tag, "Marking as handled must not affect the tag value");
    }

    @Test
    void getTag_afterMarkAsSkipped_doesNotChangeTag() {
        // given
        model.setTag("skippedTag");
        model.markAsSkipped();
        // when
        String tag = model.getTag();
        // then
        assertEquals("skippedTag", tag, "Marking as skipped must not affect the tag value");
    }

    @Test
    void getTag_afterDeepMarkAsSkipped_tagRemainsUnchanged() {
        // given
        model.setTag("deepSkippedTag");
        Model child = new Model();
        model.addSubModel(child);
        // when
        model.deepMarkAsSkipped();
        // then
        assertEquals("deepSkippedTag", model.getTag(), "deepMarkAsSkipped must not alter the tag of the root model");
    }

    @Test
    void getTag_afterResetForReuse_clearsTag() {
        // given
        model.setTag("reuseTag");
        model.resetForReuse();
        // when
        String tag = model.getTag();
        // then
        assertNull(tag, "Tag should be cleared after resetForReuse()");
    }

    @Test
    void getTag_afterMultipleSetTag_callsReturnsLastValue() {
        // given
        model.setTag("firstTag");
        model.setTag("secondTag");
        model.setTag("finalTag");
        // when
        String tag = model.getTag();
        // then
        assertEquals("finalTag", tag, "The last setTag() call should determine the returned tag");
    }

    @Test
    void getTag_duplicateWithNullTag_returnsNull() {
        // given: model without a tag (default state)
        Model duplicate = Model.duplicate(model);
        // when
        String dupTag = duplicate.getTag();
        // then
        assertNull(dupTag, "Duplicate of a model with null tag must also have null tag");
    }

    @Test
    void getTag_duplicateWithEmptyTag_preservesEmptyString() {
        // given
        model.setTag("");
        Model duplicate = Model.duplicate(model);
        // when
        String dupTag = duplicate.getTag();
        // then
        assertEquals("", dupTag, "Duplicate must preserve an empty-string tag");
    }

    @Test
    void getTag_duplicateAfterMarkAsSkipped_preservesTag() {
        // given
        model.setTag("skippedDupTag");
        model.markAsSkipped();
        Model duplicate = Model.duplicate(model);
        // when
        String dupTag = duplicate.getTag();
        // then
        assertEquals("skippedDupTag", dupTag, "Tag must be retained in a duplicate even if the source was marked as skipped");
    }

    @Test
    void getTag_addSubModel_doesNotAffectParentTag() {
        // given
        Model child = new Model();
        model.setTag("parentTag");
        model.addSubModel(child);
        // when
        String parentTag = model.getTag();
        // then
        assertEquals("parentTag", parentTag, "Adding a sub‑model must not modify the parent’s tag");
    }

    @Test
    void getTag_afterMirror_copiesTagFromSource() {
        // given
        Model source = new Model();
        source.setTag("sourceTag");
        TestableModel target = new TestableModel();
        // when
        target.callMirror(source);
        // then
        assertEquals("sourceTag", target.getTag(), "mirror() should copy the tag from the source model");
    }

    @Test
    void getTag_makeNewInstance_returnsModelWithNullTag() {
        // given
        TestableModel testable = new TestableModel();
        // when
        Model newInstance = testable.callMakeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should return a non‑null Model");
        assertNull(newInstance.getTag(), "A freshly created Model instance must have a null tag");
    }

    @Test
    void getTag_onNullReference_throwsNullPointerException() {
        // given
        Model nullModel = null;
        // when / then
        assertThrows(NullPointerException.class, () -> nullModel.getTag(), "Calling getTag() on a null reference should throw NPE");
    }
}
