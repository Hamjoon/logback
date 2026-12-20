package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link IdentityCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour of {@code transform}</li>
 *   <li>Edge cases (empty, {@code null}, very large, Unicode strings)</li>
 *   <li>Lifecycle handling inherited from {@link DynamicConverter}</li>
 *   <li>Option‑list handling inherited from {@link DynamicConverter}</li>
 * </ul>
 *
 * No mocking or subclassing of library abstract types is performed – only the
 * concrete {@link IdentityCompositeConverter} class and standard JDK classes are used.
 */
public class IdentityCompositeConverterTest {

    /**
     * Helper that creates a fresh instance for each test.
     */
    private IdentityCompositeConverter<String> newConverter() {
        return new IdentityCompositeConverter<>();
    }

    // -------------------------------------------------------------------------
    //  transform(..) – the core behaviour of IdentityCompositeConverter
    // -------------------------------------------------------------------------

    @Test
    public void transformReturnsExactlyTheInputString() {
        IdentityCompositeConverter<String> icc = newConverter();
        String input = "Hello, Logback!";
        String result = icc.transform("any-event", input);
        assertSame("transform must return the exact same String instance", input, result);
    }

    @Test
    public void transformHandlesEmptyString() {
        IdentityCompositeConverter<String> icc = newConverter();
        String input = "";
        String result = icc.transform(null, input);
        assertEquals("Empty string should be returned unchanged", "", result);
    }

    @Test
    public void transformHandlesNullInputString() {
        IdentityCompositeConverter<String> icc = newConverter();
        String result = icc.transform("event", null);
        assertNull("When input is null, transform must return null", result);
    }

    @Test
    public void transformHandlesUnicodeCharacters() {
        IdentityCompositeConverter<String> icc = newConverter();
        String input = "こんにちは世界 🌍";
        String result = icc.transform(new Object(), input);
        assertEquals("Unicode characters must be preserved", input, result);
    }

    @Test
    public void transformHandlesVeryLargeString() {
        IdentityCompositeConverter<String> icc = newConverter();
        // Build a string of 10,000 'a' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String input = sb.toString();
        String result = icc.transform(new Object(), input);
        assertSame("Large strings should be returned unchanged (same reference)", input, result);
        assertEquals("Length must be preserved", 10_000, result.length());
    }

    // -------------------------------------------------------------------------
    //  Lifecycle methods inherited from DynamicConverter (via CompositeConverter)
    // -------------------------------------------------------------------------

    @Test
    public void lifecycleStartAndStopWorkAsSpecified() {
        IdentityCompositeConverter<String> icc = newConverter();

        // By default the component is not started
        assertFalse("Initially not started", icc.isStarted());

        // start() should put it into the started state
        icc.start();
        assertTrue("After start() it must be started", icc.isStarted());

        // stop() must bring it back to the not‑started state
        icc.stop();
        assertFalse("After stop() it must not be started", icc.isStarted());
    }

    // -------------------------------------------------------------------------
    //  Option list handling (setOptionList / getFirstOption)
    // -------------------------------------------------------------------------

    @Test
    public void optionListFirstOptionIsReturnedCorrectly() {
        IdentityCompositeConverter<String> icc = newConverter();

        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        icc.setOptionList(options);

        assertEquals("getFirstOption must return the first element of the list",
                "first", icc.getFirstOption());

        // Verify that the internal list is the same instance we passed (no copy)
        assertSame("The internal option list should be the same object we set",
                options, icc.getOptionList());
    }

    @Test
    public void optionListHandlesEmptyListGracefully() {
        IdentityCompositeConverter<String> icc = newConverter();

        icc.setOptionList(Collections.emptyList());

        // When the list is empty, getFirstOption should return null
        assertNull("First option of an empty list must be null", icc.getFirstOption());
        assertTrue("Internal list must be empty", icc.getOptionList().isEmpty());
    }

    @Test
    public void optionListAcceptsNullAndTreatsAsEmpty() {
        IdentityCompositeConverter<String> icc = newConverter();

        // According to the contract of DynamicConverter, setting a null list is allowed
        icc.setOptionList(null);

        // The implementation stores the reference; a null list means getFirstOption returns null
        assertNull("First option when option list is null must be null", icc.getFirstOption());
        assertNull("Internal option list should be null after setting null", icc.getOptionList());
    }

    // -------------------------------------------------------------------------
    //  toString() – sanity check that the inherited implementation does not throw
    // -------------------------------------------------------------------------

    @Test
    public void toStringDoesNotThrowAndContainsClassName() {
        IdentityCompositeConverter<String> icc = newConverter();
        String s = icc.toString();
        assertNotNull("toString must never return null", s);
        assertThat("toString should contain the simple class name",
                s, org.hamcrest.Matchers.containsString("IdentityCompositeConverter"));
    }
}
