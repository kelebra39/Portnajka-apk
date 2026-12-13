package com.example

import com.example.ui.yield.FabricYieldCalculator
import com.example.ui.yield.FabricYieldViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FabricYieldCalculatorTest {
  @Test
  fun calculate_standardWidthAndGsm_returnsExpectedYieldAndWeight() {
    val result = FabricYieldCalculator.calculate(widthMeters = 1.8, gsm = 240.0)
    assertNotNull(result)
    assertEquals(432.0, result!!.gramsPerMeter, 0.0001)
    assertEquals(0.432, result.kgPerMeter, 0.0001)
    assertEquals(2.3148, result.metersPerKg, 0.0001)
  }

  @Test
  fun calculate_invalidValues_returnsNull() {
    assertNull(FabricYieldCalculator.calculate(0.0, 240.0))
    assertNull(FabricYieldCalculator.calculate(1.8, -10.0))
    assertNull(FabricYieldCalculator.calculate(Double.NaN, 240.0))
  }

  @Test
  fun sanitizeAndParse_handlesCommaAndDotDecimals() {
    assertEquals("1,85", FabricYieldCalculator.sanitizeDecimalInput("1.8.5a"))
    assertEquals("0,5", FabricYieldCalculator.sanitizeDecimalInput(",5"))
    assertEquals(1.8, FabricYieldCalculator.parseDecimal("1,8")!!, 0.0001)
    assertEquals(1.8, FabricYieldCalculator.parseDecimal(" 1.8 ")!!, 0.0001)
  }

  @Test
  fun viewModel_updatesResultAndSavesHistory() {
    val vm = FabricYieldViewModel()
    assertNotNull(vm.uiState.value.result)

    vm.onWidthChanged("1,6")
    vm.onGsmChanged("250")
    val result = vm.uiState.value.result!!
    assertEquals(0.4, result.kgPerMeter, 0.0001)
    assertEquals(2.5, result.metersPerKg, 0.0001)

    assertTrue(vm.onSaveCurrentCalculation())
    assertEquals(1, vm.uiState.value.history.size)
    // Duplicate consecutive save ignored
    assertFalse(vm.onSaveCurrentCalculation())
    assertEquals(1, vm.uiState.value.history.size)

    vm.onResetAll()
    assertNull(vm.uiState.value.result)
    assertFalse(vm.uiState.value.widthError)

    vm.onRestoreHistoryEntry(vm.uiState.value.history.first())
    assertEquals("1,6", vm.uiState.value.widthInput)
    assertEquals("250", vm.uiState.value.gsmInput)
    assertNotNull(vm.uiState.value.result)
  }
}
