package com.senac.atividadeavaliativa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.senac.atividadeavaliativa.ui.theme.AtividadeAvaliativaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AtividadeAvaliativaTheme {
                TipCalculatorApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipCalculatorApp(viewModel: TipViewModel = viewModel()) { //Injeta o ViewModel automaticamente
    //Pega dados do StateFlow do ViewModel para estado Compose.
    val amountInput by viewModel.amountInput.collectAsState()
    val customPercent by viewModel.customPercent.collectAsState()

    // Calcula valores da gorjeta e total com 15% fixo e percentual customizado:
    val amount = viewModel.calculateAmount(amountInput)
    val tip15 = viewModel.getTip15(amount)
    val total15 = viewModel.getTotal15(amount)
    val customTip = viewModel.getCustomTip(amount, customPercent)
    val customTotal = viewModel.getCustomTotal(amount, customPercent)

    // Estrutura base da tela:
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tip Calculator") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.DarkGray,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Amount Input Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                //Amount:
                Text("Amount", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    color = Color.LightGray.copy(alpha = 0.3f)
                ) {
                    Text(
                        text = viewModel.formatCurrency(amount),//Exibe valor formatado como dinheiro.
                        modifier = Modifier.padding(8.dp),
                        fontSize = 18.sp
                    )
                }
            }

            // Slider para customizar gorjeta:
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Custom %", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp))
                    // Cursor para selecionar valor:
                    Slider(
                        value = customPercent,
                        // Atualiza o ViewModel quando desliza:
                        onValueChange = { viewModel.onPercentChange(it) },
                        // Mínimo 0%, máximo 30% (em decimal 0f..0.30f):
                        valueRange = 0f..0.30f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Exibir valores de gorjeta e total em formato de tabela:
            ResultGrid(
                viewModel = viewModel,
                customPercent = customPercent,
                tip15 = tip15,
                total15 = total15,
                customTip = customTip,
                customTotal = customTotal
            )

            Spacer(modifier = Modifier.weight(1f))

            // Teclado numérico customizado para inserir valor da conta:
            NumericKeypad(
                onDigitClick = { viewModel.onDigitEntered(it) }, //Adiciona dígito
                onDeleteClick = { viewModel.onDelete() } //Remove último dígito
            )
        }
    }
}

@Composable
fun ResultGrid(
    viewModel: TipViewModel,
    customPercent: Float,
    tip15: Double,
    total15: Double,
    customTip: Double,
    customTotal: Double
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Headers das porcentagens:
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.width(80.dp))
            Text("15%", modifier = Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(viewModel.formatPercent(customPercent), modifier = Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }

        // Tip Row do valor calculado das gorjetas
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Tip", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp), textAlign = TextAlign.End)
            Spacer(modifier = Modifier.width(8.dp))
            ResultBox(viewModel.formatCurrency(tip15), modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            ResultBox(viewModel.formatCurrency(customTip), modifier = Modifier.weight(1f))
        }

        // Total Row do valor calculado total da conta com a gorjeta
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Total", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp), textAlign = TextAlign.End)
            Spacer(modifier = Modifier.width(8.dp))
            ResultBox(viewModel.formatCurrency(total15), modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            ResultBox(viewModel.formatCurrency(customTotal), modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ResultBox(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = Color.LightGray.copy(alpha = 0.3f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(8.dp),
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
//Matriz de teclas do teclado numérico
fun NumericKeypad(onDigitClick: (String) -> Unit, onDeleteClick: () -> Unit) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(",", "0", "⌫")
    )

    Column(
        modifier = Modifier.fillMaxWidth().background(Color.DarkGray).padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                row.forEach { key ->
                    Button(
                        //Clica em dígito chama onDigitClick
                        //Clica em delete chama onDeleteClick.
                        onClick = {
                            if (key == "⌫") onDeleteClick()
                            else if (key != ",") onDigitClick(key)
                        },
                        modifier = Modifier.weight(1f).height(60.dp),
                        shape = RoundedCornerShape(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) {
                        Text(text = key, fontSize = 24.sp, color = Color.White)
                    }
                }
            }
        }
    }
}
