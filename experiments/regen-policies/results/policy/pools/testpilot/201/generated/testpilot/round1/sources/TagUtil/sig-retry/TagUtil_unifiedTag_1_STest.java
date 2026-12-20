package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.Tag;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link TagUtil#unifiedTag(Model)}.
 */
public class TagUtil_unifiedTag_1_STest {

    @Test
    public void testUnifiedTag() {
        // Model class annotated with @Tag – should return the annotation value.
        Model annotated = new AnnotatedModel();
        assertEquals("myTag", TagUtil.unifiedTag(annotated));

        // Model class without @Tag – should fall back to a lower‑cased simple class name.
        Model plain = new PlainModel();
        assertEquals("plainModel", TagUtil.unifiedTag(plain));
    }

    // -------------------------------------------------------------------------
    // Helper model classes used by the test
    // -------------------------------------------------------------------------

    @Tag("myTag")
    private static class AnnotatedModel extends Model {
        @Override public void addChild(Model child) { }
        @Override public List<Model> getChildren() { return null; }
        @Override public Model getParent() { return null; }
        @Override public void setParent(Model parent) { }
        @Override public String getModelName() { return null; }
        @Override public void setModelName(String name) { }
    }

    // No @Tag annotation – unifiedTag should derive the tag from the class name.
    private static class PlainModel extends Model {
        @Override public void addChild(Model child) { }
        @Override public List<Model> getChildren() { return null; }
        @Override public Model getParent() { return null; }
        @Override public void setParent(Model parent) { }
        @Override public String getModelName() { return null; }
        @Override public void setModelName(String name) { }
    }
}
