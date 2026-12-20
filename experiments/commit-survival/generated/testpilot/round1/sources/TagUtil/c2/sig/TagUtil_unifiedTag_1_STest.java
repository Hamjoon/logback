package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TagUtil#unifiedTag(Model)}.
 */
public class TagUtil_unifiedTag_1_STest {

    @Test
    public void testUnifiedTag() {
        // -----------------------------------------------------------------
        // 1) Verify that a non‑null model returns its tag name.
        // -----------------------------------------------------------------
        Model modelWithTag = Mockito.mock(Model.class);
        Mockito.when(modelWithTag.getTagName()).thenReturn("customTag");
        String tag = TagUtil.unifiedTag(modelWithTag);
        assertEquals("customTag", tag);

        // -----------------------------------------------------------------
        // 2) Verify that a null argument is handled gracefully (returns null).
        // -----------------------------------------------------------------
        assertNull(TagUtil.unifiedTag(null));
    }
}
