package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class FileNamePattern_getPrimaryDateTokenConverter_6_SBTest {

    @Test
    public void testGetPrimaryDateTokenConverter() throws Exception {
        // Arrange – a pattern that contains a primary date token
        Context context = new ContextBase();
        FileNamePattern patternWithDate = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", context);

        // Act
        Object primary = patternWithDate.getPrimaryDateTokenConverter();

        // Assert – the primary date token converter should be found and marked as primary
        assertNotNull("Primary DateTokenConverter should not be null for pattern with %d", primary);

        // The DateTokenConverter class is package‑private, so we use reflection to call isPrimary()
        Method isPrimaryMethod = primary.getClass().getMethod("isPrimary");
        boolean isPrimary = (Boolean) isPrimaryMethod.invoke(primary);
        assertTrue("Returned DateTokenConverter must be primary", isPrimary);

        // Arrange – a pattern that does NOT contain any date token
        FileNamePattern patternWithoutDate = new FileNamePattern("log.txt", context);

        // Act & Assert – should return null when no date token is present
        assertNull("Primary DateTokenConverter should be null for pattern without %d",
                patternWithoutDate.getPrimaryDateTokenConverter());
    }
}
