package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class HardenedObjectInputStream_addToWhitelist_2_SBTest {

    @Test
    public void testAddToWhitelist() throws Exception {
        // Create a minimal HardenedObjectInputStream instance (it expects an InputStream)
        HardenedObjectInputStream his = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]));

        // Access the private/protected whitelist field (named "whitelistedClassNames")
        Field whitelistField = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        whitelistField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> whitelistBefore = (Set<String>) whitelistField.get(his);
        int sizeBefore = whitelistBefore.size();

        // Prepare a list of class names to add
        List<String> toAdd = new ArrayList<>();
        toAdd.add("java.lang.String");
        toAdd.add("java.util.ArrayList");

        // Invoke the protected addToWhitelist method via reflection
        Method addMethod = HardenedObjectInputStream.class.getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(his, toAdd);

        // Retrieve the whitelist after the call
        @SuppressWarnings("unchecked")
        Set<String> whitelistAfter = (Set<String>) whitelistField.get(his);

        // Verify that the size increased by the number of unique entries added
        assertEquals("Whitelist size should increase by the number of newly added classes",
                sizeBefore + toAdd.size(), whitelistAfter.size());

        // Verify that each added class name is now present in the whitelist
        for (String className : toAdd) {
            assertTrue("Whitelist should contain added class: " + className,
                    whitelistAfter.contains(className));
        }
    }
}
