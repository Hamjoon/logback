package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_hashCode_9_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // create two instances
        InsertFromJNDIModel modelA = new InsertFromJNDIModel();
        InsertFromJNDIModel modelB = new InsertFromJNDIModel();

        // set identical values for the fields used in hashCode()
        setField(modelA, "as", "someAs");
        setField(modelA, "envEntryName", "myEntry");
        setField(modelA, "scopeStr", "global");

        setField(modelB, "as", "someAs");
        setField(modelB, "envEntryName", "myEntry");
        setField(modelB, "scopeStr", "global");

        // hashCodes must be equal for equal state
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        assertEquals("Hash codes should be equal for identical field values", hashA, hashB);

        // change one field in modelB and verify hashCode changes
        setField(modelB, "scopeStr", "local");
        int hashBModified = modelB.hashCode();
        assertThat("Hash code should change when a contributing field changes",
                hashBModified, Matchers.not(Matchers.equalTo(hashA)));
    }

    /**
     * Utility to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
