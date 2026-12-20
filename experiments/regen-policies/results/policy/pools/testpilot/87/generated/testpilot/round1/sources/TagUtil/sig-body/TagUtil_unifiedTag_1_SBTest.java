package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.util.TagUtil;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class TagUtil_unifiedTag_1_SBTest {

    @Test
    public void testUnifiedTag() {
        // Case 1: tag starts with an uppercase letter – should be converted to lower case first char
        Model upperModel = Mockito.mock(Model.class);
        Mockito.when(upperModel.getTag()).thenReturn("Hello");
        String resultUpper = TagUtil.unifiedTag(upperModel);
        assertEquals("hello", resultUpper);

        // Case 2: tag starts with a lowercase letter – should be returned unchanged
        Model lowerModel = Mockito.mock(Model.class);
        Mockito.when(lowerModel.getTag()).thenReturn("world");
        String resultLower = TagUtil.unifiedTag(lowerModel);
        assertEquals("world", resultLower);
    }
}
