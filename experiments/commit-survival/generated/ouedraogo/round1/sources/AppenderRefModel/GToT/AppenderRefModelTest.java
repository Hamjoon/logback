package ch.qos.logback.core.model;
import ch.qos.logback.core.model.processor.PhaseIndicator;


import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefModelTest {

    /* -------------------------------------------------------------
     *  Public methods of AppenderRefModel (including inherited ones)
     *  -------------------------------------------------------------
     *  String getRef()
     *  void setRef(String ref)
     *  int hashCode()
     *  boolean equals(Object obj)
     *
     *  Protected methods (accessible from same package)
     *  -------------------------------------------------------------
     *  AppenderRefModel makeNewInstance()
     *  void mirror(Model that)
     *
     *  Inherited public methods from Model (used in some tests)
     *  -------------------------------------------------------------
     *  void setTag(String tag)
     *  String getTag()
     *  void setLineNumber(int lineNumber)
     *  int getLineNumber()
     *  void addSubModel(Model m)
     *  List<Model> getSubModels()
     *  void addText(String bodytext)
     *  String getBodyText()
     */

    /*** Basic getter / setter tests ***/
    @Test
    public void testGetSetRef_normalValue() {
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        String ref = "myAppender";
        model.setRef(ref);
        assertEquals("Getter should return the value set by setter", ref, model.getRef());
    }

    @Test
    public void testSetRef_nullAndEmpty() {
        AppenderRefModel model = new AppenderRefModel();

        // null value
        model.setRef(null);
        assertNull("Ref should be null after setting null", model.getRef());

        // empty string
        model.setRef("");
        assertEquals("Ref should be empty string after setting empty", "", model.getRef());
    }

    /*** makeNewInstance() – protected, but accessible in same package ***/
    @Test
    public void testMakeNewInstance_createsFreshObject() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("originalRef");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some body text");

        AppenderRefModel newInstance = original.makeNewInstance();
        assertNotSame("makeNewInstance should return a different instance", original, newInstance);
        assertNull("New instance should have null ref by default", newInstance.getRef());
        assertNull("New instance should have null tag by default", newInstance.getTag());
        assertEquals("New instance should have default line number (0)", 0, newInstance.getLineNumber());
        assertTrue("New instance should have empty body text", newInstance.getBodyText().isEmpty());
    }

    /*** mirror() – copies state from another AppenderRefModel ***/
    @Test
    public void testMirror_copiesAllRelevantFields() {
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source body");
        Model subModel = new Model(); // using the base Model directly
        source.addSubModel(subModel);

        AppenderRefModel target = new AppenderRefModel();
        target.setRef("targetRef");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("target body");

        // perform mirror
        target.mirror(source);

        // verify AppenderRefModel fields are mirrored
        assertEquals("Ref should be mirrored", source.getRef(), target.getRef());
        // verify inherited Model fields are mirrored
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("Sub‑models list should be mirrored (same size)", source.getSubModels().size(),
                target.getSubModels().size());
        assertSame("Sub‑model instances should be the same objects", source.getSubModels().get(0),
                target.getSubModels().get(0));
    }

    @Test(expected = ClassCastException.class)
    public void testMirror_wrongType_throwsClassCastException() {
        AppenderRefModel target = new AppenderRefModel();
        Model wrongType = new Model(); // not an AppenderRefModel
        // This should cause a ClassCastException inside mirror()
        target.mirror(wrongType);
    }

    /*** equals() tests ***/
    @Test
    public void testEquals_reflexive() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("a");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_null() {
        AppenderRefModel model = new AppenderRefModel();
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        AppenderRefModel model = new AppenderRefModel();
        Model other = new Model();
        assertFalse("Objects of different classes must not be equal", model.equals(other));
    }

    @Test
    public void testEquals_sameRef() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        a.setRef("same");
        b.setRef("same");
        // also set identical inherited fields to ensure full equality
        a.setTag("tag");
        b.setTag("tag");
        a.setLineNumber(10);
        b.setLineNumber(10);
        assertTrue("Objects with same ref and same inherited state should be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEquals_differentRef() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        a.setRef("refA");
        b.setRef("refB");
        assertFalse("Objects with different ref must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_bothRefsNull() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        // both refs are null by default
        assertTrue("Objects with both refs null should be equal (if other state matches)", a.equals(b));
    }

    /*** hashCode() consistency with equals ***/
    @Test
    public void testHashCode_consistencyWithEquals() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        a.setRef("hashTest");
        b.setRef("hashTest");
        a.setTag("t");
        b.setTag("t");
        a.setLineNumber(5);
        b.setLineNumber(5);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_differentRefDifferentHash() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();
        a.setRef("ref1");
        b.setRef("ref2");
        // hash codes may collide by chance, but we assert they are *likely* different.
        // The test will only fail on a genuine collision, which is extremely unlikely.
        assertNotEquals("Objects with different refs should usually have different hashCodes",
                a.hashCode(), b.hashCode());
    }

    /*** Additional edge‑case: mirror when source has null ref ***/
    @Test
    public void testMirror_nullRefCopiesNull() {
        AppenderRefModel source = new AppenderRefModel();
        source.setRef(null);
        source.setTag("tag");
        source.setLineNumber(7);

        AppenderRefModel target = new AppenderRefModel();
        target.setRef("nonNull");
        target.setTag("oldTag");
        target.setLineNumber(0);

        target.mirror(source);

        assertNull("Ref should become null after mirroring a source with null ref", target.getRef());
        assertEquals("Tag should be mirrored", "tag", target.getTag());
        assertEquals("Line number should be mirrored", 7, target.getLineNumber());
    }

    /*** Verify that the PhaseIndicator annotation is present and correct ***/
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Processing phase must be SECOND", ProcessingPhase.SECOND, annotation.phase());
    }
}
