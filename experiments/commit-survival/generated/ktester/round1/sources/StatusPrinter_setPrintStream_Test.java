package ch.qos.logback.core.util;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusPrinter_setPrintStream_Test {

    /**
     * Stream that captures everything printed by {@link StatusPrinter}.
     */
    private ByteArrayOutputStream outputStream;

    /**
     * PrintStream that wraps {@link #outputStream} and will be injected into {@link StatusPrinter}.
     */
    private PrintStream testPrintStream;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a fresh in‑memory stream for every test.
        outputStream = new ByteArrayOutputStream();
        testPrintStream = new PrintStream(outputStream);
        // Redirect StatusPrinter to our stream.
        StatusPrinter.setPrintStream(testPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the default System.out to avoid side‑effects for other tests.
        StatusPrinter.setPrintStream(System.out);
        // Help GC – not strictly required but keeps the pattern clean.
        testPrintStream = null;
        outputStream = null;
    }

    /**
     * Verifies that {@link StatusPrinter#setPrintStream(PrintStream)} actually changes the
     * destination used by the static printing methods.
     */
    @Test
    void testSetPrintStreamChangesOutputDestination() {
        // GIVEN a context with a single INFO status
        Context context = new ContextBase();
        context.getStatusManager().add(new InfoStatus("test-message", this));
        // WHEN the context is printed
        StatusPrinter.print(context);
        // THEN the printed text must be captured by our ByteArrayOutputStream
        String result = outputStream.toString();
        assertTrue(result.contains("|-INFO in " + this.getClass().getName()), "Printed output should contain the INFO status line");
        assertTrue(result.contains("test-message"), "Printed output should contain the original status message");
    }

    @Test
    void testSetPrintStreamStoresNonNullInstance() throws Exception {
        PrintStream custom = new PrintStream(new ByteArrayOutputStream());
        StatusPrinter.setPrintStream(custom);
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream actual = (PrintStream) psField.get(null);
        assertSame(custom, actual, "The static field should reference the exact PrintStream passed in");
    }

    @Test
    void testSetPrintStreamAcceptsNull() throws Exception {
        // first set a non‑null stream to ensure we are overwriting something
        StatusPrinter.setPrintStream(new PrintStream(new ByteArrayOutputStream()));
        // now set null
        StatusPrinter.setPrintStream(null);
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream actual = (PrintStream) psField.get(null);
        assertNull(actual, "The static field should be null after passing null");
    }

    @Test
    void testSecondCallOverridesFirst() throws Exception {
        PrintStream first = new PrintStream(new ByteArrayOutputStream());
        PrintStream second = new PrintStream(new ByteArrayOutputStream());
        StatusPrinter.setPrintStream(first);
        StatusPrinter.setPrintStream(second);
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream actual = (PrintStream) psField.get(null);
        assertSame(second, actual, "The second call must overwrite the first PrintStream");
    }

    @Test
    void testSetPrintStreamDoesNotThrow() {
        // The method is void and should never throw; just invoke it.
        assertDoesNotThrow(() -> StatusPrinter.setPrintStream(new PrintStream(new ByteArrayOutputStream())), "Calling setPrintStream with a valid PrintStream must not throw");
    }

    @Test
    void testSetPrintStreamSameInstanceTwice() throws Exception {
        PrintStream same = new PrintStream(new ByteArrayOutputStream());
        StatusPrinter.setPrintStream(same);
        // second call with the same instance
        StatusPrinter.setPrintStream(same);
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream actual = (PrintStream) psField.get(null);
        assertSame(same, actual, "Reference should remain the same after setting the identical instance again");
    }

    @Test
    void testSetPrintStreamWithAnonymousSubclass() throws Exception {
        PrintStream subclass = new PrintStream(new ByteArrayOutputStream()) {

            @Override
            public void close() {
                // custom behaviour – just delegate
                super.close();
            }
        };
        StatusPrinter.setPrintStream(subclass);
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream actual = (PrintStream) psField.get(null);
        assertSame(subclass, actual, "The static field must hold the anonymous subclass instance");
    }

    @Test
    void testSetPrintStreamWithMockitoMock() throws Exception {
        PrintStream mock = org.mockito.Mockito.mock(PrintStream.class);
        StatusPrinter.setPrintStream(mock);
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream actual = (PrintStream) psField.get(null);
        assertSame(mock, actual, "The static field should reference the Mockito mock instance");
    }

    @Test
    void testSetPrintStreamWithClosedPrintStream() throws Exception {
        PrintStream closed = new PrintStream(new ByteArrayOutputStream());
        // close it before passing
        closed.close();
        // The method should accept it without throwing
        assertDoesNotThrow(() -> StatusPrinter.setPrintStream(closed), "Setting a closed PrintStream must not raise an exception");
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream actual = (PrintStream) psField.get(null);
        assertSame(closed, actual, "The static field should hold the closed PrintStream instance");
    }

    @Test
    void testConcurrentSetPrintStreamCalls() throws Exception {
        PrintStream stream1 = new PrintStream(new ByteArrayOutputStream());
        PrintStream stream2 = new PrintStream(new ByteArrayOutputStream());
        CountDownLatch startLatch = new CountDownLatch(1);
        Thread t1 = new Thread(() -> {
            try {
                startLatch.await();
                StatusPrinter.setPrintStream(stream1);
            } catch (InterruptedException ignored) {
            }
        });
        Thread t2 = new Thread(() -> {
            try {
                startLatch.await();
                StatusPrinter.setPrintStream(stream2);
            } catch (InterruptedException ignored) {
            }
        });
        t1.start();
        t2.start();
        // Release both threads simultaneously
        startLatch.countDown();
        t1.join();
        t2.join();
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream actual = (PrintStream) psField.get(null);
        // The final value must be one of the two streams; no exception means thread‑safety is not required.
        assertTrue(actual == stream1 || actual == stream2, "After concurrent updates, the static field must be either of the supplied streams");
    }

    @Test
    void testMessagePrintedThroughCustomPrintStream() {
        // Prepare a fresh stream that we can inspect after printing
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream custom = new PrintStream(baos);
        StatusPrinter.setPrintStream(custom);
        // Minimal context with a single INFO status containing a known message
        Context ctx = new ContextBase();
        ctx.getStatusManager().add(new InfoStatus("Test message", this));
        // Trigger printing
        StatusPrinter.print(ctx);
        String output = baos.toString();
        assertTrue(output.contains("Test message"), "The custom PrintStream must receive the status message");
        assertTrue(output.contains("|-INFO in " + this.getClass().getName()), "The output should contain the formatted INFO line");
    }
}