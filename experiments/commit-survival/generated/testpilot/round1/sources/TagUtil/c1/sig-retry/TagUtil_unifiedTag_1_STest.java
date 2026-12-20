package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class TagUtil_unifiedTag_1_STest {

    @Test
    public void testUnifiedTag() {
        // Normal case – the model returns a non‑null tag
        Model model = Mockito.mock(Model.class);
        Mockito.when(model.getTag()).thenReturn("myTag");
        String tag = TagUtil.unifiedTag(model);
        assertEquals("myTag", tag);

        // Edge case – the model returns a null tag
        // TagUtil.unifiedTag() dereferences the tag, so a NullPointerException is expected
        Model nullTagModel = Mockito.mock(Model.class);
        Mockito.when(nullTagModel.getTag()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> TagUtil.unifiedTag(nullTagModel));

        // Edge case – the argument itself is null
        // The method guards against a null model and returns null
        assertNull(TagUtil.unifiedTag(null));
    }
}
