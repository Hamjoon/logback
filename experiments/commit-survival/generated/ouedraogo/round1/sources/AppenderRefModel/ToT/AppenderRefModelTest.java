package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefModel}.
 *
 * The suite covers:
 * <ul>
 *   <li>Object creation via {@code makeNewInstance()}</li>
 *   <li>State copying via the protected {@code mirror(Model)} method</li>
 *   <li>Getter / setter for the {@code ref} property</li>
 *   <li>Correctness of {@code equals(Object)} and {@code hashCode()}</li>
 *   <li>Interaction with the {@link Model} super‑class fields (tag, lineNumber, sub‑models)</li>
 * </ul>
 *
 * All tests are written using only the public / protected API presented in the
 * class source and its declared dependencies – no mocking, no external libraries
 * beyond JUnit 4 and Hamcrest.
 */
public class AppenderRefModelTest {

    /** Helper that creates a fully‑initialised AppenderRefModel instance. */
    private AppenderRefModel createPopulatedModel(String ref, String tag, int lineNumber) {
        AppenderRefModel m = new AppenderRefModel();
        m.setRef(ref);
        m.setTag(tag);
        m.setLineNumber(lineNumber);
        // add a dummy sub‑model to exercise the super‑class list handling
        Model sub = new Model() { };
        m.addSubModel(sub);
        return m;
    }

    /* ---------------------------------------------------------------------- */
    /*  makeNewInstance()                                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void makeNewInstance_shouldReturnFreshAppenderRefModel() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("originalRef");
        original.setTag("originalTag");
        original.setLineNumber(42);

        AppenderRefModel fresh = original.makeNewInstance();

        // The returned instance must be of the correct concrete type
        assertNotNull(fresh);
        assertTrue(fresh instanceof AppenderRefModel);
        // It must be a different object (no aliasing)
        assertNotSame(original, fresh);
        // All fields should be at their default values (null / 0 / empty list)
        assertNull(fresh.getRef());
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
        assertTrue(fresh.getSubModels().isEmpty());
    }

    /* ---------------------------------------------------------------------- */
    /*  getRef() / setRef()                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setRef_and_getRef_shouldStoreAndReturnValue() {
        AppenderRefModel m = new AppenderRefModel();

        // null value edge‑case
        m.setRef(null);
        assertNull(m.getRef());

        // regular non‑null value
        String expected = "myAppender";
        m.setRef(expected);
        assertEquals(expected, m.getRef());
    }

    /* ---------------------------------------------------------------------- */
    /*  mirror(Model)                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void mirror_shouldCopyAllSuperAndOwnFields() {
        // source model with a full set of data
        AppenderRefModel source = createPopulatedModel("sourceRef", "sourceTag", 100);

        // destination model initially empty
        AppenderRefModel dest = new AppenderRefModel();

        // invoke the protected mirror method (accessible because test is in same package)
        dest.mirror(source);

        // verify that super‑class fields have been copied
        assertEquals(source.getTag(), dest.getTag());
        assertEquals(source.getLineNumber(), dest.getLineNumber());

        // verify that the list of sub‑models has been copied (size only – actual objects are the same)
        List<Model> srcSubs = source.getSubModels();
        List<Model> dstSubs = dest.getSubModels();
        assertEquals(srcSubs.size(), dstSubs.size());
        assertEquals(srcSubs.get(0), dstSubs.get(0));

        // verify that the AppenderRefModel‑specific field has been copied
        assertEquals(source.getRef(), dest.getRef());
    }

    /* ---------------------------------------------------------------------- */
    /*  equals(Object)                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equals_shouldRespectRefAndSuperFields() {
        AppenderRefModel a = createPopulatedModel("refA", "tagA", 1);
        AppenderRefModel b = createPopulatedModel("refA", "tagA", 1);
        AppenderRefModel c = createPopulatedModel("refA", "tagA", 1);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // consistency with hashCode
        assertEquals(a.hashCode(), b.hashCode());

        // change the ref – should break equality
        b.setRef("differentRef");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));

        // change a super‑class field – should also break equality
        b = createPopulatedModel("refA", "differentTag", 1);
        assertFalse(a.equals(b));

        // null comparison
        assertFalse(a.equals(null));

        // comparison with different class
        assertFalse(a.equals("a string"));
    }

    @Test
    public void equals_shouldHandleNullRefProperly() {
        AppenderRefModel withNull = createPopulatedModel(null, "tag", 10);
        AppenderRefModel alsoNull = createPopulatedModel(null, "tag", 10);
        AppenderRefModel notNull = createPopulatedModel("notNull", "tag", 10);

        assertTrue(withNull.equals(alsoNull));
        assertFalse(withNull.equals(notNull));
    }

    /* ---------------------------------------------------------------------- */
    /*  hashCode()                                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void hashCode_consistencyWithEquals() {
        AppenderRefModel x = createPopulatedModel("hashRef", "hashTag", 5);
        AppenderRefModel y = createPopulatedModel("hashRef", "hashTag", 5);
        AppenderRefModel z = createPopulatedModel("differentRef", "hashTag", 5);

        // equal objects must have same hash code
        assertEquals(x, y);
        assertEquals(x.hashCode(), y.hashCode());

        // unequal objects may have different hash codes (high probability)
        assertNotEquals(x, z);
        // Not a strict requirement, but we assert they differ to catch obvious bugs
        assertNotEquals(x.hashCode(), z.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  PhaseIndicator annotation verification (sanity check)                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void classShouldBeAnnotatedWithPhaseIndicator_SECOND() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals(ProcessingPhase.SECOND, annotation.phase());
    }
}
