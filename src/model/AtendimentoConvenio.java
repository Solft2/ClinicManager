package model;

import java.time.LocalDate;
import exceptions.PlanoInvalidoException;

public class AtendimentoConvenio extends ModalidadeAtendimento {

    @Override
    public void validar(
            Paciente paciente,
            ProfissionalSaude profissional,
            LocalDate data) {

        validarDados(paciente, profissional, data);

        if (!paciente.possuiPlanoSaude()) {
            throw new PlanoInvalidoException(
                "O paciente não possui plano de saúde. Agende a consulta como particular, por favor");}

         PlanoSaude plano = paciente.getPlanoSaude();
      if (!plano.verificarValidade(data)) {
            throw new PlanoInvalidoException(
                "O plano do paciente está vencido ou inativo na data da consulta.");}
        String area;
        String procedimento;

        if (profissional instanceof Medico) {

            area = ((Medico) profissional).getEspecialidade();
            procedimento = "CONSULTA_MEDICA";

        } else if (profissional instanceof Enfermeiro) {

            area = ((Enfermeiro) profissional).getSetor();
            procedimento = "CONSULTA_ENFERMAGEM";

        } else {

            throw new PlanoInvalidoException(
                "Tipo de profissional não reconhecido e não registrado no sistema");}
        
        if (!plano.consultarCobertura(
                TipoAtendimento.CONVENIO,
                area,
                procedimento)) {

            throw new PlanoInvalidoException(
                "O plano não possui cobertura para: " + procedimento + " - " + area);}
        
    }
}
