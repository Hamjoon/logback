package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DummyEncoder#headerBytes()}.
 */
public class DummyEncoder_headerBytes_6_SBTest {

    @Test
    public void testHeaderBytes() {
        // Arrange: create a spy of DummyEncoder and stub the header() method
        DummyEncoder encoder = Mockito.spy(new DummyEncoder());
        byte[] expectedHeader = new byte[] { 10, 20, 30, 40 };
        // Use doReturn to avoid calling the real method
        Mockito.doReturn(expectedHeader).when(encoder).header();

        // Act: invoke the method under test
        byte[] actualHeader = encoder.headerBytes();

        // Assert: the returned array must be exactly the stubbed header
        assertArrayEquals("headerBytes() should return the same bytes as header()", expectedHeader, actualHeader);

        // Verify that header() was indeed called once by headerBytes()
        Mockito.verify(encoder, Mockito.times(1)).header();
    }
}
