package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusUtil#noXMLParsingErrorsOccurred(long)}.
 *
 * The test verifies that the method returns {@code true} when no XML‑parsing
 * errors have been recorded (or when they are older than the supplied
 * threshold) and {@code false} as soon as a recent XML‑parsing error is
 * present.
 */
public class StatusUtil_noXMLParsingErrorsOccurred_8_SBTest {

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        // Arrange ------------------------------------------------------------
        // Mock a Context – the concrete implementation is not needed for this test.
        Context mockContext = Mockito.mock(Context.class);

        // Create the StatusUtil instance under test.
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // Use a threshold of 0 so that *any* status added will be considered recent.
        long threshold = 0L;

        // Act & Assert --------------------------------------------------------
        // 1. No statuses at all → should report no XML parsing errors.
        assertTrue("Expected no XML parsing errors when none have been added",
                statusUtil.noXMLParsingErrorsOccurred(threshold));

        // 2. Add a generic error that is NOT an XML parsing error.
        Status genericError = new Status(Status.ERROR, "Some other error", this);
        statusUtil.add(genericError);
        assertTrue("Expected no XML parsing errors after adding a non‑XML error",
                statusUtil.noXMLParsingErrorsOccurred(threshold));

        // 3. Add an XML parsing error status.
        Status xmlError = new Status(Status.ERROR, "XML parsing error: invalid element", this);
        statusUtil.add(xmlError);
        assertFalse("Expected XML parsing errors to be detected after adding one",
                statusUtil.noXMLParsingErrorsOccurred(threshold));

        // 4. Verify that a future call with a threshold newer than the error timestamp
        //    reports no errors (simulating that the error is now considered old).
        long futureThreshold = System.currentTimeMillis() + 1000L; // after the error timestamps
        assertTrue("Expected no XML parsing errors when threshold is newer than error timestamps",
                statusUtil.noXMLParsingErrorsOccurred(futureThreshold));
    }
}
