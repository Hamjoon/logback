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
        Model upperCaseModel = Mockito.mock(Model.class);
        Mockito.when(upperCaseModel.getTag()).thenReturn("Hello");
        String unifiedUpper = TagUtil.unifiedTag(upperCaseModel);
        assertEquals("hello", unifiedUpper);

        // Case 2: tag starts with a lowercase letter – should be returned unchanged
        Model lowerCaseModel = Mockito.mock(Model.class);
        Mockito.when(lowerCaseModel.getTag()).thenReturn("world");
        String unifiedLower = TagUtil.unifiedTag(lowerCaseModel);
        assertEquals("world", unifiedLower);
    }
}
