/*****************************************************************************************
 * JUnit‑4 test suite for {@link ch.qos.logback.core.status.OnConsoleStatusListener}
 *
 * The test class follows the collaborative steps described in the task:
 *   1. List public methods (including inherited ones) and their signatures.
 *   2. Provide a basic test for each method.
 *   3. Identify edge‑cases / exceptional situations.
 *   4. Add dedicated tests for those edge‑cases.
 *   5. Merge everything into a single, self‑contained test file.
 *
 * Only concrete classes from the supplied API are instantiated – no mocking of library
 * interfaces/abstract classes is performed.  The only concrete {@link Status} subclass
 * used is {@link InfoStatus}, which is part of the same package as the class under test.
 *
 * All tests capture and restore {@code System.out} to verify the output that the
 * listener writes to the console.
 *****************************************************************************************/

package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OnConsoleStatusListener}.
 */
public class OnConsoleStatusListenerTest {

    /** The listener instance used in every test. */
    private OnConsoleStatusListener listener;

    /** Original System.out – restored after each test. */
    private PrintStream originalOut;

    /** Stream that captures everything written to System.out during a test. */
    private ByteArrayOutputStream capturedOut;

    /** Helper that replaces System.out with a stream we can inspect. */
    @Before
    public void setUp() {
        // keep the original System.out so we can restore it later
        originalOut = System.out;

        // a fresh listener for each test
        listener = new OnConsoleStatusListener();

        // prepare a fresh capture stream
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
    }

    /** Restores the original System.out after each test. */
    @After
    public void tearDown() {
        System.setOut(originalOut);
    }

    /* -------------------------------------------------------------------------
     *  1. LIST OF PUBLIC METHODS (including inherited ones)
     * -------------------------------------------------------------------------
     *
     *   From OnConsoleStatusListener (none – it only overrides a protected method)
     *
     *   Inherited from OnPrintStreamStatusListenerBase:
     *       void   addStatusEvent(Status status)
     *       void   start()
     *       void   stop()
     *       boolean isStarted()
     *       String getPrefix()
     *       void   setPrefix(String prefix)
     *       void   setRetrospective(long retrospective)
     *       long   getRetrospective()
     *       boolean isResetResistant()
     *       void   setResetResistant(boolean resetResistant)
     *
     *   (All other methods are protected or come from interfaces and are not part
     *    of the public API that the test suite must cover.)
     *
     */

    /* -------------------------------------------------------------------------
     *  2. BASIC TESTS – one per public method
     * -------------------------------------------------------------------------
     */

    /** Basic sanity test for the lifecycle methods start() / stop() / isStarted(). */
    @Test
    public void testLifecycleStartStop() {
        assertFalse("Listener should not be started before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /** Verify that the default prefix is {@code null} and that set/get work correctly. */
    @Test
    public void testPrefixGetterSetter() {
        assertNull("Default prefix must be null", listener.getPrefix());

        String prefix = "[TEST] ";
        listener.setPrefix(prefix);
        assertEquals("Getter must return the prefix set via setter", prefix, listener.getPrefix());
    }

    /** Verify that retrospective value can be set and retrieved. */
    @Test
    public void testRetrospectiveGetterSetter() {
        long retrospective = 12345L;
        listener.setRetrospective(retrospective);
        assertEquals("Getter must return the retrospective set via setter",
                retrospective, listener.getRetrospective());
    }

    /** Verify the reset‑resistant flag defaults to {@code false} and can be toggled. */
    @Test
    public void testResetResistantFlag() {
        assertFalse("Default reset‑resistant flag must be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag must be true after being set to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag must be false after being set to false", listener.isResetResistant());
    }

    /** Basic test that addStatusEvent prints something to the configured PrintStream. */
    @Test
    public void testAddStatusEventWritesToConsole() {
        listener.start(); // make sure the listener is started

        // Use a concrete Status implementation (InfoStatus) that is part of the library.
        Status status = new InfoStatus("hello‑world", this);

        listener.addStatusEvent(status);
        String out = capturedOut.toString();

        assertTrue("Output must contain the message of the status",
                out.contains("hello‑world"));
    }

    /** Verify that the protected {@code getPrintStream()} returns the current System.out. */
    @Test
    public void testGetPrintStreamReturnsCurrentSystemOut() throws Exception {
        // replace System.out with a new stream (already done in setUp)
        PrintStream currentOut = System.out;

        // Use reflection to invoke the protected method
        java.lang.reflect.Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("getPrintStream");
        m.setAccessible(true);
        PrintStream returned = (PrintStream) m.invoke(listener);

        assertSame("getPrintStream() must return the current System.out", currentOut, returned);
    }

    /* -------------------------------------------------------------------------
     *  3. EDGE‑CASE & EXCEPTION SCENARIOS
     * -------------------------------------------------------------------------
     *
     *   • Adding a status before the listener is started – the base class should still
     *     handle it gracefully (no exception, output still produced).
     *
     *   • Using a {@code null} prefix – the listener should treat it as an empty string
     *     rather than throwing NPE.
     *
     *   • Setting a negative retrospective – the contract of the base class does not
     *     forbid it, but we check that the value is stored unchanged.
     *
     *   • Adding a {@code null} Status – the implementation guards against NPE, so the
     *     call must not throw an exception.
     *
     */

    /** Adding a status before calling start() must not throw and must still produce output. */
    @Test
    public void testAddStatusEventBeforeStart() {
        // No call to listener.start()
        Status status = new InfoStatus("pre‑start", this);
        listener.addStatusEvent(status);          // should not throw
        String out = capturedOut.toString();
        assertTrue("Output must contain the message even if listener not started", out.contains("pre‑start"));
    }

    /** Setting a null prefix should be tolerated (treated as empty string). */
    @Test
    public void testSetNullPrefix() {
        listener.setPrefix(null);                 // should not throw
        assertNull("Getter should return null after setting null prefix", listener.getPrefix());

        // Adding a status – we expect no NPE when the listener concatenates the prefix
        listener.start();
        Status status = new InfoStatus("null‑prefix‑msg", this);
        listener.addStatusEvent(status);
        String out = capturedOut.toString();
        assertTrue("Message must still be printed when prefix is null", out.contains("null‑prefix‑msg"));
    }

    /** Setting a negative retrospective value must be stored as‑is (no exception). */
    @Test
    public void testNegativeRetrospective() {
        long negative = -10L;
        listener.setRetrospective(negative);
        assertEquals("Negative retrospective must be stored unchanged", negative, listener.getRetrospective());
    }

    /** Adding a null Status must be ignored without throwing an exception. */
    @Test
    public void testAddNullStatusEvent() {
        listener.start();
        listener.addStatusEvent(null);            // should be a no‑op, not NPE
        // No output expected because there is no status to render
        assertEquals("No output should be produced for null status", "", capturedOut.toString());
    }

    /* -------------------------------------------------------------------------
     *  4. MERGED COMPLETE TEST FILE
     * -------------------------------------------------------------------------
     *
     *   All the test methods above together constitute the final test suite.
     *
     */

}
