package com.vgcai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private val Bg = Color(0xFF0B1118)
private val Panel = Color(0xFF141F2B)
private val Green = Color(0xFF20D69A)
private val Red = Color(0xFFFF6577)
private val Muted = Color(0xFF91A0AE)

data class Coin(val symbol: String, val price: Double, val change: Double)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VgcApp() }
    }
}

@Composable
fun VgcApp() {
    val scope = rememberCoroutineScope()
    var coins by remember { mutableStateOf<List<Coin>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf("BTCUSDT") }
    var alertSymbol by remember { mutableStateOf("BTCUSDT") }
    var alertPrice by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf("Henüz alarm kurulmadı.") }
    var analysis by remember { mutableStateOf("Analiz için bir coin seçin.") }
    var availableCoins by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedCoins by remember { mutableStateOf(setOf("BTCUSDT","ETHUSDT","BNBUSDT","SOLUSDT","XRPUSDT","DOGEUSDT","ADAUSDT","LINKUSDT","AVAXUSDT","DOTUSDT","LTCUSDT","BCHUSDT","TRXUSDT","ETCUSDT","APTUSDT")) }

    fun refresh() {
        scope.launch {
            loading = true
            error = null
            try {
                availableCoins = withContext(Dispatchers.IO) { BinanceApi.getAvailableSymbols() }
                coins = withContext(Dispatchers.IO) { BinanceApi.getTickers(selectedCoins) }
                if (coins.isEmpty()) error = "Piyasa verisi alınamadı."
            } catch (e: Exception) {
                error = "Bağlantı kurulamadı. İnternet bağlantınızı kontrol edin."
            } finally { loading = false }
        }
    }

    LaunchedEffect(Unit) { refresh() }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Green, background = Bg, surface = Panel,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Color.White) {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                        icon = { Icon(Icons.Default.ShowChart, null) }, label = { Text("Piyasa") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                        icon = { Icon(Icons.Default.Notifications, null) }, label = { Text("Alarmlar") })
                    NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                        icon = { Icon(Icons.Default.Psychology, null) }, label = { Text("AI Analiz") })
                    NavigationBarItem(selected = tab == 3, onClick = { tab = 3 },
                        icon = { Icon(Icons.Default.Tune, null) }, label = { Text("Coinler") })
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("VGC AI", color = Green, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Akıllı Kripto Analiz Platformu", color = Muted, fontSize = 12.sp)
                    }
                    IconButton(onClick = { refresh() }, enabled = !loading) {
                        Icon(Icons.Default.Refresh, "Yenile", tint = Green)
                    }
                }
                when (tab) {
                    0 -> MarketScreen(coins, loading, error, selected, onSelect = { selected = it; tab = 2 })
                    1 -> AlertScreen(alertSymbol, { alertSymbol = it }, alertPrice, { alertPrice = it },
                        alertMessage, onSave = {
                            val target = alertPrice.toDoubleOrNull()
                            val current = coins.firstOrNull { it.symbol == alertSymbol }?.price
                            alertMessage = if (target == null || target <= 0) "Geçerli bir hedef fiyat girin."
                            else if (current == null) "Önce piyasa verisini yenileyin."
                            else "Alarm hazır: $alertSymbol hedef ${fmt(target)}. Uygulama açıkken fiyatı yenileyerek kontrol edin."
                        })
                    2 -> AnalysisScreen(selected, coins, analysis, onSelect = { selected = it },
                        onAnalyze = {
                            val coin = coins.firstOrNull { it.symbol == selected }
                            analysis = if (coin == null) "Önce piyasa verisini yenileyin."
                            else "Anlık fiyat: ${fmt(coin.price)} USDT\n24 saatlik değişim: ${String.format(Locale.US, "%.2f", coin.change)}%\n\nBu ilk sürümde RSI, MACD ve destek/direnç hesaplamaları için mum verisi bağlantısı sonraki geliştirme adımında eklenecek. Bu nedenle henüz işlem sinyali üretilmiyor."
                        })
                    else -> CoinSelectionScreen(availableCoins, selectedCoins, onToggle = { symbol ->
                        selectedCoins = if (symbol in selectedCoins) selectedCoins - symbol else if (selectedCoins.size < 15) selectedCoins + symbol else selectedCoins
                    })
                }
            }
        }
    }
}

