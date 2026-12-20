package ch.qos.logback.core.model;

import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderModelTest {

    /**
     * Verify that the {@code makeNewInstance()} method (inherited from
     * {@code NamedComponentModel}) creates a fresh {@link AppenderModel}
     * instance whose fields are independent of the source instance.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        AppenderModel original = new AppenderModel();
        original.setName("original");
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.setLineNumber(10);
        original.addText("original body");
        AppenderModel copy = (AppenderModel) original.makeNewInstance();

        assertNotSame("makeNewInstance should return a new object", original, copy);
        // default values – none of the fields should be copied automatically
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getBodyText().isEmpty());
    }

    /**
     * Basic getter / setter for the {@code name} property (declared in
     * {@code INamedModel} and implemented by {@code NamedComponentModel}).
     */
    @Test
    public void testGetSetName() {
        AppenderModel model = new AppenderModel();

        // normal value
        model.setName("myAppender");
        assertEquals("myAppender", model.getName());

        // null value – the API does not forbid it, so we verify the round‑trip
        model.setName(null);
        assertNull(model.getName());

        // empty string
        model.setName("");
        assertEquals("", model.getName());
    }

    /**
     * Verify {@code className} handling (inherited from {@code ComponentModel}).
     */
    @Test
    public void testGetSetClassName() {
        AppenderModel model = new AppenderModel();

        model.setClassName("ch.qos.logback.core.Appender");
        assertEquals("ch.qos.logback.core.Appender", model.getClassName());

        model.setClassName(null);
        assertNull(model.getClassName());

        model.setClassName("");
        assertEquals("", model.getClassName());
    }

    /**
     * Verify {@code tag} handling (inherited from {@code Model}).
     */
    @Test
    public void testGetSetTag() {
        AppenderModel model = new AppenderModel();

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());

        model.setTag("");
        assertEquals("", model.getTag());
    }

    /**
     * Verify {@code lineNumber} handling, including a negative value
     * (the model does not enforce a range, so the value should be stored as‑is).
     */
    @Test
    public void testGetSetLineNumber() {
        AppenderModel model = new AppenderModel();

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        model.setLineNumber(0);
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(-5);
        assertEquals(-5, model.getLineNumber());
    }

    /**
     * Adding sub‑models and retrieving them.
     */
    @Test
    public void testAddSubModelAndGetSubModels() {
        AppenderModel parent = new AppenderModel();
        AppenderModel child1 = new AppenderModel();
        child1.setName("child1");
        AppenderModel child2 = new AppenderModel();
        child2.setName("child2");

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    /**
     * Adding a {@code null} sub‑model should raise a {@link NullPointerException}
     * (the underlying implementation of {@code addSubModel} in {@code Model}
     * performs a null‑check).
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        AppenderModel parent = new AppenderModel();
        parent.addSubModel(null); // expected NPE
    }

    /**
     * Test body‑text handling.
     */
    @Test
    public void testAddTextAndGetBodyText() {
        AppenderModel model = new AppenderModel();

        model.addText("first");
        model.addText(" second");
        assertEquals("first second", model.getBodyText());

        // resetting body text by adding empty string should not change content
        model.addText("");
        assertEquals("first second", model.getBodyText());
    }

    /**
     * Verify {@code markAsSkipped}/{@code isSkipped} behaviour.
     */
    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        AppenderModel model = new AppenderModel();

        assertFalse("new model must not be marked as skipped", model.isSkipped());
        model.markAsSkipped();
        assertTrue("model should be marked as skipped after call", model.isSkipped());

        // deepMarkAsSkipped should also set the flag on the current instance
        AppenderModel child = new AppenderModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue(child.isSkipped());
    }

    /**
     * Verify that {@code Model.duplicate} creates a distinct but equal copy.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        AppenderModel original = new AppenderModel();
        original.setName("dupTest");
        original.setClassName("dupClass");
        original.setTag("dupTag");
        original.setLineNumber(123);
        original.addText("some text");

        Model duplicated = Model.duplicate(original);

        assertNotSame("duplicate must be a different object", original, duplicated);
        assertTrue("duplicate must be equal to original", original.equals(duplicated));
        assertEquals(original.hashCode(), duplicated.hashCode());

        // Changing the duplicate must not affect the original
        if (duplicated instanceof AppenderModel) {
            AppenderModel dupModel = (AppenderModel) duplicated;
            dupModel.setName("changed");
            assertNotEquals(original.getName(), dupModel.getName());
        }
    }

    /**
     * Passing {@code null} to {@code Model.duplicate} should throw a
     * {@link NullPointerException}. This matches the typical contract of
     * static utility methods in Logback.
     */
    @Test(expected = NullPointerException.class)
    public void testDuplicateNullArgumentThrowsException() {
        Model.duplicate(null);
    }

    /**
     * Verify that {@code equals} and {@code hashCode} obey the general contract:
     * reflexive, symmetric, transitive and consistent with {@code hashCode}.
     */
    @Test
    public void testEqualsAndHashCodeContract() {
        AppenderModel a = new AppenderModel();
        AppenderModel b = new AppenderModel();
        AppenderModel c = new AppenderModel();

        a.setName("same");
        b.setName("same");
        c.setName("same");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // consistency with hashCode
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // inequality with different type
        assertFalse(a.equals("a string"));
    }

    /**
     * Ensure the {@code @PhaseIndicator} annotation is present and its value
     * is {@link ProcessingPhase#SECOND}.
     */
    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Phase must be SECOND", ProcessingPhase.SECOND, annotation.phase());
    }

    /**
     * Verify that {@code toString} returns a non‑null, non‑empty string that
     * contains the class name. The exact format is not part of the public API,
     * so we only assert basic expectations.
     */
    @Test
    public void testToString() {
        AppenderModel model = new AppenderModel();
        model.setName("myAppender");
        String s = model.toString();

        assertNotNull(s);
        assertThat(s, not(isEmptyOrNullString()));
        assertThat(s, containsString(AppenderModel.class.getSimpleName()));
        assertThat(s, containsString("myAppender"));
    }
}
