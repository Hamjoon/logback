package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderRefModelTest {

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("originalRef");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some body text");

        AppenderRefModel fresh = original.makeNewInstance();

        // fresh instance should be a different object
        assertNotSame(original, fresh);
        // fields should be default (null) because makeNewInstance does not copy state
        assertNull(fresh.getRef());
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
        assertTrue(fresh.getBodyText() == null || fresh.getBodyText().isEmpty());
    }

    @Test
    public void testGetterAndSetterForRef() {
        AppenderRefModel model = new AppenderRefModel();

        // default is null
        assertNull(model.getRef());

        model.setRef("myAppender");
        assertEquals("myAppender", model.getRef());

        model.setRef("");
        assertEquals("", model.getRef());

        model.setRef(null);
        assertNull(model.getRef());
    }

    @Test
    public void testMirrorCopiesRefAndSuperState() {
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source body");

        AppenderRefModel target = new AppenderRefModel();
        target.setRef("targetRef");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("target body");

        // Perform the mirror operation
        target.mirror(source);

        // Verify that AppenderRefModel specific field is copied
        assertEquals("sourceRef", target.getRef());

        // Verify that Model's fields are also copied via super.mirror
        assertEquals("sourceTag", target.getTag());
        assertEquals(99, target.getLineNumber());
        assertEquals("source body", target.getBodyText());
    }

    @Test
    public void testEqualsAndHashCodeReflectedInState() {
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();

        // Both default instances should be equal (all fields null/default)
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Change ref only on one instance
        a.setRef("refA");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Make them equal again by setting same ref
        b.setRef("refA");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Change a super field (tag) – this should break equality
        a.setTag("tagA");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // Mirror the state of a into b and verify equality restored
        b.mirror(a);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsHandlesNullAndDifferentClass() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("someRef");

        // Equality with null should be false
        assertFalse(model.equals(null));

        // Equality with a different class should be false
        assertFalse(model.equals("a string"));
    }

    @Test
    public void testEqualsIsReflexiveSymmetricAndTransitive() {
        AppenderRefModel x = new AppenderRefModel();
        AppenderRefModel y = new AppenderRefModel();
        AppenderRefModel z = new AppenderRefModel();

        x.setRef("xyz");
        y.setRef("xyz");
        z.setRef("xyz");

        // Reflexive
        assertTrue(x.equals(x));

        // Symmetric
        assertTrue(x.equals(y));
        assertTrue(y.equals(x));

        // Transitive
        assertTrue(x.equals(y));
        assertTrue(y.equals(z));
        assertTrue(x.equals(z));
    }

    @Test
    public void testPhaseIndicatorAnnotationPresence() {
        // Verify that the class is annotated with @PhaseIndicator having value SECOND
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel should be annotated with @PhaseIndicator", annotation);
        assertEquals(ProcessingPhase.SECOND, annotation.phase());
    }
}
