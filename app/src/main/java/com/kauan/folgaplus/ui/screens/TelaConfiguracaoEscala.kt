package com.kauan.folgaplus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.local.entity.Escala
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.layout.statusBarsPadding
import com.kauan.folgaplus.data.util.PreparacaoEscala
import com.kauan.folgaplus.data.util.ResultadoPreparacaoEscala
import kotlinx.coroutines.flow.first

private val AzulConfiguracao = Color(0xFF3478F6)
private val VerdeConfiguracao = Color(0xFF20B486)
private val CinzaConfiguracao = Color(0xFF8491A3)

private enum class TipoPeriodo {
    MENSAL,
    PERSONALIZADO
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaConfiguracaoEscala(
    setorId: Int,
    aoVoltar: () -> Unit,
    aoContinuar: (Int) -> Unit,
    aoPrepararResultado: (ResultadoPreparacaoEscala) -> Unit = {}
) {
    val context = LocalContext.current
    val container =
        (context.applicationContext as FolgaPlusApplication).container

    val escopo = rememberCoroutineScope()

    var nomeSetor by remember { mutableStateOf("") }
    var lojaId by remember { mutableIntStateOf(0) }
    var empresaId by remember { mutableIntStateOf(0) }

    var nomeEscala by remember { mutableStateOf("") }
    var nomeEditado by remember { mutableStateOf(false) }

    var tipoPeriodo by remember {
        mutableStateOf(TipoPeriodo.MENSAL)
    }

    var dataInicial by remember {
        mutableStateOf(LocalDate.now().withDayOfMonth(1))
    }

    var dataFinal by remember {
        mutableStateOf(LocalDate.now().withDayOfMonth(1)
            .withDayOfMonth(LocalDate.now().lengthOfMonth()))
    }

    var carregando by remember { mutableStateOf(true) }
    var salvando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    var resultadoPendente by remember {
        mutableStateOf<ResultadoPreparacaoEscala?>(null)
    }

    var mostrarDialogoReequilibrio by remember {
        mutableStateOf(false)
    }

    var mostrarDialogoDistribuicao by remember {
        mutableStateOf(false)
    }

    var mostrarDataInicial by remember { mutableStateOf(false) }
    var mostrarDataFinal by remember { mutableStateOf(false) }
    var mostrarDataMensal by remember { mutableStateOf(false) }

    var anoSelecionado by remember {
        mutableIntStateOf(dataInicial.year)
    }

    var mesSelecionado by remember {
        mutableIntStateOf(dataInicial.monthValue)
    }

    val formatoData = DateTimeFormatter.ofPattern(
        "dd/MM/yyyy",
        Locale("pt", "BR")
    )

    val formatoMes = DateTimeFormatter.ofPattern(
        "MMMM yyyy",
        Locale("pt", "BR")
    )

    fun atualizarNomeAutomatico() {
        if (!nomeEditado && nomeSetor.isNotBlank()) {
            nomeEscala =
                "Escala $nomeSetor - " +
                        dataInicial.format(formatoMes)
                            .replaceFirstChar { it.uppercase() }
        }
    }

    LaunchedEffect(setorId) {
        carregando = true
        erro = null

        try {
            val setor = container.setorRepository.buscarPorId(setorId)

            if (setor == null) {
                erro = "Não foi possível encontrar o setor selecionado."
            } else {
                val loja = container.lojaRepository.buscarPorId(setor.lojaId)

                if (loja == null) {
                    erro = "Não foi possível encontrar a loja do setor."
                } else {
                    nomeSetor = setor.nome
                    lojaId = loja.id
                    empresaId = loja.empresaId

                    atualizarNomeAutomatico()
                }
            }
        } catch (e: Exception) {
            erro = "Erro ao carregar os dados: ${e.message}"
        }

        carregando = false
    }

    LaunchedEffect(dataInicial, nomeSetor) {
        atualizarNomeAutomatico()
    }

    // Conversão utilizada pelo DatePicker (UTC)
    fun converterParaMillisDatePicker(data: LocalDate): Long {
        return data.atStartOfDay(ZoneId.of("UTC"))
            .toInstant()
            .toEpochMilli()
    }

    // Conversão do DatePicker para LocalDate (UTC)
    fun converterMillisParaData(millis: Long): LocalDate {
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneId.of("UTC"))
            .toLocalDate()
    }

