package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_STest {

    /**
     * Helper subclass that makes the protected {@code validPreconditions} method
     * public for testing and captures any error messages added via {@code addError}.
     */
    private static class TestableSequenceNumberGeneratorAction extends SequenceNumberGeneratorAction {
        private final List<String> errors = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        public boolean callValidPreconditions(SaxEventInterpretationContext seic,
                                              String name,
                                              Attributes attributes) {
            return super.validPreconditions(seic, name, attributes);
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    @Test
    public void testValidPreconditions() {
        // ---------- case 1: happy path ----------
        SaxEventInterpretationContext seic1 = Mockito.mock(SaxEventInterpretationContext.class);
        SequenceNumberGeneratorModel parentModel = new SequenceNumberGeneratorModel();
        Mockito.when(seic1.peekObject()).thenReturn(parentModel);

        Attributes attrs1 = Mockito.mock(Attributes.class);
        Mockito.when(attrs1.getValue("name")).thenReturn("mySeq");

        TestableSequenceNumberGeneratorAction action1 = new TestableSequenceNumberGeneratorAction();
        boolean ok1 = action1.callValidPreconditions(seic1, "sequence", attrs1);
        assertTrue("validPreconditions should succeed when parent is correct and name attribute is present", ok1);
        assertThat("No errors should be recorded on success", action1.getErrors(), empty());

        // ---------- case 2: missing name attribute ----------
        SaxEventInterpretationContext seic2 = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(seic2.peekObject()).thenReturn(parentModel); // same valid parent

        Attributes attrs2 = Mockito.mock(Attributes.class);
        Mockito.when(attrs2.getValue("name")).thenReturn(null); // name missing

        TestableSequenceNumberGeneratorAction action2 = new TestableSequenceNumberGeneratorAction();
        boolean ok2 = action2.callValidPreconditions(seic2, "sequence", attrs2);
        assertFalse("validPreconditions should fail when the required 'name' attribute is missing", ok2);
        assertThat("An error should be recorded for missing name", action2.getErrors(), hasSize(1));
        assertThat("Error message should mention 'name'", action2.getErrors().get(0).toLowerCase(), containsString("name"));

        // ---------- case 3: invalid parent object ----------
        SaxEventInterpretationContext seic3 = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(seic3.peekObject()).thenReturn("not a model"); // invalid parent

        Attributes attrs3 = Mockito.mock(Attributes.class);
        Mockito.when(attrs3.getValue("name")).thenReturn("anotherSeq");

        TestableSequenceNumberGeneratorAction action3 = new TestableSequenceNumberGeneratorAction();
        boolean ok3 = action3.callValidPreconditions(seic3, "sequence", attrs3);
        assertFalse("validPreconditions should fail when the parent object is not a SequenceNumberGeneratorModel", ok3);
        assertThat("An error should be recorded for invalid parent", action3.getErrors(), hasSize(1));
        assertThat("Error message should mention 'parent' or similar", action3.getErrors().get(0).toLowerCase(),
                anyOf(containsString("parent"), containsString("model")));
    }
}
