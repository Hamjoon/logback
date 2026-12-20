package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito; // not used but kept as per original imports

// ch.qos.logback.core.joran.spi.ElementPath
// public String peekLast()
public class ElementPath_peekLast_7_STest {

    @Test
    public void testPeekLast() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the path is empty, peekLast should return null
        assertThat(path.peekLast(), nullValue());

        // Add a single element and verify peekLast returns it
        path.addLast("root");
        assertThat(path.peekLast(), equalTo("root"));

        // Add another element and verify peekLast returns the newest one
        path.addLast("child");
        assertThat(path.peekLast(), equalTo("child"));

        // Remove the last element and verify peekLast reflects the change
        path.removeLast();
        assertThat(path.peekLast(), equalTo("root"));

        // Remove the remaining element; the path becomes empty again
        path.removeLast();
        assertThat(path.peekLast(), nullValue());
    }
}
