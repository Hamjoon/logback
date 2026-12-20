package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link MockInitialContext#lookup(String)}.
 */
public class MockInitialContext_lookup_1_SBTest {

    @Test
    public void testLookup() throws Exception {
        // Create the context
        MockInitialContext ctx = new MockInitialContext();

        // Verify that a null name returns null
        // Cast null to String to avoid ambiguity with InitialContext.lookup(Name)
        assertNull("lookup(null) should return null", ctx.lookup((String) null));

        // Use reflection to inject a known binding into the internal map
        Field mapField = MockInitialContext.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> internalMap = (Map<String, Object>) mapField.get(ctx);
        internalMap.put("myKey", "myValue");

        // Verify that lookup returns the bound object
        Object result = ctx.lookup("myKey");
        assertThat("lookup should return the object bound to the given name",
                result, Matchers.equalTo("myValue"));

        // Verify that lookup of an unknown name returns null (map.get returns null)
        assertNull("lookup of an unknown name should return null", ctx.lookup("unknown"));
    }
}
