package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Fixed test for {@link HardenedObjectInputStream#addToWhitelist(java.util.List)}.
 *
 * The original test failed because {@link HardenedObjectInputStream} does not have a
 * constructor that accepts only an {@link java.io.InputStream}. The class provides
 * constructors that also require an initial whitelist (either a {@code String[]}
 * or a {@code List<String>}). This version supplies an empty whitelist and
 * adjusts the size‑assertion to account for the possibility that some class names
 * might already be present in the default whitelist.
 */
public class HardenedObjectInputStream_addToWhitelist_2_SBTest {

    @Test
    public void testAddToWhitelist() throws Exception {
        // Create a HardenedObjectInputStream with an *empty* initial whitelist.
        List<String> emptyWhitelist = Collections.emptyList();
        HardenedObjectInputStream his =
                new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), emptyWhitelist);

        // Access the private whitelist field (named "whitelistedClassNames").
        Field whitelistField = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        whitelistField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> whitelistBefore = (Set<String>) whitelistField.get(his);
        int sizeBefore = whitelistBefore.size();

        // Prepare a list of class names to add.
        List<String> toAdd = new ArrayList<>();
        toAdd.add("java.lang.String");
        toAdd.add("java.util.ArrayList");

        // Invoke the protected addToWhitelist method via reflection.
        Method addMethod = HardenedObjectInputStream.class.getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(his, toAdd);

        // Retrieve the whitelist after the call.
        @SuppressWarnings("unchecked")
        Set<String> whitelistAfter = (Set<String>) whitelistField.get(his);

        // Determine how many of the supplied class names were *actually* new.
        long newlyAdded = toAdd.stream().filter(c -> !whitelistBefore.contains(c)).count();

        // Verify that the size increased by the number of newly added unique entries.
        assertEquals(
                "Whitelist size should increase by the number of newly added classes",
                sizeBefore + newlyAdded,
                whitelistAfter.size()
        );

        // Verify that each added class name is now present in the whitelist.
        for (String className : toAdd) {
            assertTrue("Whitelist should contain added class: " + className,
                    whitelistAfter.contains(className));
        }
    }
}
