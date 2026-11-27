package com.gpmo.optimizer

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private data class Game(val label: String, val packageName: String)
    private val games = mutableListOf<Game>()
    private lateinit var gameSpinner: Spinner
    private lateinit var shizukuStatus: TextView
    private lateinit var gameStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        buildScreen()
        loadGames()
        refreshShizukuStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::shizukuStatus.isInitialized) refreshShizukuStatus()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(Color.rgb(12, 12, 12))
        }
        root.addView(text("GPMO", 32f, Color.WHITE, true))
        root.addView(text("GpMali Optimizer  •  FULL", 14f, Color.LTGRAY, false))
        root.addView(space(24))
        root.addView(sectionTitle("SELECIONAR JOGO"))
        gameSpinner = Spinner(this).apply { setPadding(dp(8), dp(8), dp(8), dp(8)) }
        root.addView(gameSpinner, matchWrap())
        gameStatus = text("Carregando aplicativos...", 12f, Color.LTGRAY, false)
        root.addView(gameStatus)
        root.addView(space(18))
        root.addView(sectionTitle("PERFIL GRÁFICO"))
        root.addView(infoCard("Resolução", "Perfis 1080p • 720p • 540p • 480p", "Experimental — ainda não aplicado"))
        root.addView(infoCard("FPS Mode", "Perfil de desempenho", "Não ultrapassa o limite de FPS definido pelo jogo"))
        root.addView(infoCard("PAZD", "Gerenciamento de processos e memória", "Em desenvolvimento; processos essenciais serão preservados"))
        root.addView(space(14))
        root.addView(sectionTitle("SHIZUKU"))
        shizukuStatus = text("Verificando Shizuku...", 14f, Color.LTGRAY, false)
        root.addView(shizukuStatus)
        root.addView(button("Conectar / solicitar permissão") { requestShizukuPermission() }, matchWrap())
        root.addView(space(8))
        root.addView(button("ABRIR JOGO") { launchSelectedGame() }, matchWrap())
        root.addView(space(12))
        root.addView(text("GPMO 0.1.0-alpha • Construção inicial", 11f, Color.GRAY, false))
        setContentView(root)
    }

    private fun loadGames() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = packageManager.queryIntentActivities(intent, 0)
        games.clear()
        resolved.filter { it.activityInfo.packageName != packageName }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
            .forEach { games.add(Game(it.loadLabel(packageManager).toString(), it.activityInfo.packageName)) }
        val labels = if (games.isEmpty()) listOf("Nenhum jogo encontrado") else games.map { it.label }
        gameSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        gameStatus.text = "${games.size} aplicativos com ícone de inicialização encontrados"
    }

    private fun refreshShizukuStatus() {
        val running = try { Shizuku.pingBinder() } catch (_: Exception) { false }
        if (!running) {
            shizukuStatus.text = "● Shizuku não conectado"
            shizukuStatus.setTextColor(Color.rgb(255, 170, 80))
            return
        }
        val granted = try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }
        shizukuStatus.text = if (granted) "● Shizuku conectado • Permissão concedida"
            else "● Shizuku conectado • Permissão necessária"
        shizukuStatus.setTextColor(if (granted) Color.rgb(120, 220, 140) else Color.rgb(255, 190, 90))
    }

    private fun requestShizukuPermission() {
        try {
            if (!Shizuku.pingBinder()) {
                shizukuStatus.text = "Inicie o serviço no aplicativo Shizuku primeiro."
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) refreshShizukuStatus()
            else {
                Shizuku.requestPermission(1001)
                shizukuStatus.text = "Pedido de permissão enviado ao Shizuku."
            }
        } catch (e: Exception) {
            shizukuStatus.text = "Falha ao acessar Shizuku: ${e.message ?: "erro"}"
        }
    }

    private fun launchSelectedGame() {
        if (games.isEmpty() || gameSpinner.selectedItemPosition !in games.indices) {
            gameStatus.text = "Selecione um aplicativo válido."
            return
        }
        val game = games[gameSpinner.selectedItemPosition]
        val launchIntent = packageManager.getLaunchIntentForPackage(game.packageName)
        if (launchIntent == null) {
            gameStatus.text = "Não foi possível abrir ${game.label}."
            return
        }
        gameStatus.text = "Abrindo ${game.label}..."
        startActivity(launchIntent)
    }

    private fun infoCard(title: String, detail: String, note: String): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setBackgroundColor(Color.rgb(27, 27, 27))
        }
        card.addView(text(title, 16f, Color.WHITE, true))
        card.addView(text(detail, 13f, Color.LTGRAY, false))
        card.addView(text(note, 11f, Color.GRAY, false))
        card.layoutParams = matchWrap().apply { bottomMargin = dp(8) }
        return card
    }

    private fun sectionTitle(value: String) = text(value, 11f, Color.GRAY, true).apply {
        letterSpacing = 0.12f
        setPadding(0, 0, 0, dp(7))
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        setPadding(0, dp(3), 0, dp(3))
    }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.rgb(45, 45, 45))
        setOnClickListener { action() }
    }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
