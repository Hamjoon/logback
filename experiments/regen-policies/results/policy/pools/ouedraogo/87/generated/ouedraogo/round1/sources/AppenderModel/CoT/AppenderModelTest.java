package ch.qos.logback.core.model;
import ch.qos.logback.core.model.processor.PhaseIndicator;


import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderModelTest {

    /** --------------------------------------------------------------------
     *  Helper subclass to expose the protected makeNewInstance() method.
     *  ----------------------------------------------------------------- */
    private static class TestableAppenderModel extends AppenderModel {
        public AppenderModel publicMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    // -------------------------------------------------------------------------
    //  1.  Public methods inherited from NamedComponentModel / ComponentModel / Model
    // -------------------------------------------------------------------------

    /** getName / setName */
    @Test
    public void testNameGetterSetter() {
        AppenderModel am = new AppenderModel();

        // default is null
        assertNull(am.getName());

        am.setName("myAppender");
        assertEquals("myAppender", am.getName());

        // edge case – set to null again
        am.setName(null);
        assertNull(am.getName());

        // edge case – empty string
        am.setName("");
        assertEquals("", am.getName());
    }

    /** getClassName / setClassName */
    @Test
    public void testClassNameGetterSetter() {
        AppenderModel am = new AppenderModel();

        assertNull(am.getClassName());

        am.setClassName("ch.qos.logback.core.Appender");
        assertEquals("ch.qos.logback.core.Appender", am.getClassName());

        am.setClassName(null);
        assertNull(am.getClassName());
    }

    /** getTag / setTag */
    @Test
    public void testTagGetterSetter() {
        AppenderModel am = new AppenderModel();

        assertNull(am.getTag());

        am.setTag("appenderTag");
        assertEquals("appenderTag", am.getTag());

        am.setTag("");
        assertEquals("", am.getTag());
    }

    /** getLineNumber / setLineNumber */
    @Test
    public void testLineNumberGetterSetter() {
        AppenderModel am = new AppenderModel();

        // default is 0 (as per primitive default)
        assertEquals(0, am.getLineNumber());

        am.setLineNumber(42);
        assertEquals(42, am.getLineNumber());

        // edge case – negative line number (allowed by API, just store it)
        am.setLineNumber(-5);
        assertEquals(-5, am.getLineNumber());
    }

    /** addSubModel / getSubModels */
    @Test
    public void testSubModelManagement() {
        AppenderModel am = new AppenderModel();
        ComponentModel sub = new ComponentModel();

        // initially empty
        List<Model> subs = am.getSubModels();
        assertNotNull(subs);
        assertTrue(subs.isEmpty());

        am.addSubModel(sub);
        subs = am.getSubModels();
        assertEquals(1, subs.size());
        assertSame(sub, subs.get(0));

        // add another sub‑model
        ComponentModel sub2 = new ComponentModel();
        am.addSubModel(sub2);
        subs = am.getSubModels();
        assertEquals(2, subs.size());
        assertThat(subs, contains(sub, sub2));
    }

    /** addText / getBodyText */
    @Test
    public void testBodyTextHandling() {
        AppenderModel am = new AppenderModel();

        assertNull(am.getBodyText());

        am.addText("first part ");
        am.addText("second part");
        assertEquals("first part second part", am.getBodyText());
    }

    /** markAsSkipped / isSkipped */
    @Test
    public void testSkipFlags() {
        AppenderModel am = new AppenderModel();

        assertFalse(am.isSkipped());

        am.markAsSkipped();
        assertTrue(am.isSkipped());

        // deepMarkAsSkipped should also set the flag on sub‑models
        ComponentModel sub = new ComponentModel();
        am.addSubModel(sub);
        assertFalse(sub.isSkipped());

        am.deepMarkAsSkipped();
        assertTrue(am.isSkipped());
        assertTrue(sub.isSkipped());
    }

    /** markAsHandled / isHandled / isUnhandled */
    @Test
    public void testHandledFlags() {
        AppenderModel am = new AppenderModel();

        // initial state
        assertFalse(am.isHandled());
        assertTrue(am.isUnhandled());

        am.markAsHandled();
        assertTrue(am.isHandled());
        assertFalse(am.isUnhandled());
    }

    /** idString – a simple identifier string (implementation from Model) */
    @Test
    public void testIdString() {
        AppenderModel am = new AppenderModel();
        am.setName("myAppender");
        am.setClassName("ch.qos.logback.core.Appender");
        am.setTag("tag");

        String id = am.idString();
        // The exact format is not defined in the public API; we only assert that it contains the name.
        assertNotNull(id);
        assertThat(id, containsString("myAppender"));
    }

    /** equals / hashCode contract */
    @Test
    public void testEqualsAndHashCode() {
        AppenderModel a1 = new AppenderModel();
        AppenderModel a2 = new AppenderModel();

        // both empty – should be equal
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        // change a property on one instance
        a1.setName("first");
        assertNotEquals(a1, a2);

        // make them equal again
        a2.setName("first");
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        // equals must be reflexive, symmetric and handle null / other class
        assertTrue(a1.equals(a1));
        assertFalse(a1.equals(null));
        assertFalse(a1.equals("someString"));
    }

    /** toString – should not throw and contain class name */
    @Test
    public void testToString() {
        AppenderModel am = new AppenderModel();
        am.setName("appender");
        String s = am.toString();
        assertNotNull(s);
        assertThat(s, containsString("AppenderModel"));
        assertThat(s, containsString("appender"));
    }

    /** duplicate – static method from Model */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        AppenderModel original = new AppenderModel();
        original.setName("orig");
        original.setClassName("cls");
        original.setTag("tg");
        original.setLineNumber(10);
        original.addText("body");

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof AppenderModel);
        AppenderModel copyAppender = (AppenderModel) copy;

        // all fields should be equal
        assertEquals(original.getName(), copyAppender.getName());
        assertEquals(original.getClassName(), copyAppender.getClassName());
        assertEquals(original.getTag(), copyAppender.getTag());
        assertEquals(original.getLineNumber(), copyAppender.getLineNumber());
        assertEquals(original.getBodyText(), copyAppender.getBodyText());

        // but they are distinct objects
        assertNotSame(original.getSubModels(), copyAppender.getSubModels());
    }

    /** makeNewInstance – protected method exercised via subclass */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableAppenderModel wrapper = new TestableAppenderModel();
        AppenderModel newInst = wrapper.publicMakeNewInstance();

        assertNotNull(newInst);
        assertNotSame(wrapper, newInst);
        // freshly created instance must have default state (null name, not skipped, etc.)
        assertNull(newInst.getName());
        assertFalse(newInst.isSkipped());
        assertFalse(newInst.isHandled());
    }

    /** Edge case – adding a null sub‑model should throw NPE */
    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        AppenderModel am = new AppenderModel();
        am.addSubModel(null);
    }

    /** Edge case – duplicate with null argument should throw NPE */
    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null);
    }

    /** Verify that the PhaseIndicator annotation is present with SECOND phase */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals(ProcessingPhase.SECOND, annotation.phase());
    }
}
