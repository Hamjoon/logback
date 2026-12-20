package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TimestampAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // ---------- Scenario 1: both attributes are present and non‑empty ----------
        TimestampAction action1 = new TimestampAction() {
            private final List<String> errors = new ArrayList<>();

            @Override
            protected void addError(String msg) {
                errors.add(msg);
            }

            List<String> getErrors() {
                return errors;
            }
        };
        Attributes attrs1 = Mockito.mock(Attributes.class);
        Mockito.when(attrs1.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs1.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");

        boolean ok1 = action1.validPreconditions(
                Mockito.mock(SaxEventInterpretationContext.class),
                "timestamp",
                attrs1);
        assertTrue("Both attributes supplied → should be valid", ok1);
        assertTrue("No errors should be recorded", action1.getErrors().isEmpty());

        // ---------- Scenario 2: missing KEY attribute ----------
        TimestampAction action2 = new TimestampAction() {
            private final List<String> errors = new ArrayList<>();

            @Override
            protected void addError(String msg) {
                errors.add(msg);
            }

            List<String> getErrors() {
                return errors;
            }
        };
        Attributes attrs2 = Mockito.mock(Attributes.class);
        Mockito.when(attrs2.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(null); // missing
        Mockito.when(attrs2.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");

        boolean ok2 = action2.validPreconditions(
                Mockito.mock(SaxEventInterpretationContext.class),
                "timestamp",
                attrs2);
        assertFalse("Missing key attribute → should be invalid", ok2);
        assertEquals("Exactly one error should be recorded", 1, action2.getErrors().size());
        assertTrue("Error message should mention the missing key attribute",
                action2.getErrors().get(0).contains("[" + TimestampAction.KEY_ATTRIBUTE + "] cannot be empty"));

        // ---------- Scenario 3: missing DATE_PATTERN attribute ----------
        TimestampAction action3 = new TimestampAction() {
            private final List<String> errors = new ArrayList<>();

            @Override
            protected void addError(String msg) {
                errors.add(msg);
            }

            List<String> getErrors() {
                return errors;
            }
        };
        Attributes attrs3 = Mockito.mock(Attributes.class);
        Mockito.when(attrs3.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs3.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(""); // empty

        boolean ok3 = action3.validPreconditions(
                Mockito.mock(SaxEventInterpretationContext.class),
                "timestamp",
                attrs3);
        assertFalse("Empty datePattern attribute → should be invalid", ok3);
        assertEquals("Exactly one error should be recorded", 1, action3.getErrors().size());
        assertTrue("Error message should mention the missing datePattern attribute",
                action3.getErrors().get(0).contains("[" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }
}
