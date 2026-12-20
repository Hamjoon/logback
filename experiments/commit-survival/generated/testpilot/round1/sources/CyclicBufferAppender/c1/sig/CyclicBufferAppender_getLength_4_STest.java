// Use this package and copy the imports your test needs.
package ch.qos.logback.core.read;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.read.CyclicBufferAppender
// public int getLength()
public class CyclicBufferAppender_getLength_4_STest {

    @Test
    public void testGetLength() {
        // Verify the default length (should be a positive number)
        CyclicBufferAppender<Object> defaultAppender = new CyclicBufferAppender<>();
        defaultAppender.start(); // initialise the internal CyclicBuffer
        int defaultLength = defaultAppender.getLength();
        assertTrue("Default length should be greater than 0", defaultLength > 0);

        // Verify a custom length after setting maxSize
        CyclicBufferAppender<Object> customAppender = new CyclicBufferAppender<>();
        customAppender.setMaxSize(7); // set a known buffer size
        customAppender.start(); // initialise with the new size
        assertEquals("Custom length should match the set max size", 7, customAppender.getLength());
    }
}
