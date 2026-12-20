import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class OnConsoleStatusListener_getPrintStream_Test {

    // Preserve the original System.out so we can restore it after each test.
    private static final PrintStream ORIGINAL_OUT = System.out;

    class MyPrintStream extends PrintStream {

        MyPrintStream() {
            super(new ByteArrayOutputStream());
        }
    }

    /**
     * Simple subclass of {@link PrintStream} used in a few tests.
     */
//     class MyPrintStream extends PrintStream {

        MyPrintStream() {
            super(new ByteArrayOutputStream());
        }
    }

//     class MyPrintStream extends PrintStream {

        MyPrintStream() {
            super(new ByteArrayOutputStream());
        }
    }

    /**
     * Simple subclass of {@link PrintStream} used in a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        System.setOut(ORIGINAL_OUT);
    }

    @AfterEach
    void teardownAfterEach() {
        System.setOut(ORIGINAL_OUT);
    }

//     @Test
//     void getPrintStream_returnsSystemOut() {
//         // GIVEN
//         OnConsoleStatusListener listener = new OnConsoleStatusListener();
//         // WHEN
//         PrintStream result = listener.getPrintStream();
//         // THEN
//         assertSame(System.out, result, "OnConsoleStatusListener#getPrintStream() should return System.out");
//     }

    /**
     * When System.out has its default value, getPrintStream() should return the same
     * PrintStream instance as System.out.
     */
//     @Test
//     void getPrintStream_returnsSystemOut_default() {
//         // GIVEN
//         OnConsoleStatusListener listener = new OnConsoleStatusListener();
//         // WHEN
//         PrintStream result = listener.getPrintStream();
//         // THEN
//         assertSame(System.out, result, "OnConsoleStatusListener#getPrintStream() should return System.out");
//     }

    /**
     * After redirecting System.out via System.setOut(customPrintStream),
     * getPrintStream() must return the newly set PrintStream.
     */
//     @Test
//     void getPrintStream_returnsCustomPrintStream_afterRedirect() {
//         // GIVEN
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         PrintStream customPrintStream = new PrintStream(baos);
//         System.setOut(customPrintStream);
//         OnConsoleStatusListener listener = new OnConsoleStatusListener();
//         // WHEN
//         PrintStream result = listener.getPrintStream();
//         // THEN
//         assertSame(customPrintStream, result, "After System.setOut(customPrintStream), getPrintStream() should return that instance");
//     }

    /**
     * Redirect System.out twice (first to firstPrintStream, then to secondPrintStream).
     * The method should return the most recently set PrintStream.
     */
//     @Test
//     void getPrintStream_returnsMostRecentAfterMultipleRedirects() {
//         // GIVEN
//         PrintStream firstPrintStream = new PrintStream(new ByteArrayOutputStream());
//         PrintStream secondPrintStream = new PrintStream(new ByteArrayOutputStream());
//         System.setOut(firstPrintStream);
//         System.setOut(secondPrintStream);
//         OnConsoleStatusListener listener = new OnConsoleStatusListener();
//         // WHEN
//         PrintStream result = listener.getPrintStream();
//         // THEN
//         assertSame(secondPrintStream, result, "After two redirects, getPrintStream() should return the most recent PrintStream");
//     }

    /**
     * Set System.out to an instance of a custom subclass of PrintStream.
     * getPrintStream() must return that exact subclass instance, confirming that
     * subclass types are preserved.
     */
//     @Test
//     void getPrintStream_returnsSubclassInstance() {
//         // GIVEN
//         class MyPrintStream extends PrintStream {
// 
//             MyPrintStream() {
//                 super(new ByteArrayOutputStream());
//             }
//         }
//         PrintStream myPrintStreamInstance = new MyPrintStream();
//         System.setOut(myPrintStreamInstance);
//         OnConsoleStatusListener listener = new OnConsoleStatusListener();
//         // WHEN
//         PrintStream result = listener.getPrintStream();
//         // THEN
//         assertSame(myPrintStreamInstance, result, "getPrintStream() should return the exact subclass instance set via System.setOut");
//         assertTrue(result instanceof MyPrintStream, "Returned PrintStream should be an instance of MyPrintStream");
//     }

    /**
     * Even after resetting System.out back to the original stream,
     * getPrintStream() should never return null; it must always return a non‑null PrintStream.
     */
//     @Test
//     void getPrintStream_neverReturnsNull() {
//         // GIVEN
//         PrintStream custom = new PrintStream(new ByteArrayOutputStream());
//         System.setOut(custom);
//         // reset to original
//         System.setOut(ORIGINAL_OUT);
//         OnConsoleStatusListener listener = new OnConsoleStatusListener();
//         // WHEN
//         PrintStream result = listener.getPrintStream();
//         // THEN
//         assertNotNull(result, "getPrintStream() must never return null");
//         assertSame(System.out, result, "After resetting, getPrintStream() should return the current System.out");
//     }
}