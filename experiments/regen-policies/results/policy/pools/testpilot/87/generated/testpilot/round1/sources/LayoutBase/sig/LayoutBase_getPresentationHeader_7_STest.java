package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link LayoutBase#getPresentationHeader()}.
 */
public class LayoutBase_getPresentationHeader_7_STest {

    /**
     * Verifies that the default presentation header is {@code null},
     * that a non‑null value can be set and retrieved, and that setting
     * {@code null} clears the header.
     */
    @Test
    public void testGetPresentationHeader() {
        // Arrange: create a concrete LayoutBase instance (the class is abstract)
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // Act & Assert: default header should be null
        assertThat("Default presentation header should be null",
                layout.getPresentationHeader(), Matchers.nullValue());

        // Act: set a non‑null header
        String header = "My Presentation Header";
        layout.setPresentationHeader(header);

        // Assert: getter returns the value that was set
        assertThat("Getter should return the header that was set",
                layout.getPresentationHeader(), Matchers.is(header));

        // Act: clear the header by setting null
        layout.setPresentationHeader(null);

        // Assert: getter should again return null
        assertThat("Getter should return null after clearing the header",
                layout.getPresentationHeader(), Matchers.nullValue());
    }
}
