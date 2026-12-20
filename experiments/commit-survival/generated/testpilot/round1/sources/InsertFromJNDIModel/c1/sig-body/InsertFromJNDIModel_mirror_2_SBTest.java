package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // create source model and set its fields
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        setField(source, "as", "someAs");
        setField(source, "envEntryName", "java:comp/env/jdbc/MyDS");
        setField(source, "scopeStr", "global");

        // create target model with different initial values
        InsertFromJNDIModel target = new InsertFromJNDIModel();
        setField(target, "as", "oldAs");
        setField(target, "envEntryName", "oldEntry");
        setField(target, "scopeStr", "oldScope");

        // invoke the protected mirror method via a subclass helper
        new MirrorHelper().invokeMirror(target, source);

        // verify that the fields have been copied correctly
        assertEquals("someAs", getField(target, "as"));
        assertEquals("java:comp/env/jdbc/MyDS", getField(target, "envEntryName"));
        assertEquals("global", getField(target, "scopeStr"));
    }

    // -------------------------------------------------------------------------
    // Helper methods for reflective field access (works even if fields are private)
    // -------------------------------------------------------------------------
    private static void setField(Object obj, String name, Object value) throws Exception {
        java.lang.reflect.Field f = InsertFromJNDIModel.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(obj, value);
    }

    private static String getField(Object obj, String name) throws Exception {
        java.lang.reflect.Field f = InsertFromJNDIModel.class.getDeclaredField(name);
        f.setAccessible(true);
        return (String) f.get(obj);
    }

    // -------------------------------------------------------------------------
    // Subclass that can call the protected mirror method on any instance
    // -------------------------------------------------------------------------
    static class MirrorHelper extends InsertFromJNDIModel {
        void invokeMirror(InsertFromJNDIModel target, InsertFromJNDIModel source) {
            // protected method can be called from a subclass context
            target.mirror(source);
        }
    }
}
