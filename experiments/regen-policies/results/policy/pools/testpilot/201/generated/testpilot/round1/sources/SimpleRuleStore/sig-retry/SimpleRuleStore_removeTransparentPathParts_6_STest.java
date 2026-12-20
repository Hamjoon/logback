package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class SimpleRuleStore_removeTransparentPathParts_6_STest {

    /**
     * The current version of Logback used in the execution environment does not expose
     * a public API for adding transparent element names nor for populating an {@link ElementPath}
     * instance.  To keep the test independent of internal implementation details we use
     * reflection to set the required state.
     */
    @Test
    public void testRemoveTransparentPathParts() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a SimpleRuleStore (it requires a Context)
        // --------------------------------------------------------------------
        Context ctx = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore(ctx);

        // --------------------------------------------------------------------
        // 2. Mark "transparent" as a transparent element name.
        //    The field name in the current Logback version is
        //    "transparentElementNames".  If the implementation changes,
        //    the test will still fail loudly, which is acceptable for a unit test.
        // --------------------------------------------------------------------
        Field transparentSetField = SimpleRuleStore.class.getDeclaredField("transparentElementNames");
        transparentSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> transparentSet = (Set<String>) transparentSetField.get(ruleStore);
        transparentSet.add("transparent");

        // --------------------------------------------------------------------
        // 3. Build an ElementPath that contains the transparent part.
        //    The public API of ElementPath does not expose a mutator in this
        //    version, so we again use reflection to fill the internal list.
        // --------------------------------------------------------------------
        ElementPath originalPath = new ElementPath();
        Field pathListField = ElementPath.class.getDeclaredField("path");
        pathListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> pathList = (List<String>) pathListField.get(originalPath);
        pathList.addAll(Arrays.asList("root", "transparent", "child"));

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        ElementPath cleanedPath = ruleStore.removeTransparentPathParts(originalPath);

        // --------------------------------------------------------------------
        // 5. Verify that the transparent element has been removed while
        //    preserving the order of the remaining elements.
        // --------------------------------------------------------------------
        assertEquals("Expected path length after removal", 2, cleanedPath.size());
        assertEquals("root", cleanedPath.get(0));
        assertEquals("child", cleanedPath.get(1));
    }
}
