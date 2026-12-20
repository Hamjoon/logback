package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;

/**
 * Fixed version of {@code TeeOutputStream_write_1_SBTest}.
 *
 * <p>The original test tried to use a constructor that does not exist
 * ( {@code new TeeOutputStream(OutputStream, PrintStream)} ) and also used
 * {@code MatcherAssert.assertThat(..., arrayWithSize(...))} which is only
 * applicable to {@code Object[]} arrays.  The real {@code TeeOutputStream}
 * in Logback has a single‑argument constructor that takes the *target*
 * {@link PrintStream}; the primary stream is {@link System#out}.  To verify
 * the data written to the primary stream we temporarily replace
 * {@code System.out} with a {@link PrintStream} that writes into a
 * {@link ByteArrayOutputStream}.</p>
 */
public class TeeOutputStream_write_1_SBTest {

    private PrintStream originalOut;

    @Before
    public void setUp() {
        // Preserve the original System.out so we can restore it later.
        originalOut = System.out;
    }

    @After
    public void tearDown() {
        // Restore the original System.out after each test to avoid side effects.
        System.setOut(originalOut);
    }

    @Test
    public void testWrite() throws IOException {
        // -----------------------------------------------------------------
        // Scenario 1: target PrintStream is non‑null
        // -----------------------------------------------------------------
        ByteArrayOutputStream primaryBaos = new ByteArrayOutputStream();
        PrintStream primaryPrintStream = new PrintStream(primaryBaos);
        System.setOut(primaryPrintStream);               // redirect System.out

        PrintStream mockTarget = Mockito.mock(PrintStream.class);
        TeeOutputStream tee = new TeeOutputStream(mockTarget);

        int testByte = 'A'; // 65
        tee.write(testByte);

        // Verify that the byte was written to the primary (System.out) stream.
        byte[] primaryResult = primaryBaos.toByteArray();
        assertEquals("Primary ByteArrayOutputStream should contain exactly one byte", 1, primaryResult.length);
        assertEquals("Byte written to primary stream should match the input", (byte) testByte, primaryResult[0]);

        // Verify that the byte was also written to the target PrintStream.
        Mockito.verify(mockTarget, times(1)).write(testByte);

        // -----------------------------------------------------------------
        // Scenario 2: target PrintStream is null
        // -----------------------------------------------------------------
        ByteArrayOutputStream primaryBaos2 = new ByteArrayOutputStream();
        System.setOut(new PrintStream(primaryBaos2));    // redirect System.out again

        TeeOutputStream teeNullTarget = new TeeOutputStream(null);
        teeNullTarget.write(testByte);

        // Verify that the byte was written only to the primary stream.
        byte[] primaryResult2 = primaryBaos2.toByteArray();
        assertEquals("Primary ByteArrayOutputStream should contain exactly one byte when target is null",
                1, primaryResult2.length);
        assertEquals("Byte written to primary stream should match the input even when target is null",
                (byte) testByte, primaryResult2[0]);

        // No interaction verification is needed for a null target – just ensure no exception.
    }
}
