package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Object creation and the overridden {@code makeNewInstance()}</li>
 *   <li>Inherited getters / setters ({@code className}, {@code tag}, {@code lineNumber})</li>
 *   <li>Sub‑model handling ({@code addSubModel}, {@code getSubModels})</li>
 *   <li>State flags ({@code markAsSkipped}, {@code deepMarkAsSkipped},
 *       {@code markAsHandled})</li>
 *   <li>Utility methods ({@code duplicate}, {@code mirror},
 *       {@code equals}, {@code hashCode})</li>
 * </ul>
 *
 * No external libraries are used beyond the public API supplied in the
 * description. All objects are real instances – no mocking or subclassing
 * of abstract types.
 */
public class SequenceNumberGeneratorModelTest {

    /** Helper to create a fresh model with some non‑default fields. */
    private SequenceNumberGeneratorModel createPopulatedModel() {
        SequenceNumberGeneratorModel m = new SequenceNumberGeneratorModel();
        m.setClassName("ch.qos.logback.core.model.SequenceNumberGeneratorModel");
        m.setTag("seqGen");
        m.setLineNumber(42);
        Model sub = new Model();               // concrete Model from the API
        sub.setTag("sub");
        sub.setLineNumber(100);
        m.addSubModel(sub);
        return m;
    }

    /* --------------------------------------------------------------------- */
    /* makeNewInstance()                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObjectOfSameType() {
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();
        SequenceNumberGeneratorModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertEquals("Returned instance must be of the same class",
                SequenceNumberGeneratorModel.class, copy.getClass());
    }

    /* --------------------------------------------------------------------- */
    /* getClassName() / setClassName()                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClassNameGetterSetter() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // default is null
        assertNull(model.getClassName());

        String className = "com.example.MyClass";
        model.setClassName(className);
        assertEquals(className, model.getClassName());

        // setting null should be allowed and return null again
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /* --------------------------------------------------------------------- */
    /* getTag() / setTag()                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        assertNull(model.getTag());

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setTag("");
        assertEquals("", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());
    }

    /* --------------------------------------------------------------------- */
    /* getLineNumber() / setLineNumber()                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLineNumberGetterSetter() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // default is 0 (primitive int)
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        // negative numbers are allowed (no validation in API)
        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /* addSubModel() / getSubModels()                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndRetrieveSubModels() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subModels = parent.getSubModels();
        assertThat(subModels, hasSize(2));
        assertThat(subModels, contains(child1, child2));
    }

    /* --------------------------------------------------------------------- */
    /* markAsSkipped() / isSkipped()                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());

        // Skipping again must stay true and not throw
        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /* deepMarkAsSkipped() / isSkipped() on hierarchy                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        SequenceNumberGeneratorModel parent = new SequenceNumberGeneratorModel();
        Model child = new Model();
        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    /* --------------------------------------------------------------------- */
    /* markAsHandled() / isHandled()                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandledFlag() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        assertFalse(model.isHandled());
        model.markAsHandled();
        assertTrue(model.isHandled());

        // subsequent calls keep the flag true
        model.markAsHandled();
        assertTrue(model.isHandled());
    }

    /* --------------------------------------------------------------------- */
    /* duplicate() – creates a shallow copy                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SequenceNumberGeneratorModel source = createPopulatedModel();

        Model dup = Model.duplicate(source);
        assertNotNull(dup);
        assertTrue(dup instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel copy = (SequenceNumberGeneratorModel) dup;

        // Fields must be equal
        assertEquals(source.getClassName(), copy.getClassName());
        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());
        assertEquals(source.isSkipped(), copy.isSkipped());
        assertEquals(source.isHandled(), copy.isHandled());

        // Sub‑model list must be equal in content but not the same list instance
        assertEquals(source.getSubModels(), copy.getSubModels());
        assertNotSame(source.getSubModels(), copy.getSubModels());

        // The copy is a distinct object
        assertNotSame(source, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsNPE() {
        Model.duplicate(null);
    }

    /* --------------------------------------------------------------------- */
    /* mirror() – copies state from another Model                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        SequenceNumberGeneratorModel source = createPopulatedModel();
        SequenceNumberGeneratorModel target = new SequenceNumberGeneratorModel();

        // Pre‑condition: target is in default state
        assertNull(target.getClassName());
        assertNull(target.getTag());
        assertEquals(0, target.getLineNumber());
        assertTrue(target.getSubModels().isEmpty());

        // Perform mirroring
        target.mirror(source);

        // Verify that simple properties are copied
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());

        // Sub‑models are also mirrored (shallow copy of the list)
        assertEquals(source.getSubModels(), target.getSubModels());
        assertNotSame(source.getSubModels(), target.getSubModels());
    }

    /* --------------------------------------------------------------------- */
    /* equals() and hashCode()                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        SequenceNumberGeneratorModel a = createPopulatedModel();
        SequenceNumberGeneratorModel b = createPopulatedModel();

        // Both objects have identical state ⇒ equal
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field and verify inequality
        a.setTag("differentTag");
        assertNotEquals(a, b);
        // hashCodes may differ; we only require that equal objects have equal hashCodes
    }

    @Test
    public void testEqualsWithDifferentClassReturnsFalse() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        ComponentModel other = new ComponentModel(); // a sibling class

        assertFalse(model.equals(other));
        assertFalse(other.equals(model));
    }

    @Test
    public void testEqualsWithNullReturnsFalse() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        assertFalse(model.equals(null));
    }

    /* --------------------------------------------------------------------- */
    /* toString() – sanity check (should not throw)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringDoesNotThrowAndContainsClassName() {
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        String s = model.toString();
        assertNotNull(s);
        // The default implementation in Model includes the class name; we check a fragment
        assertThat(s, containsString("SequenceNumberGeneratorModel"));
    }
}
