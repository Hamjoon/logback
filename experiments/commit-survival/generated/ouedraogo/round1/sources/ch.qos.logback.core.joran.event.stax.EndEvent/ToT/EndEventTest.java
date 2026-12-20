package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Comprehensive JUnit‑4 test suite for {@link EndEvent}.
 *
 * The suite is written from the perspective of three “experts” that each
 * contributed a test case.  The final file merges all contributions and adds
 * a few extra edge‑case checks to achieve full coverage of the public API.
 */
public class EndEventTest {

    /** Simple immutable {@link Location} implementation used only for testing. */
    private static final class SimpleLocation implements Location {
        private final int line;
        private final int column;

        SimpleLocation(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public int getLineNumber()      { return line; }
        @Override public int getColumnNumber()    { return column; }

        // The remaining methods are not used by {@link EndEvent},
        // but must be present to satisfy the interface contract.
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getPublicId()      { return null; }
        @Override public String getSystemId()      { return null; }
        @Override public String getXmlVersion()    { return null; }
    }

    private Location loc;
    private final String elementName = "sampleElement";

    @Before
    public void setUp() {
        // a typical, positive line/column location
        loc = new SimpleLocation(12, 34);
    }

    /** Expert 1 – basic construction & getter verification. */
    @Test
    public void shouldCreateEndEventAndExposeNameAndLocation() {
        EndEvent ee = new EndEvent(elementName, loc);
        assertThat(ee.getName(), is(elementName));
        assertThat(ee.getLocation(), sameInstance(loc));
    }

    /** Expert 2 – normal {@code toString()} formatting. */
    @Test
    public void toStringShouldContainNameAndLocationValues() {
        EndEvent ee = new EndEvent("myTag", new SimpleLocation(5, 8));
        String txt = ee.toString();

        // Expected format: EndEvent(name)  [line,column]
        assertThat(txt, startsWith("EndEvent(myTag)"));
        assertThat(txt, containsString("[5,8]"));
    }

    /** Expert 3 – handling of a {@code null} element name. */
    @Test
    public void toStringHandlesNullNameGracefully() {
        EndEvent ee = new EndEvent(null, new SimpleLocation(1, 1));
        String txt = ee.toString();

        // The string "null" should appear where the name is expected.
        assertThat(txt, startsWith("EndEvent(null)"));
        assertThat(txt, containsString("[1,1]"));
    }

    /** Additional edge case – negative line/column numbers. */
    @Test
    public void toStringWorksWithNegativeLineAndColumnNumbers() {
        EndEvent ee = new EndEvent("negatives", new SimpleLocation(-10, -20));
        String txt = ee.toString();

        assertThat(txt, is("EndEvent(negatives)  [-10,-20]"));
    }

    /** Defensive test – passing {@code null} for location should NPE. */
    @Test(expected = NullPointerException.class)
    public void constructorShouldThrowNPEWhenLocationIsNull() {
        // The constructor itself does not guard against null; the NPE is
        // expected when {@code toString()} attempts to dereference it.
        EndEvent ee = new EndEvent("any", null);
        // Trigger the NPE by calling toString()
        ee.toString();
    }
}
