package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class HardenedObjectInputStream_addToWhitelist_2_SBTest {

    @Test
    public void testAddToWhitelist() throws Exception {
        // Prepare a minimal valid ObjectInputStream header so the constructor succeeds
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.flush(); // writes the stream header
        byte[] data = baos.toByteArray();

        // Create the HardenedObjectInputStream instance with an empty whitelist
        HardenedObjectInputStream h = new HardenedObjectInputStream(
                new ByteArrayInputStream(data),
                Collections.emptyList());

        // Access the private whitelistedClassNames field
        Field whitelistField = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        whitelistField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> whitelist = (Set<String>) whitelistField.get(h);
        int initialSize = whitelist.size();

        // Prepare classes to add to the whitelist
        List<String> toAdd = Arrays.asList("java.lang.String", "java.util.ArrayList");

        // Invoke the protected addToWhitelist method via reflection
        Method addMethod = HardenedObjectInputStream.class.getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(h, toAdd);

        // Verify that the whitelist now contains the newly added class names
        assertEquals("Whitelist size should increase by the number of added entries",
                initialSize + toAdd.size(), whitelist.size());
        assertTrue("Whitelist should contain java.lang.String", whitelist.contains("java.lang.String"));
        assertTrue("Whitelist should contain java.util.ArrayList", whitelist.contains("java.util.ArrayList"));
    }
}
