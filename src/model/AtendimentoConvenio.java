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

        // o paciente tem que ter plano e o plano tem que estar válido no dia da consulta
        if (!paciente.possuiPlanoSaude()) {
            throw new PlanoInvalidoException(
                "O paciente não possui plano de saúde. Agende como particular.");}

        if (!paciente.getPlanoSaude().verificarValidade(data)) {
            throw new PlanoInvalidoException(
                "O plano do paciente está vencido ou inativo na data da consulta.");}
    }
}
