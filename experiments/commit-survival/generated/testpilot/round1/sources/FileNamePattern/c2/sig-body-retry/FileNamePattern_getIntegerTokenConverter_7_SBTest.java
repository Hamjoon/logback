package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class FileNamePattern_getIntegerTokenConverter_7_SBTest {

    /**
     * Uses reflection to invoke {@code FileNamePattern#getIntegerTokenConverter()} because the
     * {@code IntegerTokenConverter} inner class is not visible outside {@code FileNamePattern}.
     */
    @Test
    public void testGetIntegerTokenConverter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a pattern that contains an integer token (%i)
        // -----------------------------------------------------------------
        Context ctx = new ContextBase();
        FileNamePattern patternWithInt = new FileNamePattern("log-%i.log", ctx);

        // -----------------------------------------------------------------
        // Act – invoke the private‑return‑type method via reflection
        // -----------------------------------------------------------------
        Method getIntConvMethod = FileNamePattern.class.getDeclaredMethod("getIntegerTokenConverter");
        getIntConvMethod.setAccessible(true);
        Object intConv = getIntConvMethod.invoke(patternWithInt);

        // -----------------------------------------------------------------
        // Assert – the integer token converter should be present
        // -----------------------------------------------------------------
        assertNotNull("IntegerTokenConverter should be present when pattern contains %i", intConv);
        // The concrete class name is implementation‑specific but must end with
        // "$IntegerTokenConverter".  Using the simple name makes the test robust
        // against package‑private visibility.
        assertEquals("IntegerTokenConverter", intConv.getClass().getSimpleName());

        // -----------------------------------------------------------------
        // Arrange – a pattern that does NOT contain an integer token
        // -----------------------------------------------------------------
        FileNamePattern patternWithoutInt = new FileNamePattern("log-%d{yyyy-MM-dd}.log", ctx);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Object missingIntConv = getIntConvMethod.invoke(patternWithoutInt);

        // -----------------------------------------------------------------
        // Assert – no integer token converter should be found
        // -----------------------------------------------------------------
        assertNull("IntegerTokenConverter should be null when pattern does not contain %i", missingIntConv);
    }
}
