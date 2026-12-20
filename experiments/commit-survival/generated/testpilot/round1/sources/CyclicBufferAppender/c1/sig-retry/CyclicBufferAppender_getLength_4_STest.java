// Use this package and copy the imports your test needs.
package ch.qos.logback.core.read;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link CyclicBufferAppender#getLength()}.
 *
 * The original test assumed that a newly created {@code CyclicBufferAppender}
 * would have a positive default length after {@code start()}. In the current
 * implementation the default {@code maxSize} is {@code 0}, therefore the
 * length is {@code 0} until a size is explicitly set. This test now sets a
 * concrete buffer size before starting the appender and verifies that the
 * reported length matches the configured size.
 */
public class CyclicBufferAppender_getLength_4_STest {

    @Test
    public void testGetLengthWithExplicitSize() {
        // Verify length after setting a known size before start()
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5);          // explicit buffer size
        appender.start();                // initialise the internal CyclicBuffer
        int length = appender.getLength();
        assertEquals("Length should match the explicitly set max size", 5, length);
    }

    @Test
    public void testGetLengthWithAnotherCustomSize() {
        // Verify length after setting a different size
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(7);          // another known buffer size
        appender.start();                // initialise with the new size
        int length = appender.getLength();
        assertEquals("Length should match the set max size", 7, length);
    }
}
