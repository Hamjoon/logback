package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderRefModelTest {

    /**
     * Helper subclass that makes the protected methods of {@link AppenderRefModel}
     * accessible for testing.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        public AppenderRefModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }

        public void exposeMirror(Model that) {
            super.mirror(that);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Basic getter / setter tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSetRef_basic() {
        AppenderRefModel model = new AppenderRefModel();
        String ref = "myAppender";
        model.setRef(ref);
        assertEquals("Getter should return the value set by setter", ref, model.getRef());
    }

    @Test
    public void testGetSetRef_null() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef(null);
        assertNull("Getter should return null when null is set", model.getRef());
    }

    @Test
    public void testGetSetRef_emptyString() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("");
        assertEquals("Getter should return empty string when set", "", model.getRef());
    }

    /* ---------------------------------------------------------------------- */
    /* equals() contract tests                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEquals_reflexive() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("a");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_null() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("a");
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("a");
        assertFalse("Object must not be equal to an instance of another class",
                model.equals(new Object()));
    }

    @Test
    public void testEquals_sameRef() {
        AppenderRefModel m1 = new AppenderRefModel();
        AppenderRefModel m2 = new AppenderRefModel();
        String ref = "sharedRef";
        m1.setRef(ref);
        m2.setRef(ref);
        assertTrue("Models with same non‑null ref should be equal", m1.equals(m2));
        assertTrue("Equality must be symmetric", m2.equals(m1));
    }

    @Test
    public void testEquals_differentRef() {
        AppenderRefModel m1 = new AppenderRefModel();
        AppenderRefModel m2 = new AppenderRefModel();
        m1.setRef("ref1");
        m2.setRef("ref2");
        assertFalse("Models with different refs must not be equal", m1.equals(m2));
    }

    @Test
    public void testEquals_bothNullRef() {
        AppenderRefModel m1 = new AppenderRefModel();
        AppenderRefModel m2 = new AppenderRefModel();
        m1.setRef(null);
        m2.setRef(null);
        assertTrue("Both refs null → objects should be equal", m1.equals(m2));
    }

    /* ---------------------------------------------------------------------- */
    /* hashCode() consistency tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCode_consistencyWithEquals() {
        AppenderRefModel m1 = new AppenderRefModel();
        AppenderRefModel m2 = new AppenderRefModel();
        m1.setRef("sameRef");
        m2.setRef("sameRef");
        assertEquals("Equal objects must have same hashCode", m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testHashCode_changesWhenRefChanges() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("first");
        int firstHash = model.hashCode();
        model.setRef("second");
        int secondHash = model.hashCode();
        assertNotEquals("Hash code should change when ref changes", firstHash, secondHash);
    }

    @Test
    public void testHashCode_nullRef() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef(null);
        // Should not throw NPE
        int hash = model.hashCode();
        // No explicit expected value – just ensure the call succeeds
        assertTrue("hashCode() should return an int even when ref is null", true);
    }

    /* ---------------------------------------------------------------------- */
    /* Protected method tests (mirror & makeNewInstance)                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstance_createsNewObject() {
        TestableAppenderRefModel model = new TestableAppenderRefModel();
        AppenderRefModel newInstance = model.exposeMakeNewInstance();
        assertNotNull("makeNewInstance should return a non‑null instance", newInstance);
        assertNotSame("makeNewInstance must return a new object, not this", model, newInstance);
        assertTrue("Returned object must be an instance of AppenderRefModel",
                newInstance instanceof AppenderRefModel);
    }

    @Test
    public void testMirror_copiesRefField() {
        TestableAppenderRefModel source = new TestableAppenderRefModel();
        source.setRef("sourceRef");
        TestableAppenderRefModel target = new TestableAppenderRefModel();
        target.setRef("oldTargetRef");

        // Perform mirroring
        target.exposeMirror(source);

        assertEquals("After mirror, target's ref must match source's ref",
                source.getRef(), target.getRef());
    }

    /* ---------------------------------------------------------------------- */
    /* Model.duplicate static method test (uses makeNewInstance & mirror)    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDuplicate_createsEqualButDistinctInstance() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("dupRef");

        Model duplicate = Model.duplicate(original);

        assertNotSame("duplicate must be a different object", original, duplicate);
        assertTrue("duplicate must be equal to the original", original.equals(duplicate));
        assertTrue("duplicate must be an AppenderRefModel", duplicate instanceof AppenderRefModel);
        assertEquals("Ref value must be copied to the duplicate",
                original.getRef(),
                ((AppenderRefModel) duplicate).getRef());
    }

    /* ---------------------------------------------------------------------- */
    /* PhaseIndicator annotation sanity check (optional)                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPhaseIndicatorAnnotation_present() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Phase must be SECOND as declared",
                ProcessingPhase.SECOND, annotation.phase());
    }
}
