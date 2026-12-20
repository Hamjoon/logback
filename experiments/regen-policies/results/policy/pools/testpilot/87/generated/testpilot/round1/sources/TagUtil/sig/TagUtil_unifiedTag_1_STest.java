package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TagUtil#unifiedTag(Model)}.
 */
public class TagUtil_unifiedTag_1_STest {

    /**
     * Verifies that {@code TagUtil.unifiedTag(Model)} returns the explicit tag
     * when the model provides one, and otherwise derives a tag from the model's
     * class name (removing a trailing "Model" suffix and lower‑casing the first
     * character).
     */
    @Test
    public void testUnifiedTag() {
        // --------------------------------------------------------------------
        // 1. Model with an explicit tag – the method should return that tag.
        // --------------------------------------------------------------------
        Model modelWithTag = Mockito.mock(Model.class);
        Mockito.when(modelWithTag.getTag()).thenReturn("explicitTag");
        String resultWithTag = TagUtil.unifiedTag(modelWithTag);
        assertEquals("explicitTag", resultWithTag);

        // --------------------------------------------------------------------
        // 2. Model without an explicit tag – the method should derive the tag
        //    from the class name.  The test class SimpleModel ends with "Model",
        //    so the expected derived tag is "simple".
        // --------------------------------------------------------------------
        Model modelWithoutTag = new SimpleModel(); // tag is null by default
        String resultWithoutTag = TagUtil.unifiedTag(modelWithoutTag);
        assertEquals("simple", resultWithoutTag);
    }

    /**
     * Minimal {@link Model} implementation used to test the fallback tag
     * derivation logic.  Only {@code getTag}/{@code setTag} are required for the
     * test; all other methods return {@code null} or empty values because they
     * are not consulted by {@code TagUtil.unifiedTag}.
     */
    private static class SimpleModel implements Model {
        private String tag;

        @Override
        public String getTag() {
            return tag;
        }

        @Override
        public void setTag(String tag) {
            this.tag = tag;
        }

        // The remaining Model methods are irrelevant for this test and are
        // therefore implemented as no‑ops or returning null/empty values.

        @Override public Model getParent() { return null; }
        @Override public void setParent(Model parent) {}
        @Override public java.util.List<Model> getChildren() { return java.util.Collections.emptyList(); }
        @Override public void addChild(Model child) {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public java.util.List<ch.qos.logback.core.status.Status> getStatusList() { return java.util.Collections.emptyList(); }
        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void setInError(boolean inError) {}
        @Override public boolean isInError() { return false; }
        @Override public void setContextAware(ch.qos.logback.core.spi.ContextAware contextAware) {}
        @Override public ch.qos.logback.core.spi.ContextAware getContextAware() { return null; }
    }
}
