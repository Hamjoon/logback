package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_toString_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance for each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        model = null;
    }

    @Test
    void toString_ShouldContainClassNameTagBodyTextAndHashCode_WhenFieldsAreSet() {
        // given
        String expectedTag = "testTag";
        String expectedBody = "some body text";
        model.setTag(expectedTag);
        model.addText(expectedBody);
        // when
        String actual = model.toString();
        // then
        String expected = model.getClass().getSimpleName() + " [tag=" + expectedTag + ", bodyText=" + expectedBody + ", id=" + model.hashCode() + "]";
        assertEquals(expected, actual);
    }

    @Test
    void toString_ShouldHandleNullTagAndBodyTextGracefully() {
        // given
        // No tag or body text set – they remain null by default
        // when
        String actual = model.toString();
        // then
        String expected = model.getClass().getSimpleName() + " [tag=null" + ", bodyText=null" + ", id=" + model.hashCode() + "]";
        assertEquals(expected, actual);
    }

    @Test
    void toString_DefaultFields_NewModel() {
        // description: newly constructed Model with no tag or bodyText set.
        // expectation: null values and correct hashCode.
        // when
        String actual = model.toString();
        // then
        String prefix = model.getClass().getSimpleName() + " [tag=null, bodyText=null, id=";
        assertTrue(actual.startsWith(prefix), "String should start with the expected prefix, but was: " + actual);
        assertTrue(actual.endsWith("]"), "String should end with a closing bracket, but was: " + actual);
        // extract the numeric id part and compare with hashCode()
        String idPart = actual.substring(prefix.length(), actual.length() - 1);
        assertEquals(String.valueOf(model.hashCode()), idPart, "Id part must equal the object's hashCode()");
    }

    @Test
    void toString_TagSetOnly() {
        // description: setTag("TestTag") only, bodyText stays null.
        model.setTag("TestTag");
        // when
        String actual = model.toString();
        // then
        String prefix = model.getClass().getSimpleName() + " [tag=TestTag, bodyText=null, id=";
        assertTrue(actual.startsWith(prefix));
        assertTrue(actual.endsWith("]"));
        String idPart = actual.substring(prefix.length(), actual.length() - 1);
        assertEquals(String.valueOf(model.hashCode()), idPart);
    }

    @Test
    void toString_BodyTextSetOnly() {
        // description: addText("Sample body") only, tag stays null.
        model.addText("Sample body");
        // when
        String actual = model.toString();
        // then
        String prefix = model.getClass().getSimpleName() + " [tag=null, bodyText=Sample body, id=";
        assertTrue(actual.startsWith(prefix));
        assertTrue(actual.endsWith("]"));
        String idPart = actual.substring(prefix.length(), actual.length() - 1);
        assertEquals(String.valueOf(model.hashCode()), idPart);
    }

    @Test
    void toString_BothTagAndBodyTextSet() {
        // description: setTag("Alpha") and addText("Beta gamma").
        model.setTag("Alpha");
        model.addText("Beta gamma");
        // when
        String actual = model.toString();
        // then
        String prefix = model.getClass().getSimpleName() + " [tag=Alpha, bodyText=Beta gamma, id=";
        assertTrue(actual.startsWith(prefix));
        assertTrue(actual.endsWith("]"));
        String idPart = actual.substring(prefix.length(), actual.length() - 1);
        assertEquals(String.valueOf(model.hashCode()), idPart);
    }

    @Test
    void toString_EmptyStringsForTagAndBodyText() {
        // description: setTag("") and addText("") – both should appear as empty.
        model.setTag("");
        model.addText("");
        // when
        String actual = model.toString();
        // then
        String prefix = model.getClass().getSimpleName() + " [tag=, bodyText=, id=";
        assertTrue(actual.startsWith(prefix));
        assertTrue(actual.endsWith("]"));
        String idPart = actual.substring(prefix.length(), actual.length() - 1);
        assertEquals(String.valueOf(model.hashCode()), idPart);
    }

    @Test
    void toString_SpecialCharactersInTagAndBodyText() {
        // description: control characters must be preserved.
        String specialTag = "Tag\n\t\r";
        String specialBody = "Line1\nLine2\tEnd";
        model.setTag(specialTag);
        model.addText(specialBody);
        // when
        String actual = model.toString();
        // then
        // Build the exact expected string using the same special characters.
        String expected = model.getClass().getSimpleName() + " [tag=" + specialTag + ", bodyText=" + specialBody + ", id=" + model.hashCode() + "]";
        assertEquals(expected, actual);
    }

    @Test
    void toString_AfterMarkingHandledAndSkipped_ShouldRemainUnchanged() {
        // description: internal flags do not affect toString output.
        model.markAsHandled();
        model.markAsSkipped();
        // when
        String actual = model.toString();
        // then
        String prefix = model.getClass().getSimpleName() + " [tag=null, bodyText=null, id=";
        assertTrue(actual.startsWith(prefix));
        assertTrue(actual.endsWith("]"));
        String idPart = actual.substring(prefix.length(), actual.length() - 1);
        assertEquals(String.valueOf(model.hashCode()), idPart);
    }
}