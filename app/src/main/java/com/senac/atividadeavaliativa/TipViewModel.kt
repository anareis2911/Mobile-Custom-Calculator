package com.senac.atividadeavaliativa

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.NumberFormat
import java.util.Locale

class TipViewModel : ViewModel() {
    private val _amountInput = MutableStateFlow("") // Guarda os dígitos que o usuário digita.
    val amountInput: StateFlow<String> = _amountInput.asStateFlow() // Somente leitura, exposta para a UI

    private val _customPercent = MutableStateFlow(0.18f) // Percentual customizado da gorjeta inicial de 18%
    val customPercent: StateFlow<Float> = _customPercent.asStateFlow() // Somente leitura para a UI

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US) // Formata números como moeda
    private val percentFormat = NumberFormat.getPercentInstance() // Formata números como percentual

    // Adiciona um dígito ao valor digitado:
    fun onDigitEntered(digit: String) {
        _amountInput.update { it + digit }
    }

    // Remove o último dígito digitado:
    fun onDelete() {
        _amountInput.update {
            if (it.isNotEmpty()) it.dropLast(1) else ""
        }
    }

    // Atualiza o percentual da gorjeta quando o usuário mexe no slider
    fun onPercentChange(newValue: Float) {
        _customPercent.value = newValue
    }

    // Converte a string digitada em valor monetário real.
    fun calculateAmount(input: String): Double {
        val digits = input.toDoubleOrNull() ?: 0.0
        return digits / 100.0 // Divide por 100 pois usuário digita centavos como números contínuos.
    }

    fun formatCurrency(value: Double): String = currencyFormat.format(value) // Exibe valor como moeda
    fun formatPercent(value: Float): String = percentFormat.format(value.toDouble()) // Exibe valor como percentual

    fun getTip15(amount: Double): Double = amount * 0.15 // Gorjeta fixa de 15%
    fun getTotal15(amount: Double): Double = amount + getTip15(amount) // Soma valor + gorjeta de 15%
    fun getCustomTip(amount: Double, percent: Float): Double = amount * percent // Calcula gorjeta com o percentual do slider
    fun getCustomTotal(amount: Double, percent: Float): Double = amount + getCustomTip(amount, percent) // Soma valor + gorjeta do slider
}
