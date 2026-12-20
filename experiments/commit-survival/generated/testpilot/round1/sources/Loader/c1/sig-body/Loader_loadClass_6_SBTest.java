package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#loadClass(String, Context)}.
 */
public class Loader_loadClass_6_SBTest {

    // A simple dummy class used for successful loading.
    public static class Dummy {}

    @Test
    public void testLoadClass() throws Exception {
        // Arrange
        Context mockContext = Mockito.mock(Context.class);
        String dummyClassName = Dummy.class.getName();

        // Act – successful load
        Class<?> loaded = Loader.loadClass(dummyClassName, mockContext);

        // Assert – the returned class must be the Dummy class
        assertEquals("Loaded class should be Dummy", Dummy.class, loaded);

        // Act & Assert – loading a non‑existent class must throw ClassNotFoundException
        String bogusClassName = "com.example.DoesNotExist";
        try {
            Loader.loadClass(bogusClassName, mockContext);
            fail("Expected ClassNotFoundException for class: " + bogusClassName);
        } catch (ClassNotFoundException e) {
            // expected – optionally verify the message contains the class name
            assertTrue(e.getMessage().contains(bogusClassName));
        }
    }
}
