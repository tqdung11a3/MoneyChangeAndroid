package com.example.moneychange

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var spnFrom: Spinner
    private lateinit var spnTo: Spinner
    private lateinit var edtFrom: EditText
    private lateinit var edtTo: EditText
    private lateinit var tvRate: TextView

    // Cờ tránh vòng lặp khi setText 2 chiều
    private var isUpdatingFrom = false
    private var isUpdatingTo = false

    // Ít nhất 10 loại tiền tệ
    private val currencies = listOf(
        "USD",
        "EUR",
        "VND",
        "JPY",
        "CNY",
        "GBP",
        "AUD",
        "CAD",
        "SGD",
        "KRW"
    )

    // Tỷ giá cố định so với USD (minh hoạ)
    private val rateToUSD = mapOf(
        "USD" to 1.0,
        "EUR" to 1.08,
        "VND" to 0.000041,
        "JPY" to 0.0065,
        "CNY" to 0.14,
        "GBP" to 1.27,
        "AUD" to 0.66,
        "CAD" to 0.73,
        "SGD" to 0.74,
        "KRW" to 0.00073
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)   // dùng layout activity_main.xml

        spnFrom = findViewById(R.id.spnFrom)
        spnTo = findViewById(R.id.spnTo)
        edtFrom = findViewById(R.id.edtFromAmount)
        edtTo = findViewById(R.id.edtToAmount)
        tvRate = findViewById(R.id.tvRate)

        setupSpinners()
        setupListeners()
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            currencies
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spnFrom.adapter = adapter
        spnTo.adapter = adapter

        // Mặc định: From = USD, To = VND
        spnFrom.setSelection(currencies.indexOf("USD"))
        spnTo.setSelection(currencies.indexOf("VND"))

        spnFrom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                updateRateLabel()
                recalcFrom()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spnTo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                updateRateLabel()
                recalcFrom()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        updateRateLabel()
    }

    private fun setupListeners() {
        // Gõ bên From -> cập nhật To
        edtFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isUpdatingTo) return
                isUpdatingFrom = true
                recalcFrom()
                isUpdatingFrom = false
            }
        })

        // Gõ bên To -> cập nhật From
        edtTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isUpdatingFrom) return
                isUpdatingTo = true
                recalcTo()
                isUpdatingTo = false
            }
        })
    }

    private fun recalcFrom() {
        val fromCurrency = spnFrom.selectedItem.toString()
        val toCurrency = spnTo.selectedItem.toString()

        val text = edtFrom.text.toString().replace(',', '.')
        if (text.isBlank()) {
            edtTo.setText("")
            return
        }

        val amount = text.toDoubleOrNull() ?: return
        val result = convert(amount, fromCurrency, toCurrency)
        edtTo.setText(formatNumber(result))
    }

    private fun recalcTo() {
        val fromCurrency = spnFrom.selectedItem.toString()
        val toCurrency = spnTo.selectedItem.toString()

        val text = edtTo.text.toString().replace(',', '.')
        if (text.isBlank()) {
            edtFrom.setText("")
            return
        }

        val amount = text.toDoubleOrNull() ?: return
        val result = convert(amount, toCurrency, fromCurrency) // đảo chiều
        edtFrom.setText(formatNumber(result))
    }

    private fun convert(amount: Double, from: String, to: String): Double {
        val rateFrom = rateToUSD[from] ?: 1.0
        val rateTo = rateToUSD[to] ?: 1.0
        val usd = amount * rateFrom
        return usd / rateTo
    }

    private fun updateRateLabel() {
        val from = spnFrom.selectedItem.toString()
        val to = spnTo.selectedItem.toString()
        val oneFromInTo = convert(1.0, from, to)
        tvRate.text = String.format(
            Locale.US,
            "Rate: 1 %s = %s %s",
            from,
            formatNumber(oneFromInTo),
            to
        )
    }

    private fun formatNumber(value: Double): String {
        return String.format(Locale.US, "%.2f", value)
    }
}
