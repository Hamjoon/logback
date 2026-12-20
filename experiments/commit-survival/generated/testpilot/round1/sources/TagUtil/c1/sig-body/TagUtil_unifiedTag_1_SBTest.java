package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.util.TagUtil;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class TagUtil_unifiedTag_1_SBTest {

    @Test
    public void testUnifiedTag() {
        // Case 1: tag starts with an uppercase letter – should be lower‑cased
        Model upperModel = Mockito.mock(Model.class);
        Mockito.when(upperModel.getTag()).thenReturn("Hello");
        String unifiedUpper = TagUtil.unifiedTag(upperModel);
        assertEquals("hello", unifiedUpper);

        // Case 2: tag already starts with a lowercase letter – should be unchanged
        Model lowerModel = Mockito.mock(Model.class);
        Mockito.when(lowerModel.getTag()).thenReturn("world");
        String unifiedLower = TagUtil.unifiedTag(lowerModel);
        assertEquals("world", unifiedLower);
    }
}
