package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderRefModelTest {

    @Test
    public void testGetSetRef() {
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        model.setRef("myAppender");
        assertEquals("myAppender", model.getRef());

        model.setRef(null);
        assertNull(model.getRef());
    }

    @Test
    public void testMirrorCopiesRefAndInheritedFields() {
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("sourceRef");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        AppenderRefModel target = new AppenderRefModel();
        target.setRef("oldRef");
        target.setTag("oldTag");
        target.setLineNumber(0);

        target.mirror(source);

        // fields defined in AppenderRefModel
        assertEquals("sourceRef", target.getRef());

        // fields defined in the superclass Model (mirrored via super.mirror)
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        AppenderRefModel original = new AppenderRefModel();
        original.setRef("originalRef");

        AppenderRefModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof AppenderRefModel);
        // New instance should have default state (ref null)
        assertNull(copy.getRef());
    }

    @Test
    public void testEqualsAndHashCode() {
        AppenderRefModel a1 = new AppenderRefModel();
        a1.setRef("sameRef");
        a1.setTag("sameTag");
        a1.setLineNumber(100);

        AppenderRefModel a2 = new AppenderRefModel();
        a2.setRef("sameRef");
        a2.setTag("sameTag");
        a2.setLineNumber(100);

        // Reflexive
        assertTrue(a1.equals(a1));

        // Symmetric & transitive via a2
        assertTrue(a1.equals(a2));
        assertTrue(a2.equals(a1));
        assertEquals(a1.hashCode(), a2.hashCode());

        // Different ref
        AppenderRefModel a3 = new AppenderRefModel();
        a3.setRef("differentRef");
        a3.setTag("sameTag");
        a3.setLineNumber(100);
        assertFalse(a1.equals(a3));

        // Both refs null
        AppenderRefModel a4 = new AppenderRefModel();
        a4.setRef(null);
        a4.setTag("sameTag");
        a4.setLineNumber(100);

        AppenderRefModel a5 = new AppenderRefModel();
        a5.setRef(null);
        a5.setTag("sameTag");
        a5.setLineNumber(100);

        assertTrue(a4.equals(a5));
        assertEquals(a4.hashCode(), a5.hashCode());

        // Comparison with null and different class
        assertFalse(a1.equals(null));
        assertFalse(a1.equals("someString"));
    }

    @Test
    public void testHashCodeHandlesNullRefGracefully() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef(null);
        // Should not throw NPE
        int hash = model.hashCode();
        // Simple sanity check – hash is an int, we just ensure the call succeeded
        assertTrue(hash == hash);
    }

    @Test
    public void testPhaseIndicatorAnnotation() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("PhaseIndicator annotation must be present", annotation);
        assertEquals("Processing phase should be SECOND", ProcessingPhase.SECOND, annotation.phase());
    }
}