    // Conversão utilizada para salvar no Room (fuso local)
    fun converterParaMillis(data: LocalDate): Long {
        return data.atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    suspend fun salvarEscala(resultado: ResultadoPreparacaoEscala) {
        val escala = Escala(
            empresaId = empresaId,
            lojaId = lojaId,
            setorId = setorId,
            nome = nomeEscala.trim(),
            modelo = "VIZA_5X2",
            tipoPeriodo = tipoPeriodo.name,
            dataInicio = converterParaMillis(dataInicial),
            dataFim = converterParaMillis(dataFinal),
            status = "RASCUNHO"
        )

        val novoId = container.escalaRepository.inserir(escala)

        aoPrepararResultado(resultado)
        aoContinuar(novoId.toInt())
    }

    fun continuar() {
        if (nomeEscala.isBlank()) {
            erro = "Informe um nome para a escala."
            return
        }

        if (dataFinal.isBefore(dataInicial)) {
            erro = "A data final não pode ser anterior à inicial."
            return
        }

        if (empresaId == 0 || lojaId == 0 || setorId == 0) {
            erro = "Não foi possível identificar a empresa, loja ou setor."
            return
        }

        salvando = true
        erro = null

        escopo.launch {
            try {
                val funcionarios = container.funcionarioRepository
                    .listarAtivosPorSetor(setorId)
                    .first()

                val resultado = PreparacaoEscala.preparar(funcionarios)

                if (resultado.erros.isNotEmpty()) {
                    erro = resultado.erros.joinToString("\n")
                    return@launch
                }

                resultadoPendente = resultado

                when {
                    resultado.precisaAutorizarReequilibrio -> {
                        mostrarDialogoReequilibrio = true
                    }

                    resultado.avisos.isNotEmpty() -> {
                        mostrarDialogoDistribuicao = true
                    }

                    else -> {
                        salvarEscala(resultado)
                    }
                }

            } catch (e: Exception) {
                erro = "Não foi possível preparar a escala: ${e.message}"
            } finally {
                salvando = false
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = aoVoltar) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Voltar"
                    )
                }

                Column {
                    Text(
                        "Planejamento",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(
                            alpha = 0.65f
                        )
                    )

                    Text(
                        "Configurar escala",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {

            if (carregando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AzulConfiguracao)
                }

            } else if (erro != null && nomeSetor.isBlank()) {

                Text(
                    text = erro ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 24.dp)
                )

                Button(
                    onClick = aoVoltar,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Voltar")
                }

            } else {

                // SETOR SELECIONADO

                Text(
                    "SETOR SELECIONADO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CinzaConfiguracao
                )

                Spacer(Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = VerdeConfiguracao,
                            modifier = Modifier.size(28.dp)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                nomeSetor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                "Setor vinculado à loja selecionada",
                                fontSize = 12.sp,
                                color = CinzaConfiguracao
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // NOME DA ESCALA

                Text(
                    "Nome da escala",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = nomeEscala,
                    onValueChange = {
                        nomeEscala = it
                        nomeEditado = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar nome"
                        )
                    },
                    placeholder = {
                        Text("Nome da escala")
                    }
                )

                Spacer(Modifier.height(24.dp))

                // MODELO

                Text(
                    "Modelo de escala",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = AzulConfiguracao.copy(alpha = 0.10f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        AzulConfiguracao
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = AzulConfiguracao,
                            modifier = Modifier.size(30.dp)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Viza 5x2",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                "Modelo inicial de distribuição de folgas",
                                fontSize = 12.sp,
                                color = CinzaConfiguracao
                            )
                        }

                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Selecionado",
                            tint = VerdeConfiguracao
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // PERÍODO

                Text(
                    "Período da escala",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = tipoPeriodo == TipoPeriodo.MENSAL,
                        onClick = {
                            tipoPeriodo = TipoPeriodo.MENSAL
                            dataInicial = dataInicial.withDayOfMonth(1)
                            dataFinal = dataInicial.withDayOfMonth(
                                dataInicial.lengthOfMonth()
                            )
                        },
                        label = { Text("Mensal") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.CalendarMonth,
                                contentDescription = null
                            )
                        }
                    )

                    FilterChip(
                        selected = tipoPeriodo == TipoPeriodo.PERSONALIZADO,
                        onClick = {
                            tipoPeriodo = TipoPeriodo.PERSONALIZADO
                        },
                        label = { Text("Personalizado") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = null
                            )
                        }
                    )
                }

                Spacer(Modifier.height(14.dp))

                if (tipoPeriodo == TipoPeriodo.MENSAL) {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        onClick = {
                            anoSelecionado = dataInicial.year
                            mesSelecionado = dataInicial.monthValue
                            mostrarDataMensal = true
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Event,
                                contentDescription = null,
                                tint = AzulConfiguracao
                            )

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Mês de referência",
                                    fontSize = 12.sp,
                                    color = CinzaConfiguracao
                                )

                                Text(
                                    dataInicial.format(formatoMes)
                                        .replaceFirstChar {
                                            it.uppercase()
                                        },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                "Alterar",
                                color = AzulConfiguracao,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }

                } else {

                    // DATA INICIAL

                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        onClick = {
                            mostrarDataInicial = true
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.DateRange,
                                tint = AzulConfiguracao,
                                contentDescription = null
                            )

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    "Data inicial",
                                    fontSize = 12.sp,
                                    color = CinzaConfiguracao
                                )

                                Text(
                                    dataInicial.format(formatoData),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // DATA FINAL

                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            mostrarDataFinal = true
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.DateRange,
                                tint = AzulConfiguracao,
                                contentDescription = null
                            )

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    "Data final",
                                    fontSize = 12.sp,
                                    color = CinzaConfiguracao
                                )

                                Text(
                                    dataFinal.format(formatoData),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                if (erro != null) {
                    Text(
                        text = erro ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(10.dp))
                }

                // CONTINUAR

                Button(
                    onClick = { continuar() },
                    enabled = !salvando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulConfiguracao
                    )
                ) {
                    if (salvando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Continuar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // CONFIRMAÇÃO DO REEQUILÍBRIO

    if (mostrarDialogoReequilibrio) {

        val resultado = resultadoPendente

        AlertDialog(
            onDismissRequest = {
                // Recusar significa manter a distribuição original.
                mostrarDialogoReequilibrio = false
            },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    "Deseja reequilibrar os grupos?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    if (resultado?.avisos?.any {
                            it.contains("distribuídos automaticamente")
                        } == true
                    ) {
                        Text(
                            "Funcionários sem grupos definidos foram distribuídos automaticamente."
                        )

                        Spacer(Modifier.height(12.dp))
                    }

                    Text(
                        "Foi identificado um desequilíbrio entre os grupos, " +
                                "considerando cada turno separadamente."
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Se autorizar, o sistema realizará os ajustes temporários " +
                                "necessários para equilibrar os grupos."
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Se recusar, a escala será criada mantendo os grupos " +
                                "existentes, sem transferir funcionários entre eles."
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val original = resultadoPendente

                        mostrarDialogoReequilibrio = false
                        resultadoPendente = null

                        if (original != null) {
                            val ajustado = PreparacaoEscala.aplicarReequilibrio(
                                original,
                                autorizado = true
                            )

                            escopo.launch {
                                salvando = true
                                try {
                                    salvarEscala(ajustado)
                                } catch (e: Exception) {
                                    erro = "Não foi possível criar a escala: ${e.message}"
                                } finally {
                                    salvando = false
                                }
                            }
                        }
                    }
                ) {
                    Text("Autorizar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val original = resultadoPendente

                        mostrarDialogoReequilibrio = false
                        resultadoPendente = null

                        if (original != null) {
                            // Não aplica reequilíbrio.
                            // Mantém os grupos existentes e cria a escala.
                            escopo.launch {
                                salvando = true
                                try {
                                    salvarEscala(original)
                                } catch (e: Exception) {
                                    erro = "Não foi possível criar a escala: ${e.message}"
                                } finally {
                                    salvando = false
                                }
                            }
                        }
                    }
                ) {
                    Text("Recusar")
                }
            }
        )
    }

