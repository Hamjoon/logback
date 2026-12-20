package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class LayoutBase_getPresentationHeader_7_SBTest {

    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // By default the presentation header should be null
        assertNull("Default presentation header should be null", layout.getPresentationHeader());

        // Set a presentation header and verify the getter returns the same value
        String expectedHeader = "My Presentation Header";
        layout.setPresentationHeader(expectedHeader);

        // Classic JUnit assertion
        assertEquals("Getter should return the header that was set", expectedHeader, layout.getPresentationHeader());

        // Hamcrest assertion for additional verification
        assertThat("Getter should return the header that was set (hamcrest)", layout.getPresentationHeader(),
                Matchers.is(expectedHeader));
    }
}
