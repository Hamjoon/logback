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
     * test; all other behaviour is inherited from {@link Model}.
     */
    private static class SimpleModel extends Model {
        private String tag;

        @Override
        public String getTag() {
            return tag;
        }

        @Override
        public void setTag(String tag) {
            this.tag = tag;
        }
    }
}
