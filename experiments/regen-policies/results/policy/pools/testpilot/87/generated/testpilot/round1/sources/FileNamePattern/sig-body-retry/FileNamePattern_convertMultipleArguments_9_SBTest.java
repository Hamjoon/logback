package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_convertMultipleArguments_9_SBTest {

    @Test
    public void testConvertMultipleArguments() {
        // Set up a FileNamePattern that contains a MonoTypedConverter (%i – integer token)
        Context context = new ContextBase();
        FileNamePattern pattern = new FileNamePattern("test-%i.log", context);
        // FileNamePattern does not implement LifeCycle, so no start() call is required.

        // 1) Only the Integer argument should be applied; other types are ignored.
        String result1 = pattern.convertMultipleArguments(new Object[]{"string", 5, 7L});
        assertEquals("test-5.log", result1);

        // 2) Two Integer arguments – both are applicable, so both are concatenated.
        String result2 = pattern.convertMultipleArguments(new Object[]{5, 7});
        assertEquals("test-57.log", result2);

        // 3) No applicable argument – the converter contributes nothing.
        String result3 = pattern.convertMultipleArguments(new Object[]{"abc", 3.14});
        assertEquals("test-.log", result3);
    }
}