// AVISO DE DISTRIBUIÇÃO AUTOMÁTICA

    if (mostrarDialogoDistribuicao) {

        AlertDialog(
            onDismissRequest = {
                mostrarDialogoDistribuicao = false
            },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    "Distribuição automática",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Funcionários sem grupos definidos foram distribuídos automaticamente."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val resultado = resultadoPendente

                        mostrarDialogoDistribuicao = false
                        resultadoPendente = null

                        if (resultado != null) {
                            escopo.launch {
                                salvando = true
                                try {
                                    salvarEscala(resultado)
                                } catch (e: Exception) {
                                    erro = "Não foi possível criar a escala: ${e.message}"
                                } finally {
                                    salvando = false
                                }
                            }
                        }
                    }
                ) {
                    Text("Continuar")
                }
            }
        )
    }

    // SELEÇÃO DO MÊS E ANO
    if (mostrarDataMensal) {

        val meses = listOf(
            "Janeiro", "Fevereiro", "Março",
            "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro",
            "Outubro", "Novembro", "Dezembro"
        )

        AlertDialog(
            onDismissRequest = {
                mostrarDataMensal = false
            },
            shape = RoundedCornerShape(24.dp),
            title = {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = AzulConfiguracao,
                            modifier = Modifier.size(25.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Selecionar período",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Escolha o mês e o ano da escala",
                        fontSize = 13.sp,
                        color = CinzaConfiguracao
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // CABEÇALHO DO ANO
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0868F5)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 2.dp
                            ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (anoSelecionado > 1900) {
                                        anoSelecionado--
                                    }
                                }
                            ) {
                                Text(
                                    "‹",
                                    fontSize = 30.sp,
                                    color = Color.White
                                )
                            }

                            Text(
                                text = anoSelecionado.toString(),
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )

                            IconButton(
                                onClick = {
                                    if (anoSelecionado < 2100) {
                                        anoSelecionado++
                                    }
                                }
                            ) {
                                Text(
                                    "›",
                                    fontSize = 30.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // GRADE DOS MESES
                    for (linha in 0 until 4) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (coluna in 0 until 3) {

                                val indice = linha * 3 + coluna
                                val mes = indice + 1
                                val selecionado = mesSelecionado == mes

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selecionado) {
                                        AzulConfiguracao
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    onClick = {
                                        mesSelecionado = mes
                                    }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = meses[indice],
                                            fontSize = 12.sp,
                                            fontWeight = if (selecionado) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Medium
                                            },
                                            color = if (selecionado) {
                                                Color.White
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(7.dp))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val selecionada = LocalDate.of(
                            anoSelecionado,
                            mesSelecionado,
                            1
                        )

                        dataInicial = selecionada
                        dataFinal = selecionada.withDayOfMonth(
                            selecionada.lengthOfMonth()
                        )

                        mostrarDataMensal = false
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDataMensal = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // SELEÇÃO DA DATA INICIAL

    if (mostrarDataInicial) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = converterParaMillisDatePicker(dataInicial)
        )

        DatePickerDialog(
            onDismissRequest = {
                mostrarDataInicial = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        estado.selectedDateMillis?.let {
                            dataInicial = converterMillisParaData(it)

                            if (dataFinal.isBefore(dataInicial)) {
                                dataFinal = dataInicial
                            }
                        }

                        mostrarDataInicial = false
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDataInicial = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = estado)
        }
    }

    // SELEÇÃO DA DATA FINAL

    if (mostrarDataFinal) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = converterParaMillisDatePicker(dataFinal),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return !converterMillisParaData(utcTimeMillis)
                        .isBefore(dataInicial)
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = {
                mostrarDataFinal = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        estado.selectedDateMillis?.let {
                            dataFinal = converterMillisParaData(it)
                        }

                        mostrarDataFinal = false
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDataFinal = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}