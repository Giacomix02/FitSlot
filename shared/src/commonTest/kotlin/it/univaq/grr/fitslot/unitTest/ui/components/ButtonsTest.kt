package it.univaq.grr.fitslot.unitTest.ui.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import it.univaq.grr.fitslot.ui.components.createButton
import kotlin.test.Test
import kotlin.test.assertEquals

class ButtonsTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `run al click della funzione passata al bottone`() = runComposeUiTest{
        var click = 0
        setContent {
            createButton(text = "Button text", createFunction = { click++ })
        }

        onNodeWithText("Button text")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        assertEquals(1, click)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `il bottone e' disabilitato e non invoca la funzione`() = runComposeUiTest{
        var click = 0
        setContent {
            createButton(text = "Button text", createFunction = { click++ }, enabled = false)
        }

        onNodeWithText("Button text")
            .assertIsDisplayed()
            .assertIsNotEnabled()
            .performClick()

        assertEquals(0, click)
    }

}