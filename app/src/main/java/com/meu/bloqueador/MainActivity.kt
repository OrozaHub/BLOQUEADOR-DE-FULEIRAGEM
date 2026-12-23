package com.meu.bloqueador

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

/**
 * Main screen showing the blocker status, a 10-minute cooldown timer to
 * temporarily disable blocking, a site manager, and a shortcut to Accessibility Settings.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var timerText: TextView
    private lateinit var actionButton: Button
    private lateinit var domainInput: EditText
    private lateinit var domainsContainer: LinearLayout
    private var timer: CountDownTimer? = null
    private var isCounting = false

    private val waitTimeMs = 10 * 60 * 1000L // 10 minutos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.parseColor("#121214"))
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(56, 64, 56, 64)
        }

        statusText = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }

        timerText = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.parseColor("#FBBF24"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }

        actionButton = Button(this).apply {
            setPadding(32, 28, 32, 28)
        }

        val accessibilityBtn = Button(this).apply {
            text = "Abrir Configurações de Acessibilidade"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 20
            }
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val sitesHeader = TextView(this).apply {
            text = "Sites bloqueados no Chrome"
            textSize = 18f
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 56
                bottomMargin = 16
            }
        }

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 24
            }
        }

        domainInput = EditText(this).apply {
            hint = "Ex: tiktok.com"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#9CA3AF"))
            setBackgroundColor(Color.parseColor("#1E1E22"))
            setPadding(28, 24, 28, 24)
            isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginEnd = 16
            }
        }

        val addButton = Button(this).apply {
            text = "Adicionar"
            setOnClickListener { handleAddDomain() }
        }

        inputRow.addView(domainInput)
        inputRow.addView(addButton)

        domainsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        layout.addView(statusText)
        layout.addView(timerText)
        layout.addView(actionButton)
        layout.addView(accessibilityBtn)
        layout.addView(sitesHeader)
        layout.addView(inputRow)
        layout.addView(domainsContainer)

        scrollView.addView(layout)
        setContentView(scrollView)
        updateUI()
    }

    private fun handleAddDomain() {
        val added = BlockedDomainsStore.addDomain(this, domainInput.text.toString())
        if (added == null) {
            Toast.makeText(this, "Digite um domínio válido (ex: tiktok.com).", Toast.LENGTH_SHORT).show()
            return
        }
        domainInput.text.clear()
        Toast.makeText(this, "Adicionado: $added", Toast.LENGTH_SHORT).show()
        renderDomainsList()
    }

    private fun renderDomainsList() {
        domainsContainer.removeAllViews()
        val domains = BlockedDomainsStore.getDomains(this)
        val isDisabled = BlockedDomainsStore.isDisabled(this)

        if (domains.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "Nenhum site na lista de bloqueio."
                setTextColor(Color.parseColor("#9CA3AF"))
                textSize = 15f
                setPadding(0, 16, 0, 16)
            }
            domainsContainer.addView(emptyText)
            return
        }

        for (domain in domains) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(Color.parseColor("#1E1E22"))
                setPadding(28, 16, 20, 16)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 12
                }
            }

            val label = TextView(this).apply {
                text = domain
                textSize = 16f
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val removeBtn = Button(this).apply {
                text = "Remover"
                alpha = if (isDisabled) 1f else 0.5f
                setOnClickListener {
                    if (!BlockedDomainsStore.isDisabled(this@MainActivity)) {
                        Toast.makeText(
                            this@MainActivity,
                            "Desative o bloqueio (espera de 10 min) para remover sites.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }
                    BlockedDomainsStore.removeDomain(this@MainActivity, domain)
                    renderDomainsList()
                }
            }

            row.addView(label)
            row.addView(removeBtn)
            domainsContainer.addView(row)
        }
    }

    private fun updateUI() {
        val isDisabled = BlockedDomainsStore.isDisabled(this)

        if (isDisabled) {
            statusText.text = "BLOQUEIO DESATIVADO"
            statusText.setTextColor(Color.parseColor("#F87171"))
            timerText.text = "Os sites da lista estão liberados no Chrome."
            actionButton.text = "Reativar Bloqueio Agora"
            actionButton.isEnabled = true
            actionButton.setOnClickListener {
                BlockedDomainsStore.setDisabled(this, false)
                updateUI()
            }
        } else {
            statusText.text = "BLOQUEIO ATIVO"
            statusText.setTextColor(Color.parseColor("#4ADE80"))
            timerText.text = "Para desativar, espere 10 minutos sem sair desta tela."
            actionButton.text = "Iniciar espera de 10 minutos"
            actionButton.isEnabled = true
            actionButton.setOnClickListener { startDisableTimer() }
        }

        renderDomainsList()
    }

    private fun startDisableTimer() {
        if (isCounting) return
        isCounting = true
        actionButton.isEnabled = false
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        timer = object : CountDownTimer(waitTimeMs, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSeconds = millisUntilFinished / 1000
                val min = totalSeconds / 60
                val sec = totalSeconds % 60
                timerText.text = String.format(
                    Locale.getDefault(),
                    "Aguarde sem sair do app: %02d:%02d",
                    min,
                    sec
                )
            }

            override fun onFinish() {
                isCounting = false
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                BlockedDomainsStore.setDisabled(this@MainActivity, true)
                updateUI()
            }
        }.start()
    }

    override fun onPause() {
        super.onPause()
        // Saiu do app ou bloqueou a tela? Zera o cronômetro.
        if (isCounting) {
            timer?.cancel()
            isCounting = false
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            timerText.text = "Você saiu do app. Cronômetro zerado."
            actionButton.isEnabled = true
        }
    }
}
