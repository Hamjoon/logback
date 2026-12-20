package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ViewStatusMessagesServletBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ViewStatusMessagesServletBase#abbreviatedOrigin(Status)}.
 */
public class ViewStatusMessagesServletBase_abbreviatedOrigin_6_SBTest {

    /**
     * Verifies that {@code abbreviatedOrigin} returns:
     * <ul>
     *   <li>{@code null} when the status origin is {@code null}</li>
     *   <li>the simple class name when the origin's fully‑qualified name contains a dot</li>
     *   <li>the full name when no dot is present (this case is exercised by a synthetic class created
     *       with a custom class loader)</li>
     * </ul>
     */
    @Test
    public void testAbbreviatedOrigin() throws Exception {
        // -----------------------------------------------------------------
        // Create a concrete instance of the abstract servlet base.
        // -----------------------------------------------------------------
        ViewStatusMessagesServletBase servlet = new ViewStatusMessagesServletBase() {
            @Override
            protected StatusManager getStatusManager() {
                // Not needed for this test.
                return null;
            }
        };

        // -----------------------------------------------------------------
        // 1) Origin is null → result must be null.
        // -----------------------------------------------------------------
        Status statusWithNullOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithNullOrigin.getOrigin()).thenReturn(null);
        assertNull("abbreviatedOrigin should return null when origin is null",
                servlet.abbreviatedOrigin(statusWithNullOrigin));

        // -----------------------------------------------------------------
        // 2) Origin has a fully‑qualified class name (e.g. java.lang.String).
        //    Expected result is the simple class name ("String").
        // -----------------------------------------------------------------
        Status statusWithStringOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithStringOrigin.getOrigin()).thenReturn("a string"); // String instance
        assertEquals("String",
                servlet.abbreviatedOrigin(statusWithStringOrigin));

        // -----------------------------------------------------------------
        // 3) Origin class name contains no dot.
        //    We create a synthetic class whose binary name lacks a dot by using a
        //    custom class loader that defines the class in the default (unnamed) package.
        // -----------------------------------------------------------------
        Class<?> noPackageClass = new ClassLoader(null) {
            byte[] classBytes = {
                    // Minimal bytecode for: public class NoPkgClass {}
                    (byte)0xCA, (byte)0xFE, (byte)0xBA, (byte)0xBE, // magic
                    0x00, 0x00, 0x00, 0x34,                         // version
                    0x00, 0x0D,                                     // constant pool count
                    // 1: Class #2
                    0x07, 0x00, 0x02,
                    // 2: Utf8 "NoPkgClass"
                    0x01, 0x00, 0x0A, 'N','o','P','k','g','C','l','a','s','s',
                    // 3: Class #4 (java/lang/Object)
                    0x07, 0x00, 0x04,
                    // 4: Utf8 "java/lang/Object"
                    0x01, 0x00, 0x10,'j','a','v','a','/','l','a','n','g','/','O','b','j','e','c','t',
                    // 5: Utf8 "<init>"
                    0x01, 0x00, 0x06,'<','i','n','i','t','>',
                    // 6: Utf8 "()V"
                    0x01, 0x00, 0x03,'(',' )','V',
                    // 7: Utf8 "Code"
                    0x01, 0x00, 0x04,'C','o','d','e',
                    // 8: Methodref #3.#5
                    0x0A, 0x00, 0x03, 0x00, 0x05,
                    // 9: NameAndType #5:#6
                    0x0C, 0x00, 0x05, 0x00, 0x06,
                    // 10: Method #1.<init> : ()V
                    0x01, 0x00, 0x01,'<',
                    // Access flags, this class, super class, interfaces count
                    0x00, 0x21, 0x00, 0x01, 0x00, 0x03, 0x00, 0x00,
                    // Fields count
                    0x00, 0x00,
                    // Methods count
                    0x00, 0x01,
                    // Method: public <init>()
                    0x00, 0x01, 0x00, 0x09, 0x00, 0x0A,
                    // Attributes count
                    0x00, 0x01,
                    // Code attribute
                    0x00, 0x07, // name_index = "Code"
                    0x00, 0x00, 0x00, 0x11, // length
                    0x02, 0xAC, // max_stack, max_locals
                    0x00, 0x00, 0x00, 0x05, // code length
                    0x2A, 0xB7, 0x00, 0x08, 0xB1, // aload_0; invokespecial; return
                    0x00, 0x00, // exception table length
                    0x00, 0x00  // attributes count
            };
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("NoPkgClass".equals(name)) {
                    return defineClass(name, classBytes, 0, classBytes.length);
                }
                return super.loadClass(name);
            }
        }.loadClass("NoPkgClass");

        Object noPkgInstance = noPackageClass.getDeclaredConstructor().newInstance();

        Status statusWithNoPkgOrigin = Mockito.mock(Status.class);
        Mockito.when(statusWithNoPkgOrigin.getOrigin()).thenReturn(noPkgInstance);

        // The class name returned by Class#getName() for a class in the default package is just the simple name.
        assertEquals("NoPkgClass",
                servlet.abbreviatedOrigin(statusWithNoPkgOrigin));
    }
}
