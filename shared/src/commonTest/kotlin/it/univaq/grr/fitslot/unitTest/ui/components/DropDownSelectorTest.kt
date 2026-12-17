package it.univaq.grr.fitslot.unitTest.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import it.univaq.grr.fitslot.ui.components.DropDownSelector
import it.univaq.grr.fitslot.ui.screens.RegistrationScreen.errors
import kotlin.test.Test
import kotlin.test.assertFailsWith

class DropDownSelectorTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `il dropdown e' disabilitato`() = runComposeUiTest {
        setContent {
            DropDownSelector(
                items = listOf("A", "B", "C"),
                selectedItem = null,
                onItemSelected = {},
                label = "Choose",
                enabled = false
            )
        }

        onNodeWithText("Choose").assertIsDisplayed().assertIsNotEnabled()
        onNodeWithText("Choose").performClick()
        onNodeWithText("A").assertDoesNotExist()
        onNodeWithText("B").assertDoesNotExist()
        onNodeWithText("C").assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `i dropdown e' attivato e si espande con gli elementi`() = runComposeUiTest {
        setContent {
            var selected by remember { mutableStateOf<String?>(null) }
            DropDownSelector(
                items = listOf("A", "B", "C"),
                selectedItem = selected,
                onItemSelected = { selected = it },
                label = "Choose",
                enabled = true
            )
        }

        onNodeWithText("Choose").assertIsDisplayed()
        onNodeWithText("A").assertDoesNotExist()

        onNodeWithText("Choose").performClick()
        onNodeWithText("A").assertIsDisplayed()
        onNodeWithText("B").assertIsDisplayed()
        onNodeWithText("C").assertIsDisplayed()

        onNodeWithText("B").performClick()
        onNodeWithText("A").assertDoesNotExist()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `i dropdown e' attivato, e' abilitata la search, vedo se restituisce le voci giuste`() = runComposeUiTest {
        setContent {
            var selected by remember { mutableStateOf<String?>(null) }
            DropDownSelector(
                items = listOf("Apple", "Banana", "Cherry"),
                selectedItem = selected,
                onItemSelected = { selected = it },
                label = "Fruit",
                enabled = true,
                searchable = true
            )
        }

        onNodeWithText("Fruit").assertIsDisplayed()
        onNodeWithText("Fruit").performClick()

        onNodeWithText("Fruit").performTextInput("an")
        onNodeWithText("Banana").assertIsDisplayed()
        onNodeWithText("Apple").assertDoesNotExist()
        onNodeWithText("Cherry").assertDoesNotExist()
    }


    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `i dropdown e' attivato, e' DISABILITATA la search`() = runComposeUiTest {
        setContent {
            var selected by remember { mutableStateOf<String?>(null) }
            DropDownSelector(
                items = listOf("Apple", "Banana", "Cherry"),
                selectedItem = selected,
                onItemSelected = { selected = it },
                label = "Fruit",
                enabled = true,
                searchable = false
            )
        }

        onNodeWithText("Fruit").assertIsDisplayed()
        onNodeWithText("Fruit").performClick()

        // Verifica che il nodo non accetti azioni di inserimento testo (es. non è un TextField editabile)
        onNodeWithText("Fruit").assert(SemanticsMatcher.keyNotDefined(SemanticsActions.SetText))


        onNodeWithText("Banana").assertIsDisplayed()
        onNodeWithText("Apple").assertIsDisplayed()
        onNodeWithText("Cherry").assertIsDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `viene visualizzato il messaggio di errore`() = runComposeUiTest {

        var errorMessage = mutableStateOf<String?>(null)
        val error: String = "ERRORE"

        setContent {
            DropDownSelector(
                items = listOf("A", "B", "C"),
                selectedItem = null,
                onItemSelected = {},
                label = "test",
                enabled = true,
                searchable = true,
                errorMessage = errorMessage.value
            )
        }

        onNodeWithText("test").assertIsDisplayed()
        onNodeWithText(error).assertDoesNotExist()

        errorMessage.value = error

        onNodeWithText("test").assertIsDisplayed()
        onNodeWithText(error).assertIsDisplayed()


    }

}