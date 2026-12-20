package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderRefModelTest {

    /** 
     * Helper subclass to expose the protected {@code mirror} method for testing.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        public void exposeMirror(Model that) {
            super.mirror(that);
        }
    }

    // ----------------------------------------------------------------------
    //  List of public methods in AppenderRefModel
    // ----------------------------------------------------------------------
    //  String getRef()
    //  void setRef(String ref)
    //  int hashCode()
    //  boolean equals(Object obj)
    // ----------------------------------------------------------------------

    @Test
    public void testGetSetRef_normalValue() {
        AppenderRefModel model = new AppenderRefModel();
        String expected = "myAppender";
        model.setRef(expected);
        assertEquals("Getter should return the value set by setter", expected, model.getRef());
    }

    @Test
    public void testGetSetRef_nullValue() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef(null);
        assertNull("Getter should return null when setter is given null", model.getRef());
    }

    @Test
    public void testEquals_selfEquality() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("appender1");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_nullComparison() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("appender1");
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("appender1");
        Model other = new Model(); // plain Model instance
        assertFalse("Objects of different classes must not be equal", model.equals(other));
    }

    @Test
    public void testEquals_differentRefValues() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("appenderA");
        AppenderRefModel b = new AppenderRefModel();
        b.setRef("appenderB");
        assertFalse("Objects with different ref values must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_sameRefValues() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("sharedAppender");
        AppenderRefModel b = new AppenderRefModel();
        b.setRef("sharedAppender");
        assertTrue("Objects with identical ref values must be equal", a.equals(b));
    }

    @Test
    public void testEquals_bothRefsNull() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef(null);
        AppenderRefModel b = new AppenderRefModel();
        b.setRef(null);
        assertTrue("Both refs null -> objects should be equal", a.equals(b));
    }

    @Test
    public void testHashCode_consistencyWithEquals() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("sameRef");
        AppenderRefModel b = new AppenderRefModel();
        b.setRef("sameRef");
        assertEquals("Equal objects must have identical hashCodes", a, b);
        assertEquals("HashCodes must be identical for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_differentWhenRefDiffers() {
        AppenderRefModel a = new AppenderRefModel();
        a.setRef("refOne");
        AppenderRefModel b = new AppenderRefModel();
        b.setRef("refTwo");
        // hashCode contract does not require different hashCodes for unequal objects,
        // but in this implementation they differ because the ref contributes to the hash.
        assertNotEquals("HashCodes should differ when refs differ", a.hashCode(), b.hashCode());
    }

    @Test
    public void testMirror_copiesRefField() {
        TestableAppenderRefModel source = new TestableAppenderRefModel();
        source.setRef("originalRef");

        TestableAppenderRefModel target = new TestableAppenderRefModel();
        target.setRef("differentRef"); // ensure it gets overwritten

        target.exposeMirror(source);

        assertEquals("After mirror, target.ref must equal source.ref", source.getRef(), target.getRef());
    }

    @Test
    public void testPhaseIndicatorAnnotationPresence() {
        PhaseIndicator annotation = AppenderRefModel.class.getAnnotation(PhaseIndicator.class);
        assertNotNull("AppenderRefModel must be annotated with @PhaseIndicator", annotation);
        assertEquals("Processing phase must be SECOND",
                ProcessingPhase.SECOND, annotation.phase());
    }
}
