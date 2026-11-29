
package model;

import java.time.LocalDate;
import exceptions.RegraNegocioException;

public abstract class ModalidadeAtendimento {

    public abstract void validar(
            Paciente paciente,
            ProfissionalSaude profissional,
            LocalDate data);

    protected void validarDados(
            Paciente paciente,
            ProfissionalSaude profissional,
            LocalDate data) {

        if (paciente == null || profissional == null || data == null) {
            throw new RegraNegocioException(
                "Os dados do atendimento são obrigatórios.");}

        if (!profissional.getStatus()) {
            throw new RegraNegocioException(
                "Profissional inativo não pode receber consultas, procure um profissional ativo");}

        if (data.isBefore(LocalDate.now())) {
            throw new RegraNegocioException(
                "Não é possível agendar em uma data passada, verifique o calendário e tente novamente");}
    }

    public static ModalidadeAtendimento criar(TipoAtendimento tipo) {

        if (tipo == TipoAtendimento.PARTICULAR) {
            return new AtendimentoParticular();}

        if (tipo == TipoAtendimento.CONVENIO) {
            return new AtendimentoConvenio();}

        throw new RegraNegocioException(
            "Modalidade de atendimento inválida, verifique e tente novamente");}
}