@Composable
fun MarketScreen(coins: List<Coin>, loading: Boolean, error: String?, selected: String, onSelect: (String) -> Unit) {
    Text("Binance Futures • USDT Perpetual", color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(12.dp))
    if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Green)
    error?.let { Text(it, color = Red, modifier = Modifier.padding(vertical = 8.dp)) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        items(coins) { coin ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().clickable { onSelect(coin.symbol) }) {
                Row(Modifier.fillMaxWidth().padding(15.dp), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(coin.symbol.removeSuffix("USDT"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("USDT Perpetual", color = Muted, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${fmt(coin.price)} USDT", fontWeight = FontWeight.SemiBold)
                        Text(String.format(Locale.US, "%+.2f%%", coin.change),
                            color = if (coin.change >= 0) Green else Red, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AlertScreen(symbol: String, onSymbol: (String) -> Unit, price: String, onPrice: (String) -> Unit,
                message: String, onSave: () -> Unit) {
    Text("Fiyat alarmı", fontSize = 21.sp, fontWeight = FontWeight.Bold)
    Text("Takip etmek istediğiniz coin için hedef fiyat belirleyin.", color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(18.dp))
    OutlinedTextField(value = symbol, onValueChange = onSymbol, label = { Text("Coin (ör. BTCUSDT)") },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
    Spacer(Modifier.height(10.dp))
    OutlinedTextField(value = price, onValueChange = onPrice, label = { Text("Hedef fiyat (USDT)") },
        modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
    Spacer(Modifier.height(12.dp))
    Button(onClick = onSave, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Green)) {
        Text("Alarm oluştur", color = Bg, fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
        Text(message, modifier = Modifier.padding(16.dp), color = Color.White)
    }
    Spacer(Modifier.height(12.dp))
    Text("Not: Bu başlangıç sürümünde alarm, uygulama açıkken ve fiyat yenilendiğinde kontrol edilecek. Arka plan bildirimleri sonraki aşamada eklenecek.", color = Muted, fontSize = 11.sp)
}


@Composable
fun CoinSelectionScreen(
    available: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit
) {
    Text("Manuel coin seçimi", fontSize = 21.sp, fontWeight = FontWeight.Bold)
    Text("Binance USDⓈ-M Futures listesinden isteğe bağlı olarak en fazla 15 coin seçin. Seçim yapmazsanız varsayılan takip listesi kullanılır.", color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(8.dp))
    Text("${selected.size}/15 coin seçildi", color = Green, fontWeight = FontWeight.Bold)
    var query by remember { mutableStateOf("") }
    OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Coin ara") },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        items(available.filter { it.contains(query.trim().uppercase()) }) { symbol ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel),
                modifier = Modifier.fillMaxWidth().clickable { onToggle(symbol) }) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = symbol in selected, onCheckedChange = { onToggle(symbol) },
                        enabled = symbol in selected || selected.size < 15,
                        colors = CheckboxDefaults.colors(checkedColor = Green))
                    Text(symbol, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    if (symbol in selected) Text("Seçildi", color = Green, fontSize = 11.sp)
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text("Coinler Binance Futures borsa bilgilerinden yüklenir. Seçim en fazla 15 coindir; bu ilk sürümde uygulama yeniden açıldığında seçim varsayılana döner. Kalıcı kayıt sonraki adımda eklenecek.", color = Muted, fontSize = 11.sp)
}

@Composable
fun AnalysisScreen(selected: String, coins: List<Coin>, analysis: String, onSelect: (String) -> Unit, onAnalyze: () -> Unit) {
    Text("Yapay zekâ teknik analiz", fontSize = 21.sp, fontWeight = FontWeight.Bold)
    Text("Coin seçin ve analiz ekranını açın.", color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(14.dp))
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(value = selected, onValueChange = {}, readOnly = true, label = { Text("Coin") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth())
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            (coins.map { it.symbol }.ifEmpty { listOf("BTCUSDT", "ETHUSDT", "BNBUSDT") }).forEach {
                DropdownMenuItem(text = { Text(it) }, onClick = { onSelect(it); expanded = false })
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Button(onClick = onAnalyze, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Green)) {
        Icon(Icons.Default.AutoAwesome, null, tint = Bg)
        Spacer(Modifier.width(8.dp))
        Text("Analizi çalıştır", color = Bg, fontWeight = FontWeight.Bold)
    }
    Spacer(Modifier.height(14.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
        Text(analysis, modifier = Modifier.padding(16.dp), color = Color.White, lineHeight = 22.sp)
    }
    Spacer(Modifier.height(12.dp))
    Text("Uyarı: Bu ekran henüz yatırım sinyali veya finansal tavsiye üretmez. Teknik göstergeler ve gerçek AI değerlendirmesi bir sonraki geliştirme aşamasında bağlanacaktır.", color = Muted, fontSize = 11.sp)
}

object BinanceApi {
    private const val BASE = "https://fapi.binance.com"

    private fun get(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 10000
        connection.requestMethod = "GET"
        return try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally { connection.disconnect() }
    }

    // Only currently trading USDT-margined perpetual contracts.
    fun getAvailableSymbols(): List<String> {
        val json = org.json.JSONObject(get("$BASE/fapi/v1/exchangeInfo"))
        val symbols = json.getJSONArray("symbols")
        return buildList {
            for (i in 0 until symbols.length()) {
                val item = symbols.getJSONObject(i)
                if (item.optString("status") == "TRADING" &&
                    item.optString("contractType") == "PERPETUAL" &&
                    item.optString("quoteAsset") == "USDT") {
                    add(item.optString("symbol"))
                }
            }
        }.sorted()
    }

    fun getTickers(selected: Set<String>): List<Coin> {
        val json = JSONArray(get("$BASE/fapi/v1/ticker/24hr"))
        val wanted = if (selected.isEmpty()) {
            setOf("BTCUSDT","ETHUSDT","BNBUSDT","SOLUSDT","XRPUSDT",
                "DOGEUSDT","ADAUSDT","LINKUSDT")
        } else selected
        return buildList {
            for (i in 0 until json.length()) {
                val item = json.getJSONObject(i)
                val symbol = item.optString("symbol")
                if (symbol in wanted) {
                    add(Coin(symbol, item.getString("lastPrice").toDouble(),
                        item.getString("priceChangePercent").toDouble()))
                }
            }
        }.sortedBy { it.symbol }
    }
}

fun fmt(value: Double): String = String.format(Locale.US, "%,.2f", value)
