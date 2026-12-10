package it.univaq.grr.fitslot.unitTest.ui.components

import androidx.compose.material.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.input.TextFieldValue
import it.univaq.grr.fitslot.ui.components.CustomTextField
import kotlin.test.Test
import kotlin.test.assertEquals

class CustomTextFieldTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `si riesce a scrivere nel text field`() = runComposeUiTest {

        val testoInserito = mutableStateOf("")

        setContent {
            CustomTextField(
                value = "",
                onValueChange = {testoInserito.value = it},
                label = "label",
            )
        }

        onNodeWithText("label").assertIsDisplayed().performTextInput("test")
        assertEquals("test", testoInserito.value)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `Compare il messaggio di errore`() = runComposeUiTest {

        val errorMessage = mutableStateOf<String?>(null)
        val messaggio = "TEST"

        setContent {
            CustomTextField(
                value = "",
                onValueChange = {},
                label = "label",
                errorMessage = errorMessage.value
            )
        }

        onNodeWithText("TEST").assertDoesNotExist()

        errorMessage.value = messaggio

        onNodeWithText("TEST").isDisplayed()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `il text e' richiesto`() = runComposeUiTest {

        val isRequired = mutableStateOf<Boolean>(false)

        setContent {
            CustomTextField(
                value = "",
                onValueChange = {},
                label = "label",
                errorMessage = null,
                isRequired = isRequired.value,
            )
        }

        onNodeWithText("label").isDisplayed()

        isRequired.value = true

        onNodeWithText("label *").isDisplayed()

    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `compare il placeholder`() = runComposeUiTest {

        var placeholder = mutableStateOf<String?>(null)
        val messaggio = "placeholder"

        setContent {
            CustomTextField(
                value = "",
                onValueChange = {},
                label = "label",
                errorMessage = null,
                placeholder = placeholder.value,
            )
        }

        onNodeWithText("label").performClick()

        onNodeWithText(messaggio).assertDoesNotExist()

        placeholder.value = messaggio

        waitForIdle()

        onNodeWithText(messaggio).assertIsDisplayed()

    }

}