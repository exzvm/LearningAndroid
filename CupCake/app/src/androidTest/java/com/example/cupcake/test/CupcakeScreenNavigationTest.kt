package com.example.cupcake.test

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.intent.matcher.IntentMatchers.hasType
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cupcake.CupcakeApp
import com.example.cupcake.CupcakeScreen
import com.example.cupcake.R
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.containsString
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class CupcakeScreenNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController

    @Before
    fun setupCupcakeNavHost() {
        Intents.init()
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            CupcakeApp(navController = navController)
        }
    }

    @After
    fun releaseIntents() {
        Intents.release()
    }

    @Test
    fun cupcakeNavHost_verifyStartDestination() {
        navController.assertCurrentRouteName(CupcakeScreen.Start.name)
        composeTestRule.onNodeWithText(string(R.string.app_name)).assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.order_cupcakes)).assertIsDisplayed()
    }

    @Test
    fun cupcakeNavHost_verifyBackNavigationNotShownOnStartOrderScreen() {
        composeTestRule
            .onNodeWithContentDescription(string(R.string.back_button))
            .assertDoesNotExist()
    }

    @Test
    fun cupcakeNavHost_verifyFlavorScreenShownAfterClickingQuantity() {
        clickSixCupcakes()

        navController.assertCurrentRouteName(CupcakeScreen.Flavor.name)
        composeTestRule.onNodeWithText(string(R.string.choose_flavor)).assertIsDisplayed()
    }

    @Test
    fun cupcakeNavHost_verifyPickupScreenShownAfterSelectingFlavor() {
        navigateToPickupScreen()

        navController.assertCurrentRouteName(CupcakeScreen.Pickup.name)
        composeTestRule.onNodeWithText(string(R.string.choose_pickup_date)).assertIsDisplayed()
    }

    @Test
    fun cupcakeNavHost_verifySummaryScreenShownAfterSelectingPickupDate() {
        navigateToOrderSummaryScreen()

        navController.assertCurrentRouteName(CupcakeScreen.Summary.name)
        composeTestRule.onNodeWithText(string(R.string.order_summary)).assertIsDisplayed()
    }

    @Test
    fun cupcakeNavHost_verifySummaryScreenDisplaysSelectedOrderDetails() {
        val pickupDate = todayPickupDate()
        navigateToOrderSummaryScreen()

        composeTestRule.onNodeWithText(string(R.string.quantity).uppercase()).assertIsDisplayed()
        // Six cupcakes priced at $2 each plus $3 same-day pickup surcharge.
        composeTestRule.onNodeWithText("6 cupcakes").assertIsDisplayed()
        composeTestRule.onNodeWithText(string(R.string.vanilla)).assertIsDisplayed()
        composeTestRule.onNodeWithText(pickupDate).assertIsDisplayed()
        val expectedPrice = NumberFormat.getCurrencyInstance().format(15.0)
        composeTestRule
            .onNodeWithText(composeTestRule.activity.getString(R.string.subtotal_price, expectedPrice))
            .assertIsDisplayed()
    }

    @Test
    fun cupcakeNavHost_verifyBackNavigationReturnsToPreviousScreen() {
        navigateToPickupScreen()

        composeTestRule
            .onNodeWithContentDescription(string(R.string.back_button))
            .performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Flavor.name)

        composeTestRule
            .onNodeWithContentDescription(string(R.string.back_button))
            .performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Start.name)
    }

    @Test
    fun cupcakeNavHost_verifyCancelButtonResetsOrderAndReturnsToStart() {
        navigateToPickupScreen()

        composeTestRule.onNodeWithText(string(R.string.cancel)).performClick()

        navController.assertCurrentRouteName(CupcakeScreen.Start.name)
        composeTestRule
            .onNodeWithContentDescription(string(R.string.back_button))
            .assertDoesNotExist()
        composeTestRule.onNodeWithText(string(R.string.order_cupcakes)).assertIsDisplayed()

        // The same-day pickup date from the cancelled order must not affect the new order price.
        composeTestRule.onNodeWithText(string(R.string.one_cupcake)).performClick()
        navController.assertCurrentRouteName(CupcakeScreen.Flavor.name)
        val expectedPrice = NumberFormat.getCurrencyInstance().format(2.0)
        composeTestRule
            .onNodeWithText(composeTestRule.activity.getString(R.string.subtotal_price, expectedPrice))
            .assertIsDisplayed()
    }

    @Test
    fun cupcakeNavHost_verifyShareOrderLaunchesSendIntent() {
        navigateToOrderSummaryScreen()

        composeTestRule.onNodeWithText(string(R.string.send)).performClick()

        val expectedChooserIntent = allOf(
            hasAction(Intent.ACTION_CHOOSER),
            hasExtra(
                Intent.EXTRA_INTENT,
                allOf(
                    hasAction(Intent.ACTION_SEND),
                    hasType("text/plain"),
                    hasExtra(Intent.EXTRA_SUBJECT, string(R.string.new_cupcake_order)),
                    hasExtra(Intent.EXTRA_TEXT, containsString(string(R.string.vanilla)))
                )
            )
        )
        intended(expectedChooserIntent)
    }

    private fun string(@StringRes resId: Int): String = composeTestRule.activity.getString(resId)

    private fun todayPickupDate(): String =
        SimpleDateFormat("E MMM d", Locale.getDefault()).format(Calendar.getInstance().time)

    private fun clickSixCupcakes() {
        composeTestRule.onNodeWithText(string(R.string.six_cupcakes)).performClick()
    }

    private fun navigateToPickupScreen() {
        clickSixCupcakes()
        composeTestRule.onNodeWithText(string(R.string.vanilla)).performClick()
        composeTestRule.onNodeWithText(string(R.string.next)).performClick()
    }

    private fun navigateToOrderSummaryScreen() {
        navigateToPickupScreen()
        composeTestRule.onNodeWithText(todayPickupDate()).performClick()
        composeTestRule.onNodeWithText(string(R.string.next)).performClick()
    }
}
