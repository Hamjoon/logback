package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Tests for {@link TeeOutputStream#write(int)}.
 */
public class TeeOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws IOException {
        // ----- Scenario 1: target PrintStream is present -----
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream mockTarget = Mockito.mock(PrintStream.class);
        TeeOutputStream tee = new TeeOutputStream(baos, mockTarget);

        int byteToWrite = 'A'; // 0x41
        tee.write(byteToWrite);

        // Verify that the byte was written to the internal ByteArrayOutputStream
        byte[] baosContent = baos.toByteArray();
        assertThat("ByteArrayOutputStream should contain exactly one byte", baosContent, arrayWithSize(1));
        assertEquals("Byte written to baos should match the input", (byte) byteToWrite, baosContent[0]);

        // Verify that the byte was also written to the target PrintStream
        Mockito.verify(mockTarget, Mockito.times(1)).write(byteToWrite);

        // ----- Scenario 2: target PrintStream is null -----
        ByteArrayOutputStream baosOnly = new ByteArrayOutputStream();
        TeeOutputStream teeNoTarget = new TeeOutputStream(baosOnly, null);

        int anotherByte = 0x7F;
        teeNoTarget.write(anotherByte);

        // Verify that the byte was written only to the internal ByteArrayOutputStream
        byte[] baosOnlyContent = baosOnly.toByteArray();
        assertThat("ByteArrayOutputStream should contain exactly one byte when target is null",
                baosOnlyContent, arrayWithSize(1));
        assertEquals("Byte written to baos should match the input when target is null",
                (byte) anotherByte, baosOnlyContent[0]);
        // No interaction to verify for a null target (nothing to mock)
    }
}
