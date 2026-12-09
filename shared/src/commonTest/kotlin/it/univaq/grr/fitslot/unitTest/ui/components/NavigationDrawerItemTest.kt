package it.univaq.grr.fitslot.unitTest.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import it.univaq.grr.fitslot.ui.components.NavigationDrawerItem
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationDrawerItemTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `Bottone della navigazione non cliccabile (disabilitato)`() = runComposeUiTest {

        var click = 0

        setContent {
            NavigationDrawerItem(
                label = "test",
                onClick = {
                    click++
                },
                enabled = false,
            )
        }

        onNodeWithText("test")
            .assertIsDisplayed()
            .assertIsNotEnabled()
            .performClick()

        assertEquals(0, click)

    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `La navigazione funziona con il bottone abilitato`() = runComposeUiTest {
        var click = 0

        setContent {
            NavigationDrawerItem(
                label = "test",
                onClick = {
                    click++
                },
                enabled = true,
            )
        }

        onNodeWithText("test")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        assertEquals(1, click)
    }

}