package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NamedModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two instances of NamedModel
        NamedModel modelA = new NamedModel();
        NamedModel modelB = new NamedModel();

        // Access the private 'name' field via reflection
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);

        // ---- Scenario 1: same non‑null name ----
        nameField.set(modelA, "sameName");
        nameField.set(modelB, "sameName");
        int hashA1 = modelA.hashCode();
        int hashB1 = modelB.hashCode();
        assertEquals("Hash codes should be equal when names are equal", hashA1, hashB1);

        // ---- Scenario 2: different non‑null name ----
        nameField.set(modelB, "differentName");
        int hashB2 = modelB.hashCode();
        assertNotEquals("Hash codes should differ when names differ", hashA1, hashB2);

        // ---- Scenario 3: both names null ----
        nameField.set(modelA, null);
        nameField.set(modelB, null);
        int hashA3 = modelA.hashCode();
        int hashB3 = modelB.hashCode();
        assertEquals("Hash codes should be equal when both names are null", hashA3, hashB3);
    }
}
