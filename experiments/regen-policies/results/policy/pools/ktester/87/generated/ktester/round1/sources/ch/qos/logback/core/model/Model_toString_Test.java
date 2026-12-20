package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class Model_toString_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // default constructor
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        model = null;
    }

    @Test
    void toString_ShouldContainClassNameTagBodyTextAndHashCode_WhenFieldsAreSet() {
        // given
        model.setTag("testTag");
        model.addText("some body text");
        // when
        String result = model.toString();
        // then
        // Expected format: Model [tag=testTag, bodyText=some body text, id=HASHCODE]
        String expectedPrefix = "Model [tag=testTag, bodyText=some body text, id=";
        assertTrue(result.startsWith(expectedPrefix), () -> "toString() should start with '" + expectedPrefix + "' but was '" + result + "'");
        // ensure it ends with the closing bracket
        assertTrue(result.endsWith("]"), () -> "toString() should end with ']' but was '" + result + "'");
        // verify that the hash code part matches the actual hashCode of the instance
        String hashPart = result.substring(result.indexOf("id=") + 3, result.length() - 1);
        int hashFromString = Integer.parseInt(hashPart);
        assertEquals(model.hashCode(), hashFromString, "The id part of toString() should be the object's hashCode");
    }

    @Test
    void toString_ShouldHandleNullTagAndBodyTextGracefully() {
        // given
        // leave tag and bodyText as null (default state)
        // when
        String result = model.toString();
        // then
        String expected = "Model [tag=null, bodyText=null, id=" + model.hashCode() + "]";
        assertEquals(expected, result, "toString() should correctly represent null fields");
    }

    /**
     * {@code Model#toString()} uses {@code getClass().getSimpleName()},
     * therefore a subclass should display its own class name.
     */
    @Test
    void toString_ShouldReflectSubclassSimpleName_InOutput() {
        // given – create an anonymous subclass of Model
        Model subModel = new Model() {
        };
        subModel.setTag("subTag");
        subModel.addText("sub body");
        // when
        String result = subModel.toString();
        // then – the prefix must start with the subclass simple name (e.g., "Model$1")
        // e.g., "Model$1"
        String simpleName = subModel.getClass().getSimpleName();
        String expectedPrefix = simpleName + " [tag=subTag, bodyText=sub body, id=";
        assertTrue(result.startsWith(expectedPrefix), () -> "toString() should start with subclass name prefix '" + expectedPrefix + "' but was '" + result + "'");
        // verify the id part matches the subclass instance's hashCode
        String hashPart = result.substring(result.indexOf("id=") + 3, result.length() - 1);
        int hashFromString = Integer.parseInt(hashPart);
        assertEquals(subModel.hashCode(), hashFromString, "The id part should correspond to the subclass instance's hashCode");
    }
}
