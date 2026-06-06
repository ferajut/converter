package com.example.converter

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.converter.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    companion object {
        private const val DEFAULT_USD_RATE = 90.0
        private const val DEFAULT_EUR_RATE = 98.0
        private val CURRENCIES = listOf("RUB", "USD", "EUR")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()
        setDefaultRates()

        binding.btnConvert.setOnClickListener { onConvertClicked() }
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, CURRENCIES)
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        binding.spinnerFrom.adapter = adapter
        binding.spinnerTo.adapter = adapter
        binding.spinnerFrom.setSelection(1)
        binding.spinnerTo.setSelection(0)
    }

    private fun setDefaultRates() {
        binding.etUsdRate.setText(DEFAULT_USD_RATE.toString())
        binding.etEurRate.setText(DEFAULT_EUR_RATE.toString())
    }

    private fun onConvertClicked() {
        hideError()
        hideResult()

        val amount  = parseAmount() ?: return
        val usdRate = parseRate(binding.etUsdRate.text.toString(), "USD") ?: return
        val eurRate = parseRate(binding.etEurRate.text.toString(), "EUR") ?: return

        val from = binding.spinnerFrom.selectedItem.toString()
        val to   = binding.spinnerTo.selectedItem.toString()

        val result = convert(amount, from, to, usdRate, eurRate)
        showResult(amount, from, result, to)
    }

    private fun convert(amount: Double, from: String, to: String, usdRate: Double, eurRate: Double): Double {
        if (from == to) return amount
        val inRub = toRub(amount, from, usdRate, eurRate)
        return fromRub(inRub, to, usdRate, eurRate)
    }

    private fun toRub(amount: Double, currency: String, usdRate: Double, eurRate: Double): Double =
        when (currency) {
            "USD" -> amount * usdRate
            "EUR" -> amount * eurRate
            else  -> amount
        }

    private fun fromRub(amountRub: Double, currency: String, usdRate: Double, eurRate: Double): Double =
        when (currency) {
            "USD" -> amountRub / usdRate
            "EUR" -> amountRub / eurRate
            else  -> amountRub
        }

    private fun parseAmount(): Double? {
        val text = binding.etAmount.text.toString().trim()
        if (text.isEmpty()) { showError("Введите сумму"); return null }
        val value = text.toDoubleOrNull()
        if (value == null || value < 0) { showError("Некорректная сумма"); return null }
        return value
    }

    private fun parseRate(text: String, currency: String): Double? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) { showError("Введите курс $currency"); return null }
        val value = trimmed.toDoubleOrNull()
        if (value == null || value <= 0) { showError("Некорректный курс $currency"); return null }
        return value
    }

    private fun showResult(amount: Double, from: String, result: Double, to: String) {
        binding.tvResult.text = "%.2f %s = %.2f %s".format(amount, from, result, to)
        binding.tvResult.visibility = View.VISIBLE
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }

    private fun hideError()  { binding.tvError.visibility  = View.GONE }
    private fun hideResult() { binding.tvResult.visibility = View.GONE }
}