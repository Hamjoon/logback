package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class FileNamePattern_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Create a simple Context implementation required by the FileNamePattern constructor
        Context context = new ContextBase();

        // Two patterns that are textually identical should produce equal hash codes
        FileNamePattern patternA1 = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);
        FileNamePattern patternA2 = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", context);

        // A different pattern should (very likely) produce a different hash code
        FileNamePattern patternB = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);

        // hashCode must be consistent across multiple invocations
        int hashA1First = patternA1.hashCode();
        int hashA1Second = patternA1.hashCode();
        assertEquals("hashCode should be deterministic", hashA1First, hashA1Second);

        // Equal objects must have equal hash codes
        assertEquals("Identical patterns must have equal hash codes", patternA1.hashCode(), patternA2.hashCode());

        // Different patterns should (in practice) have different hash codes
        // This is not a strict requirement of hashCode, but it helps catch accidental collisions
        assertNotEquals("Different patterns should have different hash codes", patternA1.hashCode(), patternB.hashCode());
    }
}
