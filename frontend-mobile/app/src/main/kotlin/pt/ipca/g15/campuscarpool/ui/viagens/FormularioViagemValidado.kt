package pt.ipca.g15.campuscarpool.ui.viagens

import java.time.Instant
import pt.ipca.g15.campuscarpool.domain.DataHoraFormatter
import pt.ipca.g15.campuscarpool.domain.ValidacaoFormularios
import pt.ipca.g15.campuscarpool.domain.model.CamposViagem
import pt.ipca.g15.campuscarpool.domain.model.DadosViagem

/**
 * Resultado de validar o formulário da viagem.
 *
 * @property erros mensagem por campo; vazio se estiver tudo certo.
 * @property dados o que se envia à API (locais sem espaços nas pontas, partida em UTC com `Z`);
 *   null quando há erros.
 */
internal data class FormularioViagemValidado(
    val erros: Map<String, String>,
    val dados: DadosViagem?
)

/**
 * Valida os campos da viagem e converte-os nos dados a enviar. A criação e a alteração usam esta
 * mesma função, para aplicarem as mesmas regras (RF-F002-16).
 *
 * @param campos o que o condutor escreveu.
 * @param ocupados lugares já ocupados por passageiros aceites (0 na criação; RF-F002-08).
 * @param agora instante de referência para «a partida tem de ser no futuro» (RF-F002-02).
 */
internal fun validarFormularioViagem(
    campos: CamposViagem,
    ocupados: Int,
    agora: Instant
): FormularioViagemValidado {
    val erros = ValidacaoFormularios.viagem(campos, ocupados, agora).toMutableMap()
    if (campos.descricao.length > 200) {
        erros["descriçao"] = "maximo de 200 caracteres"
    }

    val precoPassageiroValor = campos.precoPassageiro
        .replace(',', '.')
        .toDoubleOrNull()

    if (campos.precoPassageiro.isNotBlank()) {
        if (precoPassageiroValor == null || precoPassageiroValor !in 0.0..50.0) {
            erros["precoPassageiro"] = "O preço tem de estar entre 0 e 50 euros."
        }
    }

    if (campos.matricula.length > 9){
        erros["matricula"] = "max de 8  caracteres"
    }

    val TotalMalas = campos.TotalMalas.trim().toIntOrNull()
    if (TotalMalas == null || TotalMalas < 0 ||TotalMalas > 5){
        erros["totalmalas"] = "maximo de 5"
    }

    if (erros.isNotEmpty()) return FormularioViagemValidado(erros, null)
    val partida = DataHoraFormatter.paraUtc(campos.data, campos.hora)
        ?: return FormularioViagemValidado(erros, null)
    val dados = DadosViagem(
        campos.origem.trim(),
        campos.destino.trim(),
        partida,
        campos.lugares.trim().toInt(),
        descricao = campos.descricao.trim(),
        precoPassageiro = campos.precoPassageiro.trim(),
        matricula = campos.matricula.trim(),
        TotalMalas = TotalMalas ?: 0,
        permitirAnimal = campos.PermitirAnimal,
        permitirBagagem = campos.PermitirBagagem
    )
    return FormularioViagemValidado(erros, dados)
}
