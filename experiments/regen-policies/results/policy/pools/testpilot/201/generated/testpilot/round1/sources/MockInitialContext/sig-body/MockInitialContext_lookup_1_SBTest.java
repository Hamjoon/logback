package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;

import javax.naming.NamingException;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class MockInitialContext_lookup_1_SBTest {

    @Test
    public void testLookup() throws Exception {
        // create the mock context
        MockInitialContext ctx = new MockInitialContext();

        // use reflection to obtain the internal map and seed it with a known entry
        Field mapField = MockInitialContext.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) mapField.get(ctx);
        map.put("existingKey", "expectedValue");

        // 1. lookup with a valid key should return the associated value
        Object result = ctx.lookup("existingKey");
        assertEquals("expectedValue", result);

        // 2. lookup with a key that is not bound should return null
        assertNull(ctx.lookup("nonExistingKey"));

        // 3. lookup with a null name should also return null (as per implementation)
        assertNull(ctx.lookup(null));
    }
}
