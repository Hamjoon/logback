package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_getLocationSuffix_9_STest {

    @Test
    public void testGetLocationSuffix() {
        // ---------- scenario 1 : locator provides line number and file name ----------
        Locator locatorWithInfo = Mockito.mock(Locator.class);
        Mockito.when(locatorWithInfo.getLineNumber()).thenReturn(42);
        Mockito.when(locatorWithInfo.getSystemId()).thenReturn("test.xml");

        // SaxEventInterpretationContext takes a Context and a Locator
        SaxEventInterpretationContext icWithInfo =
                new SaxEventInterpretationContext(new ContextBase(), locatorWithInfo);

        // PreconditionValidator needs a ContextAware, the interpretation context,
        // the element name and the attributes (can be empty)
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        Attributes emptyAttrs = new AttributesImpl();
        PreconditionValidator validatorWithInfo =
                new PreconditionValidator(mockContextAware, icWithInfo, "testElement", emptyAttrs);

        String suffixWithInfo = validatorWithInfo.getLocationSuffix();

        assertNotNull("Location suffix should not be null when location info is present", suffixWithInfo);
        // The exact format is implementation‑dependent, but it must contain the line number and file name.
        assertThat(suffixWithInfo, both(containsString("42")).and(containsString("test.xml")));

        // ---------- scenario 2 : locator provides no location information ----------
        Locator locatorWithoutInfo = Mockito.mock(Locator.class);
        Mockito.when(locatorWithoutInfo.getLineNumber()).thenReturn(-1);
        Mockito.when(locatorWithoutInfo.getSystemId()).thenReturn(null);

        SaxEventInterpretationContext icWithoutInfo =
                new SaxEventInterpretationContext(new ContextBase(), locatorWithoutInfo);
        PreconditionValidator validatorWithoutInfo =
                new PreconditionValidator(mockContextAware, icWithoutInfo, "testElement", emptyAttrs);

        String suffixWithoutInfo = validatorWithoutInfo.getLocationSuffix();

        // When no location info is available the suffix should be empty (or at least not contain line/file data)
        assertNotNull("Location suffix should never be null", suffixWithoutInfo);
        assertThat(suffixWithoutInfo, not(containsString("line")));
        assertThat(suffixWithoutInfo, not(containsString("file")));
        assertTrue("When no location info is present the suffix should be empty", suffixWithoutInfo.isEmpty());
    }
}
